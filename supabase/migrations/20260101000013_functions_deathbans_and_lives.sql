CREATE OR REPLACE FUNCTION get_farthest_user_death_ban(victim_uuid UUID, server_id INTEGER)
    RETURNS TABLE
            (
                expiration    TIMESTAMPTZ,
                death_message TEXT
            )
AS
$$
SELECT expiration, death_message
FROM deathbans
         JOIN user_deaths ON user_deaths.id = deathbans.death_id
WHERE user_deaths.victim_uuid = get_farthest_user_death_ban.victim_uuid
  AND user_deaths.server_id = get_farthest_user_death_ban.server_id
  AND expiration > NOW()
  AND NOT is_ip_only
  AND timestamp > COALESCE((SELECT timestamp
                            FROM revives
                            WHERE revived_user_uuid = get_farthest_user_death_ban.victim_uuid
                              AND revives.server_id = get_farthest_user_death_ban.server_id
                            ORDER BY timestamp DESC
                            LIMIT 1), '-infinity'::timestamptz)
ORDER BY expiration DESC
LIMIT 1
$$ LANGUAGE sql;

CREATE OR REPLACE FUNCTION handle_insert_deathban_return_duration_data_if_inserted(user_uuid UUID, server_id INTEGER,
                                                                                   user_seconds_played INTEGER,
                                                                                   death_id INTEGER, ip_bytes BYTEA)
    RETURNS TABLE
            (
                death_ban_seconds   INTEGER,
                deathban_expiration TIMESTAMPTZ,
                is_ip_only          BOOLEAN
            )
AS
$$
DECLARE
    hcf_donation_rank_if_hcf TEXT;
    death_ban_seconds        INTEGER;
    is_ip_only               BOOLEAN;
    deathban_expiration      TIMESTAMPTZ;
BEGIN
    IF (SELECT game_mode_name FROM servers WHERE id = server_id) = 'hcf' THEN
        SELECT get_donation_rank(user_uuid, 'hcf')
        INTO hcf_donation_rank_if_hcf;
    END IF;

    SELECT LEAST(death_ban_minutes * 60, user_seconds_played) *
           CASE hcf_donation_rank_if_hcf
               WHEN 'default' THEN 1
               WHEN 'basic' THEN .8
               WHEN 'gold' THEN .6
               WHEN 'diamond' THEN .4
               WHEN 'ruby' THEN .2
               ELSE 1 END,
           is_ip_deathban_else_full
    INTO death_ban_seconds, is_ip_only
    FROM server_data
    WHERE server_data.server_id =
          handle_insert_deathban_return_duration_data_if_inserted.server_id;

    INSERT INTO deathbans (death_id, expiration, is_ip_only)
    SELECT handle_insert_deathban_return_duration_data_if_inserted.death_id,
           NOW() + death_ban_seconds * INTERVAL '1 second',
           is_ip_only
    WHERE death_ban_seconds > 0
    RETURNING expiration INTO deathban_expiration;

    INSERT
    INTO current_deathbans (deathban_id, java_hmac_ip)
    SELECT handle_insert_deathban_return_duration_data_if_inserted.death_id,
           handle_insert_deathban_return_duration_data_if_inserted.ip_bytes
    WHERE death_ban_seconds > 0;

    RETURN QUERY SELECT death_ban_seconds, deathban_expiration, is_ip_only;
END
$$
    LANGUAGE plpgsql;

CREATE OR REPLACE FUNCTION get_farthest_user_ip_deathban(user_uuid UUID, ip_bytes BYTEA, server_id INTEGER)
    RETURNS TABLE
            (
                expiration    TIMESTAMPTZ,
                death_message TEXT
            )
AS
$$
SELECT expiration, death_message
FROM deathbans
         JOIN current_deathbans ON deathbans.death_id = current_deathbans.deathban_id
         JOIN user_deaths ON deathbans.death_id = user_deaths.id
WHERE victim_uuid != user_uuid
  AND current_deathbans.java_hmac_ip = get_farthest_user_ip_deathban.ip_bytes
  AND user_deaths.server_id = get_farthest_user_ip_deathban.server_id
  AND (NOT EXISTS(SELECT *
                  FROM ip_exempt_uuids
                  WHERE ip_exempt_uuids.user_uuid = get_farthest_user_ip_deathban.user_uuid
                    AND ip_exempt_uuids.server_id = get_farthest_user_ip_deathban.server_id))
  AND expiration > NOW()
  AND timestamp > COALESCE((SELECT revives.timestamp
                            FROM revives
                                     JOIN user_deaths ON victim_uuid = revived_user_uuid
                            WHERE revived_user_uuid = user_deaths.victim_uuid
                              AND revives.server_id = get_farthest_user_ip_deathban.server_id
                            ORDER BY timestamp DESC
                            LIMIT 1),
                           '-infinity'::timestamptz) -- TODO -> this requires ip death-ban's to revive the victim directly, which is fine for now
ORDER BY expiration DESC
LIMIT 1
$$ LANGUAGE sql;

CREATE OR REPLACE PROCEDURE insert_revive(revived_uuid UUID, server_id INTEGER, reason TEXT, reviver_uuid UUID)
AS
$$
INSERT INTO revives (revived_user_uuid, server_id, reason, reviver_user_uuid, life_cost_in_cents)
VALUES (revived_uuid, insert_revive.server_id, insert_revive.reason, reviver_uuid, 0)
$$ LANGUAGE sql;

CREATE OR REPLACE FUNCTION get_user_game_mode_lives_as_cents(user_uuid UUID, game_mode_name TEXT)
    RETURNS INTEGER
AS
$$
SELECT (SELECT COALESCE(SUM(line_item_quantity), 0) * 100
                   AS purchased_lives_as_cents
        FROM successful_transactions
        WHERE successful_transactions.user_uuid = get_user_game_mode_lives_as_cents.user_uuid
          AND line_item_id = (SELECT id
                              FROM line_items
                              WHERE line_items.game_mode_name = get_user_game_mode_lives_as_cents.game_mode_name
                                AND line_item_name = 'life')) - COALESCE(SUM(revives.life_cost_in_cents), 0)
FROM revives
WHERE revives.reviver_user_uuid = get_user_game_mode_lives_as_cents.user_uuid
  AND server_id IN
      (SELECT id FROM servers WHERE servers.game_mode_name = get_user_game_mode_lives_as_cents.game_mode_name)
$$ LANGUAGE sql;

CREATE OR REPLACE FUNCTION handle_insert_revive_return_result_in_cents_if_successful(game_mode_name TEXT,
                                                                                     reviver_uuid UUID,
                                                                                     revived_uuid UUID,
                                                                                     server_id INTEGER,
                                                                                     reason TEXT)
    RETURNS INTEGER -- TODO -> this should get the server id by itself
AS
$$
WITH cte AS (SELECT get_user_game_mode_lives_as_cents(reviver_uuid, game_mode_name) AS current_lives_as_cents),
     bar
         AS (SELECT off_peak_lives_needed_as_cents * CASE
                                                         WHEN get_is_koth_active(handle_insert_revive_return_result_in_cents_if_successful.server_id)
                                                             THEN .5
                                                         ELSE 1 END AS life_cost_in_cents
             FROM server_data)
INSERT
INTO revives (revived_user_uuid, server_id, reason, reviver_user_uuid, life_cost_in_cents)
SELECT revived_uuid,
       handle_insert_revive_return_result_in_cents_if_successful.server_id,
       handle_insert_revive_return_result_in_cents_if_successful.reason,
       reviver_uuid,
       (SELECT life_cost_in_cents FROM bar)
WHERE (SELECT current_lives_as_cents FROM cte) - (SELECT life_cost_in_cents FROM bar) > 0
RETURNING (SELECT current_lives_as_cents FROM cte) - (SELECT life_cost_in_cents FROM bar);
$$ LANGUAGE sql;

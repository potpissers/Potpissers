CREATE OR REPLACE FUNCTION get_faction_name(party_uuid UUID, server_id INTEGER)
    RETURNS TEXT AS
$$
SELECT name
FROM factions
WHERE factions.party_uuid = get_faction_name.party_uuid
  AND factions.server_id = get_faction_name.server_id
$$ LANGUAGE sql;

CREATE OR REPLACE FUNCTION handle_faction_creation(party_uuid UUID, name TEXT, server_id INTEGER, chat_message TEXT,
                                                   user_uuid UUID)
    RETURNS BOOLEAN AS
$$
DECLARE
    faction_id INTEGER;
BEGIN
    INSERT INTO factions (party_uuid, name, server_id)
    VALUES (handle_faction_creation.party_uuid, handle_faction_creation.name, handle_faction_creation.server_id)
    RETURNING id INTO faction_id;

    INSERT INTO faction_data (faction_id) VALUES (faction_id);

    INSERT INTO faction_timestamps (faction_id, reason, user_uuid)
    VALUES (faction_id, chat_message, handle_faction_creation.user_uuid);

    INSERT INTO current_factions_members (user_uuid, faction_id, rank_id)
    VALUES (handle_faction_creation.user_uuid, faction_id, 3); -- leader rank

    RETURN TRUE;
EXCEPTION
    WHEN OTHERS THEN RETURN FALSE;
END;
$$ LANGUAGE plpgsql;

CREATE OR REPLACE FUNCTION get_user_faction_uuid(user_uuid UUID, server_id INTEGER)
    RETURNS UUID
AS
$$
SELECT party_uuid
FROM current_factions_members
         JOIN factions ON current_factions_members.faction_id = factions.id
WHERE current_factions_members.user_uuid = get_user_faction_uuid.user_uuid
  AND factions.server_id = get_user_faction_uuid.server_id
$$ LANGUAGE sql;

-- party_ranks -> leader
CREATE OR REPLACE FUNCTION get_faction_members(party_uuid UUID)
    RETURNS TABLE
            (
                user_uuid UUID,
                name      TEXT
            )
AS
$$
SELECT user_uuid, party_ranks.name
FROM current_factions_members
         JOIN factions ON factions.id = current_factions_members.faction_id
         JOIN party_ranks ON party_ranks.id = current_factions_members.rank_id
WHERE factions.party_uuid = get_faction_members.party_uuid
$$ LANGUAGE sql;

CREATE OR REPLACE FUNCTION get_user_faction_rank_name(user_uuid UUID, faction_uuid UUID)
    RETURNS TEXT
AS
$$
SELECT party_ranks.name
FROM current_factions_members
         JOIN factions ON current_factions_members.faction_id = factions.id
         JOIN party_ranks ON current_factions_members.rank_id = party_ranks.id
WHERE current_factions_members.user_uuid = get_user_faction_rank_name.user_uuid
  AND party_uuid = faction_uuid
$$ LANGUAGE sql;

CREATE OR REPLACE PROCEDURE delete_user_current_faction(user_uuid UUID, faction_uuid UUID)
AS
$$
WITH cte as (DELETE FROM faction_current_dtr_regen_players WHERE
    faction_current_dtr_regen_players.user_uuid = delete_user_current_faction.user_uuid AND
    faction_id =
    (SELECT id FROM factions WHERE party_uuid = faction_uuid) RETURNING faction_id)
DELETE
FROM current_factions_members
WHERE current_factions_members.user_uuid = delete_user_current_faction.user_uuid
  AND faction_id = (SELECT faction_id FROM cte)
$$ LANGUAGE sql;

CREATE OR REPLACE PROCEDURE upsert_user_current_faction(user_uuid UUID, faction_uuid UUID, rank_name TEXT)
AS
$$
WITH cte AS (DELETE FROM party_invites WHERE party_invites.user_uuid = upsert_user_current_faction.user_uuid AND
                                             party_uuid = faction_uuid)
INSERT
INTO current_factions_members (user_uuid, faction_id, rank_id)
VALUES (upsert_user_current_faction.user_uuid, (SELECT id FROM factions WHERE party_uuid = faction_uuid),
        (SELECT id FROM party_ranks WHERE name = rank_name))
ON CONFLICT (user_uuid) DO UPDATE SET rank_id = EXCLUDED.rank_id
WHERE current_factions_members.faction_id = EXCLUDED.faction_id
$$ LANGUAGE sql;

CREATE OR REPLACE FUNCTION get_user_is_in_faction(user_uuid UUID, faction_uuid UUID)
    RETURNS BOOLEAN AS
$$
SELECT EXISTS(SELECT *
              FROM current_factions_members
                       JOIN factions ON current_factions_members.faction_id = factions.id
              WHERE current_factions_members.user_uuid = get_user_is_in_faction.user_uuid
                AND party_uuid = faction_uuid)
$$ LANGUAGE sql;

CREATE OR REPLACE PROCEDURE handle_faction_disband(faction_uuid UUID)
AS
$$
WITH cte AS (UPDATE factions SET is_disbanded = true WHERE party_uuid = faction_uuid RETURNING id),
     _ AS (DELETE FROM faction_current_dtr_regen_players WHERE faction_id = (SELECT id FROM cte)),
     _1 AS (DELETE FROM current_parties_relations WHERE party_uuid = faction_uuid OR party_arg_uuid = faction_uuid)
DELETE
FROM current_factions_members
WHERE faction_id = (SELECT id FROM cte)
$$ LANGUAGE sql;

CREATE OR REPLACE PROCEDURE update_current_faction_leader(faction_uuid UUID, leader_uuid UUID)
AS
$$
WITH cte
         AS (UPDATE current_factions_members SET rank_id = (SELECT id FROM party_ranks WHERE name = 'co-leader') WHERE
        rank_id = (SELECT id FROM party_ranks WHERE name = 'leader') AND
        faction_id = (SELECT id FROM factions WHERE party_uuid = faction_uuid) RETURNING faction_id)
UPDATE current_factions_members
SET rank_id = (SELECT id FROM party_ranks WHERE name = 'leader')
WHERE user_uuid = leader_uuid
  AND faction_id = (SELECT faction_id FROM cte)
$$ LANGUAGE sql;

CREATE OR REPLACE FUNCTION get_faction_max_dtr(server_id INTEGER, faction_uuid UUID)
    RETURNS REAL
AS
$$
SELECT LEAST(COUNT(user_uuid) + 0.01,
             (SELECT dtr_max FROM server_data WHERE server_data.server_id = get_faction_max_dtr.server_id))
FROM current_factions_members
         JOIN factions ON current_factions_members.faction_id = factions.id
WHERE party_uuid = faction_uuid
$$ LANGUAGE sql;

CREATE OR REPLACE FUNCTION get_dtr_data(server_id INTEGER, party_uuid UUID)
    RETURNS TABLE
            (
                frozen_until               TIMESTAMPTZ,
                current_max_dtr            REAL,
                current_regen_adjusted_dtr REAL
            )
AS
$$
WITH cte AS (SELECT GREATEST(LEAST(EXTRACT(EPOCH FROM (NOW() - frozen_until)) /
                                   (SELECT dtr_max_time
                                    FROM server_data
                                    WHERE server_data.server_id = get_dtr_data.server_id),
                                   1.0),
                             0.0)                                                                          AS regen_percentage,
                    LEAST(COUNT(user_uuid) + 0.01, (SELECT dtr_max
                                                    FROM server_data
                                                    WHERE server_data.server_id = get_dtr_data.server_id)) AS current_max_dtr,
                    current_minimum_dtr,
                    frozen_until
             FROM faction_data
                      LEFT JOIN faction_current_dtr_regen_players
                                ON faction_data.faction_id = faction_current_dtr_regen_players.faction_id
                      JOIN factions ON factions.id = faction_data.faction_id
             WHERE factions.party_uuid = get_dtr_data.party_uuid
             GROUP BY frozen_until, current_minimum_dtr)
SELECT frozen_until,
       current_max_dtr,
       current_minimum_dtr +
       ((current_max_dtr - current_minimum_dtr) * regen_percentage) AS current_regen_adjusted_dtr -- minimum + (amount to be regen'd * regen percentage)
FROM cte
$$ LANGUAGE sql;

CREATE OR REPLACE FUNCTION get_7_factions(game_mode_name TEXT, server_name TEXT)
    RETURNS TABLE
            (
                name                       TEXT,
                party_uuid                 UUID,
                frozen_until               TIMESTAMPTZ,
                current_max_dtr            REAL,
                current_regen_adjusted_dtr REAL
            )
AS
$$
SELECT factions.name, party_uuid, frozen_until, current_max_dtr, current_regen_adjusted_dtr
FROM factions
         JOIN servers ON factions.server_id = servers.id
         JOIN LATERAL get_dtr_data(servers.id, party_uuid) ON TRUE
WHERE servers.game_mode_name = get_7_factions.game_mode_name
  AND servers.name = server_name
  AND is_disbanded = false
LIMIT 7
$$
    LANGUAGE sql;

CREATE OR REPLACE FUNCTION get_faction_data(party_uuid UUID)
    RETURNS TABLE
            (
                balance         INTEGER,
                home_world_name TEXT,
                home_x          INTEGER,
                home_y          INTEGER,
                home_z          INTEGER
            )
AS
$$
SELECT balance, home_world_name, home_x, home_y, home_z
FROM faction_data
         JOIN factions ON factions.id = faction_data.faction_id
WHERE factions.party_uuid = get_faction_data.party_uuid
$$ LANGUAGE sql;

CREATE OR REPLACE FUNCTION handle_dtr_death_return_result(faction_uuid UUID, server_id INTEGER,
                                                          new_dtr_regen_players UUID[], dtr_amount REAL)
    RETURNS TABLE
            (
                current_minimum_dtr REAL,
                frozen_until        TIMESTAMPTZ,
                dtr_freeze_timer    INTEGER
            )
AS
$$
DECLARE
    fac_id           INTEGER;
    dtr_freeze_timer INTEGER;
BEGIN
    SELECT id FROM factions WHERE party_uuid = faction_uuid INTO fac_id;

    DELETE
    FROM faction_current_dtr_regen_players
    WHERE faction_current_dtr_regen_players.faction_id = fac_id;

    SELECT server_data.dtr_freeze_timer
    INTO dtr_freeze_timer
    FROM server_data
    WHERE server_data.server_id = handle_dtr_death_return_result.server_id;

    INSERT
    INTO faction_current_dtr_regen_players (faction_id, user_uuid)
    VALUES (fac_id, UNNEST(new_dtr_regen_players));

    RETURN QUERY UPDATE faction_data
        SET current_minimum_dtr = GREATEST(get_dtr(server_id, faction_uuid) - dtr_amount,
                                           -get_faction_max_dtr(handle_dtr_death_return_result.server_id,
                                                                faction_uuid)), -- TODO -> this is so wasteful
            frozen_until = NOW() + dtr_freeze_timer * INTERVAL '1 second'
        WHERE faction_data.faction_id = fac_id
        RETURNING faction_data.current_minimum_dtr, faction_data.frozen_until, dtr_freeze_timer;
END;
$$
    LANGUAGE plpgsql;

CREATE OR REPLACE FUNCTION get_dtr(server_id INTEGER, party_uuid UUID)
    RETURNS REAL
AS
$$
WITH cte AS (SELECT GREATEST(LEAST(EXTRACT(EPOCH FROM (NOW() - frozen_until)) /
                                   (SELECT dtr_max_time
                                    FROM server_data
                                    WHERE server_data.server_id = get_dtr.server_id),
                                   1.0),
                             0.0)                                                                     AS regen_percentage,
                    LEAST(COUNT(user_uuid) + 0.01, (SELECT dtr_max
                                                    FROM server_data
                                                    WHERE server_data.server_id = get_dtr.server_id)) AS current_max_dtr,
                    current_minimum_dtr,
                    frozen_until
             FROM faction_data
                      LEFT JOIN faction_current_dtr_regen_players
                                ON faction_data.faction_id = faction_current_dtr_regen_players.faction_id
                      JOIN factions ON factions.id = faction_data.faction_id
             WHERE factions.party_uuid = get_dtr.party_uuid
             GROUP BY frozen_until, current_minimum_dtr)
SELECT current_minimum_dtr +
       ((current_max_dtr - current_minimum_dtr) * regen_percentage) AS current_regen_adjusted_dtr -- minimum + (amount to be regen'd * regen percentage)
FROM cte
$$ LANGUAGE sql;

CREATE OR REPLACE FUNCTION get_f_list_data(server_id INTEGER, party_uuids UUID[])
    RETURNS TABLE
            (
                name                       TEXT,
                party_uuid                 UUID,
                current_regen_adjusted_dtr REAL
            )
AS
$$
WITH cte AS (SELECT GREATEST(LEAST(EXTRACT(EPOCH FROM (NOW() - frozen_until)) /
                                   (SELECT dtr_max_time
                                    FROM server_data
                                    WHERE server_data.server_id = get_f_list_data.server_id),
                                   1.0),
                             0.0)                                                                             AS regen_percentage,
                    LEAST(COUNT(user_uuid) + 0.01, (SELECT dtr_max
                                                    FROM server_data
                                                    WHERE server_data.server_id = get_f_list_data.server_id)) AS current_max_dtr,
                    current_minimum_dtr,
                    name,
                    party_uuid
             FROM faction_data
                      JOIN faction_current_dtr_regen_players
                           ON faction_data.faction_id = faction_current_dtr_regen_players.faction_id
                      JOIN factions ON factions.id = faction_data.faction_id
             WHERE party_uuid = ANY (get_f_list_data.party_uuids)
             GROUP BY frozen_until, current_minimum_dtr, name, party_uuid)
SELECT name,
       party_uuid,
       current_minimum_dtr +
       ((current_max_dtr - current_minimum_dtr) * regen_percentage) AS current_regen_adjusted_dtr -- minimum + (amount to be regen'd * regen percentage)
FROM cte
$$ LANGUAGE sql;

CREATE OR REPLACE PROCEDURE update_faction_home(world_name TEXT, x INTEGER, y INTEGER, z INTEGER, pitch REAL, yaw REAL,
                                                party_uuid UUID)
AS
$$
UPDATE faction_data
SET home_world_name = world_name,
    home_x          = x,
    home_y          = y,
    home_z          = z,
    home_pitch      = pitch,
    home_yaw        = yaw
WHERE faction_id = (SELECT id FROM factions WHERE factions.party_uuid = update_faction_home.party_uuid)
$$ LANGUAGE sql;

CREATE OR REPLACE FUNCTION update_faction_balance_subtract_return_result(amount INTEGER, party_uuid UUID)
    RETURNS INTEGER
AS
$$
UPDATE faction_data
SET balance = balance - amount
WHERE faction_id =
      (SELECT id FROM factions WHERE factions.party_uuid = update_faction_balance_subtract_return_result.party_uuid)
  AND balance >= amount
RETURNING balance
$$ LANGUAGE sql;

CREATE OR REPLACE FUNCTION update_faction_balance_add_return_result(party_uuid UUID, reason TEXT, user_uuid UUID, amount INTEGER)
    RETURNS INTEGER
AS
$$
WITH cte
         AS (INSERT INTO faction_timestamps (faction_id, reason, user_uuid) VALUES ((SELECT id
                                                                                     FROM factions
                                                                                     WHERE factions.party_uuid =
                                                                                           update_faction_balance_add_return_result.party_uuid),
                                                                                    update_faction_balance_add_return_result.reason,
                                                                                    update_faction_balance_add_return_result.user_uuid) RETURNING faction_id)
UPDATE faction_data
SET balance = balance + amount
WHERE faction_id = (SELECT faction_id FROM cte)
RETURNING balance
$$ LANGUAGE sql;

CREATE OR REPLACE FUNCTION handle_update_faction_name_return_result(new_name TEXT, server_id INTEGER, faction_uuid UUID,
                                                                    chat_message TEXT, user_uuid UUID)
    RETURNS BOOLEAN
AS
$$
WITH cte AS (SELECT EXISTS(SELECT *
                           FROM factions
                           WHERE name = new_name
                             AND factions.server_id = handle_update_faction_name_return_result.server_id) AS exists), -- TODO -> account for disbanded
     id
         AS (UPDATE factions SET name = new_name WHERE party_uuid = faction_uuid AND NOT (SELECT exists FROM cte) RETURNING id)
INSERT
INTO faction_timestamps (faction_id, reason, user_uuid)
SELECT (SELECT id FROM id), chat_message, handle_update_faction_name_return_result.user_uuid
WHERE NOT (SELECT exists FROM cte)
RETURNING NOT (SELECT exists FROM cte)
$$ LANGUAGE sql;

CREATE OR REPLACE FUNCTION update_withdraw_faction_balance_return_results(faction_uuid UUID, amount INTEGER)
    RETURNS TABLE
            (
                withdraw_amount INTEGER,
                balance         INTEGER
            )
AS
$$
WITH cte AS (SELECT balance, faction_id
             FROM faction_data
                      JOIN factions ON faction_data.faction_id = factions.id
             WHERE party_uuid = faction_uuid)
UPDATE faction_data
SET balance = GREATEST(balance - amount, 0)
WHERE faction_id = (SELECT faction_id FROM cte)
RETURNING LEAST((SELECT balance FROM cte), amount), balance
$$ LANGUAGE sql;

CREATE OR REPLACE FUNCTION update_add_faction_minimum_dtr_return_name(faction_uuid UUID, amount INTEGER)
    RETURNS TEXT
AS
$$
WITH cte AS (SELECT name, id
             FROM factions
             WHERE party_uuid = faction_uuid)
UPDATE faction_data
SET current_minimum_dtr = current_minimum_dtr + amount
WHERE faction_id = (SELECT id FROM cte)
RETURNING (SELECT name FROM cte)
$$ LANGUAGE sql;

CREATE OR REPLACE FUNCTION update_set_faction_frozen_until_return_name(faction_uuid UUID, frozen_until TIMESTAMPTZ)
    RETURNS TEXT -- TODO -> this retroactively regens dtr if set to the past
AS
$$
WITH cte AS (SELECT name, id
             FROM factions
             WHERE party_uuid = faction_uuid)
UPDATE faction_data
SET frozen_until = update_set_faction_frozen_until_return_name.frozen_until
WHERE faction_id = (SELECT id FROM cte)
RETURNING (SELECT name FROM cte)
$$ LANGUAGE sql;

CREATE OR REPLACE PROCEDURE insert_dtr_regen_player(user_uuid UUID, party_uuid UUID)
AS
$$
INSERT INTO faction_current_dtr_regen_players (user_uuid, faction_id)
VALUES (insert_dtr_regen_player.user_uuid,
        (SELECT id FROM factions WHERE factions.party_uuid = insert_dtr_regen_player.party_uuid))
ON CONFLICT (user_uuid, faction_id) DO NOTHING
$$ LANGUAGE sql;

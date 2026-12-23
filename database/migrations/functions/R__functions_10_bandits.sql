CREATE OR REPLACE FUNCTION get_7_newest_bandits(game_mode_name TEXT, server_name TEXT)
    RETURNS TABLE
            (
                user_uuid            UUID,
                death_id             INTEGER,
                death_timestamp      TIMESTAMPTZ,
                expiration_timestamp TIMESTAMPTZ,
                bandit_message       TEXT
            )
AS
$$
SELECT user_uuid,
       death_id,
       user_deaths.timestamp,
       expiration_timestamp,
       bandit_message
FROM bandits
         JOIN user_deaths on bandits.death_id = user_deaths.id
         JOIN servers ON user_deaths.server_id = servers.id
WHERE servers.game_mode_name = get_7_newest_bandits.game_mode_name
  AND name = server_name
ORDER BY user_deaths.timestamp DESC
LIMIT 7
$$
    LANGUAGE sql;

CREATE OR REPLACE FUNCTION get_user_is_bandit(user_uuid UUID, server_id INTEGER, user_ip_bytes BYTEA)
    RETURNS BOOLEAN
AS
$$
WITH cte AS (SELECT EXISTS(SELECT *
                           FROM ip_exempt_uuids
                           WHERE ip_exempt_uuids.user_uuid = get_user_is_bandit.user_uuid
                             AND ip_exempt_uuids.server_id = get_user_is_bandit.server_id) AS is_ip_exempt)
SELECT EXISTS(SELECT expiration_timestamp
              FROM bandits
                       JOIN current_bandits ON bandits.id = current_bandits.bandit_id
              WHERE bandits.server_id = get_user_is_bandit.server_id
                AND expiration_timestamp > NOW()
                AND (bandits.user_uuid = get_user_is_bandit.user_uuid OR
                     (current_bandits.java_hmac_ip = user_ip_bytes AND NOT (SELECT is_ip_exempt FROM cte))))
$$
    LANGUAGE sql;

CREATE OR REPLACE PROCEDURE handle_insert_bandit(bandit_uuid UUID, server_id INTEGER, death_id INTEGER,
                                                 expiration TIMESTAMPTZ,
                                                 bandit_message TEXT, ip_bytes BYTEA)
AS
$$
WITH cte
         AS (INSERT INTO bandits (user_uuid, server_id, death_id, expiration_timestamp, bandit_message) VALUES (bandit_uuid,
                                                                                                                handle_insert_bandit.server_id,
                                                                                                                handle_insert_bandit.death_id,
                                                                                                                expiration,
                                                                                                                handle_insert_bandit.bandit_message) RETURNING *),
     _ AS (SELECT pg_notify('bandits',
                            (SELECT json_build_object('user_uuid', bandit_uuid, 'death_id', death_id, 'death_timestamp',
                                                      user_deaths.timestamp,
                                                      'expiration_timestamp', expiration, 'bandit_message',
                                                      bandit_message)::TEXT
                             FROM user_deaths)))
INSERT
INTO current_bandits (bandit_id, java_hmac_ip)
VALUES ((SELECT id FROM cte), handle_insert_bandit.ip_bytes)
$$
    LANGUAGE sql;

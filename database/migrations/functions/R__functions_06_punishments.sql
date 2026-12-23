CREATE OR REPLACE FUNCTION get_user_is_ip_exempt(user_uuid UUID, server_id INTEGER)
    RETURNS BOOLEAN AS
$$
SELECT EXISTS(SELECT 1
              FROM ip_exempt_uuids
              WHERE ip_exempt_uuids.user_uuid = get_user_is_ip_exempt.user_uuid
                AND ip_exempt_uuids.server_id = get_user_is_ip_exempt.server_id)
$$
    LANGUAGE sql;

CREATE OR REPLACE FUNCTION toggle_is_user_ip_exempt_returning_star(user_uuid UUID, server_id INTEGER)
    RETURNS SETOF ip_exempt_uuids AS
$$
WITH cte
         AS (INSERT INTO ip_exempt_uuids (user_uuid, server_id) VALUES (toggle_is_user_ip_exempt_returning_star.user_uuid,
                                                                        toggle_is_user_ip_exempt_returning_star.server_id) ON CONFLICT (user_uuid, server_id) DO NOTHING RETURNING *)
DELETE
FROM ip_exempt_uuids
WHERE ip_exempt_uuids.user_uuid = toggle_is_user_ip_exempt_returning_star.user_uuid
  AND ip_exempt_uuids.server_id = toggle_is_user_ip_exempt_returning_star.server_id
  AND NOT EXISTS(SELECT * FROM cte)
RETURNING *
$$ LANGUAGE sql;

CREATE OR REPLACE FUNCTION get_user_staff_rank_name(user_uuid UUID, server_id INTEGER)
    RETURNS TEXT AS
$$
SELECT name
FROM user_staff_ranks
         JOIN chat_ranks ON user_staff_ranks.chat_rank_id = chat_ranks.id
WHERE user_staff_ranks.user_uuid = get_user_staff_rank_name.user_uuid
  AND user_staff_ranks.server_id = get_user_staff_rank_name.server_id
$$ LANGUAGE sql;

CREATE OR REPLACE PROCEDURE upsert_user_staff_rank(user_uuid UUID, server_id INTEGER, staff_rank_name TEXT)
AS
$$
INSERT
INTO user_staff_ranks (user_uuid, server_id, chat_rank_id)
VALUES (upsert_user_staff_rank.user_uuid, upsert_user_staff_rank.server_id,
        (SELECT id FROM chat_ranks WHERE name = staff_rank_name))
ON CONFLICT (user_uuid, server_id) DO UPDATE SET chat_rank_id = EXCLUDED.chat_rank_id
$$ LANGUAGE sql;

CREATE OR REPLACE FUNCTION get_farthest_user_punishment(punishment_type_name TEXT, user_uuid UUID, server_id INTEGER)
    RETURNS TABLE
            (
                expiration TIMESTAMPTZ,
                reason     TEXT
            )
AS
$$
SELECT expiration, reason
FROM user_punishments
         JOIN punishment_types ON user_punishments.punishment_type_id = punishment_types.id
WHERE name = punishment_type_name
  AND user_punishments.user_uuid = get_farthest_user_punishment.user_uuid
  AND user_punishments.server_id = get_farthest_user_punishment.server_id
  AND expiration > NOW()
ORDER BY expiration DESC
LIMIT 1
$$ LANGUAGE sql;

CREATE OR REPLACE PROCEDURE insert_user_punishment(user_uuid UUID, server_id INTEGER, punishment_type_name TEXT,
                                                   reason TEXT, expiration TIMESTAMPTZ, ip_bytes BYTEA)
AS
$$
WITH cte AS
         (INSERT INTO user_punishments (user_uuid, server_id, punishment_type_id, reason, expiration) VALUES (insert_user_punishment.user_uuid,
                                                                                                              insert_user_punishment.server_id,
                                                                                                              (SELECT id FROM punishment_types WHERE name = punishment_type_name),
                                                                                                              insert_user_punishment.reason,
                                                                                                              insert_user_punishment.expiration) RETURNING id)
INSERT
INTO user_current_punishments (punishment_id, java_hmac_ip)
VALUES ((SELECT id FROM cte), insert_user_punishment.ip_bytes)
$$ LANGUAGE sql;

CREATE OR REPLACE FUNCTION get_farthest_user_ip_punishment(user_uuid UUID, ip_bytes BYTEA, server_id INTEGER,
                                                           punishment_type_name TEXT)
    RETURNS TABLE
            (
                expiration TIMESTAMPTZ,
                reason     TEXT
            )
AS
$$
SELECT expiration, reason
FROM user_punishments
         JOIN user_current_punishments ON user_punishments.id = user_current_punishments.punishment_id
         JOIN punishment_types ON user_punishments.punishment_type_id = punishment_types.id
WHERE user_punishments.user_uuid != get_farthest_user_ip_punishment.user_uuid
  AND user_current_punishments.java_hmac_ip = get_farthest_user_ip_punishment.ip_bytes
  AND user_punishments.server_id = get_farthest_user_ip_punishment.server_id
  AND name = get_farthest_user_ip_punishment.punishment_type_name
  AND (NOT EXISTS(SELECT *
                  FROM ip_exempt_uuids
                  WHERE ip_exempt_uuids.user_uuid = get_farthest_user_ip_punishment.user_uuid
                    AND ip_exempt_uuids.server_id = get_farthest_user_ip_punishment.server_id))
ORDER BY expiration DESC
LIMIT 1
$$ LANGUAGE sql;

CREATE OR REPLACE FUNCTION reduce_user_punishments_by_type_returning_star(user_uuid UUID, server_id INTEGER, punishment_name TEXT)
    RETURNS SETOF user_punishments
AS
$$
UPDATE user_punishments
SET expiration = NOW()
WHERE user_punishments.user_uuid = reduce_user_punishments_by_type_returning_star.user_uuid
  AND user_punishments.server_id = reduce_user_punishments_by_type_returning_star.server_id
  AND punishment_type_id = (SELECT id FROM punishment_types WHERE name = punishment_name)
RETURNING *
$$ LANGUAGE sql;

CREATE OR REPLACE FUNCTION reduce_user_punishments_by_type_by_length_returning_star(user_uuid UUID, server_id INTEGER,
                                                                                    punishment_name TEXT,
                                                                                    length_minutes INTEGER)
    RETURNS SETOF user_punishments
AS
$$
UPDATE user_punishments
SET expiration = NOW()
WHERE user_punishments.user_uuid = reduce_user_punishments_by_type_by_length_returning_star.user_uuid
  AND user_punishments.server_id = reduce_user_punishments_by_type_by_length_returning_star.server_id
  AND punishment_type_id = (SELECT id FROM punishment_types WHERE name = punishment_name)
  AND expiration BETWEEN NOW() AND NOW() + length_minutes * INTERVAL '1 minute'
RETURNING *
$$ LANGUAGE sql;

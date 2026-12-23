CREATE OR REPLACE FUNCTION get_user_referral_data(user_uuid UUID, ip_bytes BYTEA)
    RETURNS TABLE
            (
                "exists"                BOOLEAN,
                nullable_refferer       TEXT,
                ip_exists               BOOLEAN,
                nullable_refferer_bytes BYTEA
            )
AS
$$
WITH cte AS (SELECT referrer
             FROM user_referrals
             WHERE user_referrals.user_uuid = get_user_referral_data.user_uuid),
     foo AS (SELECT java_aes_referrer
             FROM ip_referrals
             WHERE java_hmac_ip = ip_bytes)
SELECT (SELECT EXISTS(SELECT * FROM cte) AS exists),
       (SELECT referrer FROM cte),
       (SELECT EXISTS(SELECT * FROM foo) AS ip_exists),
       (SELECT java_aes_referrer FROM foo)
$$ LANGUAGE sql;

CREATE OR REPLACE PROCEDURE insert_user_referral(ip_bytes BYTEA, referrer_bytes BYTEA, user_uuid uuid, referrer TEXT)
AS
$$
WITH _
         AS (INSERT INTO ip_referrals (java_hmac_ip, java_aes_referrer) VALUES (ip_bytes, referrer_bytes) ON CONFLICT DO NOTHING)
INSERT
INTO user_referrals (user_uuid, referrer)
VALUES (insert_user_referral.user_uuid, insert_user_referral.referrer)
ON CONFLICT DO NOTHING
$$ LANGUAGE sql;

CREATE OR REPLACE PROCEDURE handle_upsert_user_referral(user_uuid UUID, "timestamp" TIMESTAMPTZ, ip_bytes BYTEA,
                                                        player_name TEXT)
AS
$$
WITH cte AS (INSERT INTO user_referrals (user_uuid, timestamp)
    VALUES (handle_upsert_user_referral.user_uuid, handle_upsert_user_referral.timestamp)
    ON CONFLICT (user_uuid) DO UPDATE SET timestamp = EXCLUDED.timestamp RETURNING *),
     _ AS (INSERT INTO ip_referrals (java_hmac_ip) VALUES (ip_bytes) ON CONFLICT DO NOTHING)
SELECT pg_notify('referrals',
                 (SELECT json_build_object('player_uuid', cte.user_uuid, 'referrer', cte.referrer, 'timestamp',
                                           cte.timestamp, 'row_number',
                                           (SELECT ROW_NUMBER() over (ORDER BY user_referrals.timestamp)
                                            FROM user_referrals
                                            WHERE user_referrals.user_uuid = handle_upsert_user_referral.user_uuid),
                                           'player_name', handle_upsert_user_referral.player_name)::TEXT
                  FROM cte))
$$ LANGUAGE sql;

CREATE OR REPLACE FUNCTION get_10_newest_players()
    RETURNS TABLE
            (
                user_uuid   UUID,
                referrer    TEXT,
                "timestamp" TIMESTAMPTZ,
                row_number  INTEGER
            )
AS
$$
SELECT user_uuid, referrer, timestamp, ROW_NUMBER() OVER (ORDER BY timestamp) AS row_number
FROM user_referrals
ORDER BY timestamp DESC
LIMIT 10
$$
    LANGUAGE sql;

CREATE OR REPLACE FUNCTION get_user_diamond_ores_mined(user_uuid UUID, server_id INTEGER)
    RETURNS INTEGER
AS
$$
SELECT amount
FROM user_diamond_ores_mined
WHERE user_diamond_ores_mined.user_uuid = get_user_diamond_ores_mined.user_uuid
  AND user_diamond_ores_mined.server_id = get_user_diamond_ores_mined.server_id
$$ LANGUAGE sql;

CREATE OR REPLACE FUNCTION handle_diamond_ores_mined_upsert_return_results(user_uuid UUID, server_id INTEGER, amount INTEGER, party_uuid UUID)
    RETURNS TABLE
            (
                user_diamonds_mined    INTEGER,
                faction_diamonds_mined INTEGER
            ) -- TODO record
AS
$$
WITH cte
         AS (INSERT INTO user_diamond_ores_mined (user_uuid, server_id, amount) VALUES (handle_diamond_ores_mined_upsert_return_results.user_uuid,
                                                                                        handle_diamond_ores_mined_upsert_return_results.server_id,
                                                                                        handle_diamond_ores_mined_upsert_return_results.amount) ON CONFLICT (user_uuid, server_id) DO UPDATE SET
        amount = user_diamond_ores_mined.amount +
                 EXCLUDED.amount RETURNING amount AS user_diamonds_mined),
     foo AS (
         INSERT
             INTO faction_diamond_ores_mined (faction_id, amount)
                 SELECT id, handle_diamond_ores_mined_upsert_return_results.amount
                 FROM factions
                 WHERE factions.party_uuid = handle_diamond_ores_mined_upsert_return_results.party_uuid
                   AND factions.server_id = handle_diamond_ores_mined_upsert_return_results.server_id
                   AND handle_diamond_ores_mined_upsert_return_results.party_uuid IS NOT NULL
                 ON CONFLICT (faction_id) DO UPDATE SET amount =
                         faction_diamond_ores_mined.amount +
                         EXCLUDED.amount RETURNING amount AS faction_diamonds_mined)
SELECT (SELECT user_diamonds_mined FROM cte)    AS user_diamonds_mined,
       (SELECT faction_diamonds_mined FROM foo) AS faction_diamonds_mined
$$ LANGUAGE sql;

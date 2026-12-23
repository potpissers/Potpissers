CREATE OR REPLACE FUNCTION get_14_newest_network_supply_drops()
    RETURNS TABLE
            (
                id                          INTEGER,
                server_name                 TEXT,
                game_mode_name              TEXT,
                start_timestamp             TIMESTAMPTZ,

                nullable_server_koth_id     INTEGER,
                is_koth_movement_restricted BOOLEAN,
                world_name                  TEXT,
                x                           INTEGER,
                y                           INTEGER,
                z                           INTEGER,
                radius                      INTEGER,
                chest_open_timestamp        TIMESTAMPTZ,
                loot_factor                 INTEGER,
                restock_timer               INTEGER,
                restock_amount              INTEGER,

                end_timestamp               TIMESTAMPTZ,
                win_message                 TEXT
            )
AS
$$
SELECT supply_drops.id,
       servers.name,
       game_mode_name,
       start_timestamp,
       nullable_server_koth_id,
       is_koth_movement_restricted,
       world_name,
       x,
       y,
       z,
       radius,
       chest_open_timestamp,
       loot_factor,
       restock_timer,
       restock_amount,
       end_timestamp,
       win_message
FROM supply_drops
         JOIN servers ON supply_drops.server_id = servers.id
WHERE end_timestamp IS NOT NULL
ORDER BY end_timestamp
LIMIT 14
$$
    LANGUAGE sql;

CREATE OR REPLACE FUNCTION get_14_newest_network_supply_drops(server_name TEXT, game_mode_name TEXT)
    RETURNS TABLE
            (
                id                          INTEGER,
                server_name                 TEXT,
                game_mode_name              TEXT,
                start_timestamp             TIMESTAMPTZ,

                nullable_server_koth_id     INTEGER,
                is_koth_movement_restricted BOOLEAN,
                world_name                  TEXT,
                x                           INTEGER,
                y                           INTEGER,
                z                           INTEGER,
                radius                      INTEGER,
                chest_open_timestamp        TIMESTAMPTZ,
                loot_factor                 INTEGER,
                restock_timer               INTEGER,
                restock_amount              INTEGER,

                end_timestamp               TIMESTAMPTZ,
                win_message                 TEXT
            )
AS
$$
SELECT supply_drops.id,
       servers.name,
       servers.game_mode_name,
       start_timestamp,
       nullable_server_koth_id,
       is_koth_movement_restricted,
       world_name,
       x,
       y,
       z,
       radius,
       chest_open_timestamp,
       loot_factor,
       restock_timer,
       restock_amount,
       end_timestamp,
       win_message
FROM supply_drops
         JOIN servers ON supply_drops.server_id = servers.id
WHERE end_timestamp IS NOT NULL
  AND servers.name = get_14_newest_network_supply_drops.server_name
  AND servers.game_mode_name = get_14_newest_network_supply_drops.game_mode_name
ORDER BY end_timestamp
LIMIT 14
$$
    LANGUAGE sql;

CREATE OR REPLACE FUNCTION insert_supply_drop_return_data(server_id INTEGER,
                                                          world_name TEXT,
                                                          x INTEGER, y INTEGER, z INTEGER, radius INTEGER,
                                                          chest_open_timestamp TIMESTAMPTZ,
                                                          restock_timer INTEGER,
                                                          restock_amount INTEGER,
                                                          nullable_server_koth_id INTEGER,
                                                          is_koth_movement_restricted BOOLEAN)
    RETURNS TABLE
            (
                loot_factor    INTEGER,
                supply_drop_id INTEGER
            )
AS
$$
INSERT INTO supply_drops (server_id, start_timestamp, world_name, x, y, z, radius, chest_open_timestamp, loot_factor,
                          restock_timer, restock_amount, nullable_server_koth_id, is_koth_movement_restricted)
VALUES (insert_supply_drop_return_data.server_id, NOW(),
        insert_supply_drop_return_data.world_name,
        insert_supply_drop_return_data.x, insert_supply_drop_return_data.y,
        insert_supply_drop_return_data.z, insert_supply_drop_return_data.radius,
        insert_supply_drop_return_data.chest_open_timestamp,
        (SELECT default_koth_loot_factor
         FROM server_data
         WHERE server_data.server_id = insert_supply_drop_return_data.server_id),
        insert_supply_drop_return_data.restock_timer,
        insert_supply_drop_return_data.restock_amount,
        insert_supply_drop_return_data.nullable_server_koth_id,
        insert_supply_drop_return_data.is_koth_movement_restricted)
RETURNING loot_factor, id
$$
    LANGUAGE sql;

CREATE OR REPLACE PROCEDURE insert_supply_drop_round(id INTEGER, bytes BYTEA)
AS
$$
WITH _ AS (
    UPDATE supply_drop_rounds
        SET end_timestamp = NOW()
        WHERE supply_drop_id = insert_supply_drop_round.id
            AND end_timestamp IS NULL)
INSERT
INTO supply_drop_rounds (supply_drop_id, java_chest_location_coordinates)
VALUES (insert_supply_drop_round.id, bytes)
$$
    LANGUAGE sql;

CREATE OR REPLACE FUNCTION insert_supply_drop_round_data_return_data_if_continuing(id INTEGER)
    RETURNS SETOF supply_drops
AS
$$
SELECT *
FROM supply_drops
WHERE supply_drops.id = insert_supply_drop_round_data_return_data_if_continuing.id
  AND EXISTS(SELECT *
             FROM supply_drops
             WHERE supply_drops.id = insert_supply_drop_round_data_return_data_if_continuing.id
               AND (SELECT COUNT(*)
                    FROM supply_drop_rounds
                    WHERE supply_drop_id = insert_supply_drop_round_data_return_data_if_continuing.id) < restock_amount)
$$
    LANGUAGE sql;

CREATE OR REPLACE PROCEDURE upsert_supply_drop_round_data(id INTEGER, user_uuid UUID, party_uuid UUID) -- TODO -> make this message the player with an update
AS
$$
WITH cte AS (SELECT EXISTS(SELECT *
                           FROM supply_drops
                           WHERE end_timestamp IS NULL
                             AND supply_drops.id = upsert_supply_drop_round_data.id) AS isnt_expired)
INSERT
INTO supply_drops_rounds_item_data (supply_drop_round_id, user_uuid, party_uuid, chests_looted)
SELECT (SELECT supply_drop_rounds.id
        FROM supply_drop_rounds
        WHERE supply_drop_id = upsert_supply_drop_round_data.id
          AND end_timestamp IS NULL),
       upsert_supply_drop_round_data.user_uuid,
       upsert_supply_drop_round_data.party_uuid,
       1
FROM cte
WHERE isnt_expired
ON CONFLICT (supply_drop_round_id, user_uuid) DO UPDATE SET chests_looted = supply_drops_rounds_item_data.chests_looted + 1
$$
    LANGUAGE sql;

CREATE OR REPLACE FUNCTION get_supply_drop_winner_data(supply_drop_id INTEGER)
    RETURNS TABLE
            (
                highest_user_uuid    UUID,
                highest_user_amount  INTEGER,
                highest_party_uuid   UUID,
                highest_party_amount INTEGER
            )
AS
$$
WITH cte AS (SELECT id
             FROM supply_drop_rounds
             WHERE supply_drop_rounds.supply_drop_id = get_supply_drop_winner_data.supply_drop_id),
     foo AS (SELECT user_uuid, SUM(chests_looted) AS total_chests_looted
             FROM supply_drops_rounds_item_data
             WHERE supply_drop_round_id IN (SELECT id FROM cte)
             GROUP BY user_uuid
             ORDER BY total_chests_looted DESC
             LIMIT 1),
     bar AS (SELECT party_uuid, SUM(chests_looted) AS total_chests_looted
             FROM supply_drops_rounds_item_data
             WHERE supply_drop_round_id IN (SELECT id FROM cte)
               AND party_uuid IS NOT NULL
             GROUP BY party_uuid
             ORDER BY total_chests_looted DESC
             LIMIT 1)
SELECT user_uuid,
       total_chests_looted,
       (SELECT party_uuid FROM bar),
       (SELECT total_chests_looted FROM bar)
FROM foo
$$
    LANGUAGE sql;

CREATE OR REPLACE PROCEDURE update_finished_supply_drop(message TEXT, supply_drop_id INTEGER)
AS
$$
UPDATE supply_drops
SET end_timestamp = NOW(),
    win_message   = message
WHERE id = supply_drop_id
$$
    LANGUAGE sql;

CREATE OR REPLACE PROCEDURE insert_loot_table_entry(loot_table_id INTEGER, entry_name TEXT, entry_chance DOUBLE PRECISION)
AS
$$
INSERT
INTO loot_table_entries (loot_table_id, entry_name, entry_chance)
VALUES (insert_loot_table_entry.loot_table_id, insert_loot_table_entry.entry_name, insert_loot_table_entry.entry_chance)
ON CONFLICT (loot_table_id, entry_name, entry_chance) DO NOTHING
$$ LANGUAGE sql;

CREATE OR REPLACE FUNCTION get_server_loot_chests(server_id INTEGER)
    RETURNS TABLE
            (
                world_name      TEXT,
                x               INTEGER,
                y               INTEGER,
                z               INTEGER,
                loot_table_name TEXT,
                min_amount      INTEGER,
                loot_variance   INTEGER,
                restock_time    INTEGER,
                direction       TEXT,
                block_type      TEXT
            )
AS
$$
SELECT world_name,
       x,
       y,
       z,
       loot_table_name,
       min_amount,
       loot_variance,
       restock_time,
       direction,
       block_type
FROM server_loot_chests
         JOIN loot_tables ON server_loot_chests.loot_table_id = loot_tables.id
WHERE server_loot_chests.server_id = get_server_loot_chests.server_id;
$$ LANGUAGE sql;

CREATE OR REPLACE PROCEDURE delete_server_loot_chest(server_id INTEGER, world_name TEXT, x INTEGER, y INTEGER, z INTEGER
)
AS
$$
DELETE
FROM server_loot_chests
WHERE server_loot_chests.server_id = delete_server_loot_chest.server_id
  AND server_loot_chests.world_name = delete_server_loot_chest.world_name
  AND server_loot_chests.x = delete_server_loot_chest.x
  AND server_loot_chests.y = delete_server_loot_chest.y
  AND server_loot_chests.z = delete_server_loot_chest.z
$$ LANGUAGE sql;

CREATE OR REPLACE PROCEDURE upsert_loot_table_chest(
    server_id INTEGER,
    loot_table_name TEXT,
    world_name TEXT,
    x INTEGER,
    y INTEGER,
    z INTEGER,
    min_amount INTEGER,
    loot_variance INTEGER,
    restock_time INTEGER,
    direction TEXT,
    block_type TEXT
)
AS
$$
WITH cte
         AS (INSERT INTO loot_tables (server_id, loot_table_name) VALUES (upsert_loot_table_chest.server_id,
                                                                          upsert_loot_table_chest.loot_table_name) ON CONFLICT (server_id, loot_table_name) DO UPDATE SET loot_table_name = EXCLUDED.loot_table_name RETURNING id)
INSERT
INTO server_loot_chests (server_id, world_name, x, y, z, loot_table_id, min_amount, loot_variance, restock_time,
                         direction, block_type)
VALUES (upsert_loot_table_chest.server_id, upsert_loot_table_chest.world_name, upsert_loot_table_chest.x,
        upsert_loot_table_chest.y, upsert_loot_table_chest.z, (SELECT id FROM cte), upsert_loot_table_chest.min_amount,
        upsert_loot_table_chest.loot_variance,
        upsert_loot_table_chest.restock_time, upsert_loot_table_chest.direction, upsert_loot_table_chest.block_type)
ON CONFLICT (server_id, world_name, x, y, z) DO UPDATE SET loot_table_id = EXCLUDED.loot_table_id,
                                                           min_amount    = EXCLUDED.min_amount,
                                                           loot_variance = EXCLUDED.loot_variance,
                                                           restock_time  = EXCLUDED.restock_time,
                                                           direction     = EXCLUDED.direction,
                                                           block_type    = EXCLUDED.block_type
$$ LANGUAGE sql;

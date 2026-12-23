CREATE OR REPLACE FUNCTION get_kit_names()
    RETURNS TEXT[] AS
$$
SELECT ARRAY(
               SELECT kit_name
               FROM kits);
$$ LANGUAGE sql;

CREATE OR REPLACE PROCEDURE upsert_default_kit(kit_name TEXT, bukkit_default_loadout BYTEA)
AS
$$
INSERT INTO kits (kit_name, bukkit_default_loadout)
VALUES (upsert_default_kit.kit_name, upsert_default_kit.bukkit_default_loadout)
ON CONFLICT (kit_name) DO UPDATE SET bukkit_default_loadout = EXCLUDED.bukkit_default_loadout
$$
    LANGUAGE sql;

CREATE OR REPLACE FUNCTION delete_default_kit_return_remaining_names(kit_name TEXT)
    RETURNS TEXT[]
AS
$$
WITH cte AS (
    DELETE
        FROM kits -- TODO -> handle cascade
            WHERE kits.kit_name = delete_default_kit_return_remaining_names.kit_name)
SELECT array_agg(kits.kit_name)
FROM kits
$$
    LANGUAGE sql;

CREATE OR REPLACE PROCEDURE update_default_kit_name(kit_name TEXT, server_id INTEGER)
AS
$$
UPDATE server_data
SET default_kit_name = kit_name
WHERE server_data.server_id = update_default_kit_name.server_id
$$
    LANGUAGE sql;

CREATE OR REPLACE FUNCTION get_kit_bukkit_default_contents(kit_name TEXT)
    RETURNS BYTEA AS
$$
SELECT bukkit_default_loadout
FROM kits
WHERE kits.kit_name = get_kit_bukkit_default_contents.kit_name
$$ LANGUAGE sql;

CREATE OR REPLACE FUNCTION get_server_consumable_kit_names(server_id INTEGER)
    RETURNS TEXT[] AS
$$
SELECT ARRAY(SELECT kit_name
             FROM server_consumable_kits
             WHERE server_consumable_kits.server_id = get_server_consumable_kit_names.server_id)
$$ LANGUAGE sql;

CREATE OR REPLACE PROCEDURE upsert_server_consumable_kit(server_id INTEGER, kit_name TEXT, bukkit_kit_contents BYTEA,
                                                         cooldown INTEGER)
AS
$$
INSERT INTO server_consumable_kits (server_id, kit_name, bukkit_kit_contents, cooldown)
VALUES (upsert_server_consumable_kit.server_id, upsert_server_consumable_kit.kit_name,
        upsert_server_consumable_kit.bukkit_kit_contents, upsert_server_consumable_kit.cooldown)
ON CONFLICT (server_id, kit_name) DO UPDATE SET bukkit_kit_contents = EXCLUDED.bukkit_kit_contents,
                                                cooldown            = EXCLUDED.cooldown
$$ LANGUAGE sql;

CREATE OR REPLACE FUNCTION get_nullable_newest_server_consumable_kits_data_timestamp(user_uuid UUID, server_id INTEGER, kit_name TEXT)
    RETURNS TABLE
            (
                id                  INTEGER,
                bukkit_kit_contents BYTEA,
                cooldown            INTEGER,
                "timestamp"         TIMESTAMPTZ
            )
AS
$$
SELECT id, bukkit_kit_contents, cooldown, timestamp
FROM user_consumable_kits_history
         JOIN server_consumable_kits
              ON server_consumable_kits.id = user_consumable_kits_history.kit_id
WHERE user_consumable_kits_history.user_uuid = get_nullable_newest_server_consumable_kits_data_timestamp.user_uuid
  AND server_consumable_kits.server_id = get_nullable_newest_server_consumable_kits_data_timestamp.server_id
  AND server_consumable_kits.kit_name = get_nullable_newest_server_consumable_kits_data_timestamp.kit_name
ORDER BY timestamp DESC
LIMIT 1
$$ LANGUAGE sql;

CREATE OR REPLACE PROCEDURE insert_user_consumable_kit_history_entry(user_uuid UUID, kit_id INTEGER)
AS
$$
INSERT INTO user_consumable_kits_history (user_uuid, kit_id)
VALUES (insert_user_consumable_kit_history_entry.user_uuid, insert_user_consumable_kit_history_entry.kit_id)
$$ LANGUAGE sql;

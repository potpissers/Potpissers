CREATE OR REPLACE FUNCTION get_is_koth_active(server_id INTEGER)
    RETURNS BOOLEAN
AS
$$
SELECT EXISTS (SELECT * FROM koths WHERE server_id = get_is_koth_active.server_id AND end_timestamp IS NULL)
$$ LANGUAGE sql;

CREATE OR REPLACE FUNCTION get_arena_names(server_id INTEGER)
    RETURNS TEXT[] AS
$$
SELECT ARRAY(SELECT name
             FROM server_arenas
                      JOIN arena_data ON server_arenas.arena_id = arena_data.id
             WHERE server_arenas.server_id = get_arena_names.server_id)
$$ LANGUAGE sql;

CREATE OR REPLACE FUNCTION upsert_server_arena_return_id(name TEXT, creator TEXT, server_id INTEGER)
    RETURNS INTEGER
AS
$$
WITH cte
         AS (INSERT INTO arena_data (name, creator) VALUES (upsert_server_arena_return_id.name,
                                                            upsert_server_arena_return_id.creator) ON CONFLICT (name) DO UPDATE SET creator = EXCLUDED.creator RETURNING id)
INSERT
INTO server_arenas (arena_id, server_id)
VALUES ((SELECT id FROM cte), upsert_server_arena_return_id.server_id)
RETURNING id
$$ LANGUAGE sql;

CREATE OR REPLACE FUNCTION get_server_arena_name_exists(name TEXT, server_id INTEGER)
    RETURNS BOOLEAN AS
$$
SELECT EXISTS(SELECT *
              FROM server_arenas
                       JOIN arena_data ON server_arenas.arena_id = arena_data.id
              WHERE arena_data.name = get_server_arena_name_exists.name
                AND server_arenas.server_id = get_server_arena_name_exists.server_id)
$$ LANGUAGE sql;

CREATE OR REPLACE FUNCTION delete_server_arena_return_id(name TEXT, server_id INTEGER)
    RETURNS INTEGER AS
$$
DELETE
FROM server_arenas
WHERE id = (SELECT server_arenas.id
            FROM server_arenas
                     JOIN arena_data ON server_arenas.arena_id = arena_data.id
            WHERE arena_data.name = delete_server_arena_return_id.name
              AND server_arenas.server_id = delete_server_arena_return_id.server_id)
RETURNING id
$$ LANGUAGE sql;

CREATE OR REPLACE FUNCTION get_arena_data(arena_id INTEGER)
    RETURNS TABLE
            (
                name    TEXT,
                creator TEXT
            )
AS
$$
SELECT name, creator
FROM arena_data
         LEFT JOIN server_koths ON arena_data.id = server_koths.arena_id
         LEFT JOIN server_arenas ON arena_data.id = server_arenas.arena_id
WHERE server_arenas.id = get_arena_data.arena_id
   OR server_koths.id = get_arena_data.arena_id
$$ LANGUAGE sql;

CREATE OR REPLACE FUNCTION upsert_server_koth_return_id(arena_name TEXT, arena_creator TEXT, server_id INTEGER,
                                                        world_name TEXT, x INTEGER,
                                                        y INTEGER, z INTEGER)
    RETURNS INTEGER
AS
$$
WITH cte AS
         (
             INSERT INTO arena_data (name, creator)
                 VALUES (arena_name, arena_creator)
                 ON CONFLICT (name) DO UPDATE SET creator = EXCLUDED.creator
                 RETURNING id)
INSERT
INTO server_koths (arena_id, server_id, world, x, y, z)
VALUES ((SELECT id FROM cte), upsert_server_koth_return_id.server_id, world_name, upsert_server_koth_return_id.x,
        upsert_server_koth_return_id.y, upsert_server_koth_return_id.z)
ON CONFLICT (arena_id, server_id) DO UPDATE SET world = EXCLUDED.world,
                                                x     = EXCLUDED.x,
                                                y     = EXCLUDED.y,
                                                z     = EXCLUDED.z
RETURNING id
$$ LANGUAGE sql;

CREATE OR REPLACE FUNCTION delete_server_koth_return_id(koth_name TEXT, server_id INTEGER)
    RETURNS INTEGER
AS
$$
DELETE
FROM server_koths
WHERE arena_id = (SELECT id FROM arena_data WHERE name = koth_name)
  AND server_koths.server_id = delete_server_koth_return_id.server_id
RETURNING id
$$ LANGUAGE sql;

CREATE OR REPLACE FUNCTION get_server_koth_datas(server_id INTEGER)
    RETURNS TABLE
            (
                world   TEXT,
                x       INTEGER,
                y       INTEGER,
                z       INTEGER,
                name    TEXT,
                CREATOR text
            )
AS
$$
SELECT world, x, y, z, name, creator
FROM server_koths
         JOIN arena_data ON server_koths.arena_id = arena_data.id
WHERE server_koths.server_id = get_server_koth_datas.server_id
$$ LANGUAGE sql;

CREATE OR REPLACE FUNCTION get_server_koth_id(koth_name TEXT, server_id INTEGER)
    RETURNS INTEGER
AS
$$
SELECT server_koths.id
FROM server_koths
         JOIN arena_data ON server_koths.arena_id = arena_data.id
WHERE name = koth_name
  AND server_koths.server_id = get_server_koth_id.server_id
$$ LANGUAGE sql;

CREATE OR REPLACE FUNCTION update_koths_capper_return_optional_data(server_koth_id INTEGER, user_uuid UUID)
    RETURNS TABLE
            (
                name      TEXT,
                max_timer INTEGER
            )
AS
$$
WITH cte AS (SELECT koths.id, name, max_timer
             FROM koths
                      JOIN server_koths ON koths.server_koths_id = server_koths.id
                      JOIN arena_data ON server_koths.arena_id = arena_data.id
             WHERE server_koths_id = server_koth_id
               AND end_timestamp IS NULL
               AND capping_user_uuid IS NULL)
UPDATE koths
SET capping_user_uuid = user_uuid
WHERE id = (SELECT id FROM cte)
RETURNING (SELECT name FROM cte), (SELECT max_timer FROM cte)
$$ LANGUAGE sql;

CREATE OR REPLACE PROCEDURE update_knocked_koth_user_uuid(user_uuid UUID, server_koth_id INTEGER)
AS
$$
UPDATE koths
SET capping_user_uuid = NULL
WHERE capping_user_uuid = user_uuid
  AND server_koths_id = server_koth_id
$$ LANGUAGE sql;

CREATE OR REPLACE FUNCTION update_successful_koth_capture_return_loot_factor(party_uuid UUID, server_koth_id INTEGER)
    RETURNS INTEGER
AS
$$
UPDATE koths
SET end_timestamp      = NOW(),
    capping_party_uuid = party_uuid
WHERE server_koths_id = server_koth_id
  AND end_timestamp IS NULL
RETURNING loot_factor
$$ LANGUAGE sql;

CREATE OR REPLACE FUNCTION handle_server_koth_toggle_return_star(koth_name TEXT, server_id INTEGER,
                                                                 koth_max_timer INTEGER,
                                                                 koth_is_movement_restricted BOOLEAN)
    RETURNS SETOF koths
AS
$$
WITH cte AS (SELECT server_koths.id
             FROM server_koths
                      JOIN arena_data ON server_koths.arena_id = arena_data.id
             WHERE name = koth_name
               AND server_koths.server_id = handle_server_koth_toggle_return_star.server_id),
     _ AS (DELETE FROM koths WHERE end_timestamp IS NULL AND
                                                        server_koths_id = (SELECT id FROM cte))
INSERT
INTO koths (server_koths_id, loot_factor, max_timer, is_movement_restricted)
SELECT (SELECT id FROM cte),
       (SELECT server_data.default_koth_loot_factor
        FROM server_data
        WHERE server_data.server_id = handle_server_koth_toggle_return_star.server_id),
       koth_max_timer,
       koth_is_movement_restricted
WHERE NOT EXISTS(SELECT *
                 FROM koths
                 WHERE end_timestamp IS NULL
                   AND server_koths_id = (SELECT id FROM cte))
RETURNING *
$$ LANGUAGE sql;

CREATE OR REPLACE FUNCTION toggle_active_koth_is_movement_restricted_return_result(koth_name TEXT, server_id INTEGER)
    RETURNS BOOLEAN
AS
$$
UPDATE koths
SET is_movement_restricted = NOT is_movement_restricted
WHERE end_timestamp IS NULL
  AND id = (SELECT server_koths.id
            FROM arena_data
                     JOIN server_koths ON arena_data.id = server_koths.arena_id
            WHERE name = koth_name
              AND server_koths.server_id = toggle_active_koth_is_movement_restricted_return_result.server_id)
RETURNING is_movement_restricted
$$ LANGUAGE sql;

CREATE OR REPLACE FUNCTION get_14_newest_network_koths()
    RETURNS TABLE
            (
                server_koths_id        INTEGER,
                start_timestamp        TIMESTAMPTZ,
                loot_factor            INTEGER,
                max_timer              INTEGER,
                is_movement_restricted BOOLEAN,
                capping_user_uuid      UUID,
                end_timestamp          TIMESTAMPTZ,
                capping_party_uuid     UUID,
                world                  TEXT,
                cap_message            TEXT,
                x                      INTEGER,
                y                      INTEGER,
                z                      INTEGER,
                game_mode_name         TEXT,
                server_name            TEXT,
                arena_name             TEXT,
                creator                TEXT

            )
AS
$$
SELECT server_koths_id,
       start_timestamp,
       loot_factor,
       max_timer,
       is_movement_restricted,
       CASE WHEN end_timestamp IS NOT NULL THEN capping_user_uuid END AS capping_user_uuid,
       end_timestamp,
       capping_party_uuid,
       cap_message,
       world,
       x,
       y,
       z,
       game_mode_name,
       servers.name                                                   AS server_name,
       arena_data.name                                                AS arena_name,
       creator
FROM koths
         JOIN server_koths ON server_koths_id = server_koths.id
         JOIN servers ON servers.id = server_koths.server_id
         JOIN arena_data ON arena_data.id = server_koths.arena_id
WHERE end_timestamp IS NOT NULL
ORDER BY end_timestamp
LIMIT 14
$$
    LANGUAGE sql;

CREATE OR REPLACE FUNCTION get_14_newest_server_koths(game_mode_name TEXT, server_name TEXT)
    RETURNS TABLE
            (
                server_koths_id        INTEGER,
                start_timestamp        TIMESTAMPTZ,
                loot_factor            INTEGER,
                max_timer              INTEGER,
                is_movement_restricted BOOLEAN,
                capping_user_uuid      UUID,
                end_timestamp          TIMESTAMPTZ,
                capping_party_uuid     UUID,
                cap_message            TEXT,
                world                  TEXT,
                x                      INTEGER,
                y                      INTEGER,
                z                      INTEGER,
                game_mode_name         TEXT,
                server_name            TEXT,
                arena_name             TEXT,
                creator                TEXT
            )
AS
$$
SELECT server_koths_id,
       start_timestamp,
       loot_factor,
       max_timer,
       is_movement_restricted,
       CASE WHEN end_timestamp IS NOT NULL THEN capping_user_uuid END AS capping_user_uuid,
       end_timestamp,
       capping_party_uuid,
       cap_message,
       world,
       x,
       y,
       z,
       servers.game_mode_name,
       servers.name                                                   AS server_name,
       arena_data.name                                                AS arena_name,
       creator
FROM koths
         JOIN server_koths ON server_koths_id = server_koths.id
         JOIN servers ON servers.id = server_koths.server_id
         JOIN arena_data ON arena_data.id = server_koths.arena_id
WHERE servers.game_mode_name = get_14_newest_server_koths.game_mode_name
  AND servers.name = get_14_newest_server_koths.server_name
  AND end_timestamp IS NULL
ORDER BY end_timestamp
LIMIT 14
$$
    LANGUAGE sql;

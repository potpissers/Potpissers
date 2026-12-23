CREATE OR REPLACE FUNCTION get_nullable_game_mode_name_current_server_id(game_mode_name TEXT)
    RETURNS INTEGER
AS
$$
SELECT id
FROM servers
         JOIN server_data ON servers.id = server_data.server_id
WHERE servers.game_mode_name = get_nullable_game_mode_name_current_server_id.game_mode_name
  AND NOT is_initially_whitelisted
ORDER BY timestamp DESC
LIMIT 1
$$
    LANGUAGE sql;

CREATE OR REPLACE FUNCTION get_14_newest_network_messages()
    RETURNS SETOF web_chat_history
AS
$$
SELECT *
FROM web_chat_history
ORDER BY timestamp DESC
LIMIT 14
$$
    LANGUAGE sql;

CREATE OR REPLACE FUNCTION get_14_newest_server_messages(game_mode_name TEXT, server_name TEXT)
    RETURNS SETOF web_chat_history
AS
$$
SELECT *
FROM web_chat_history
WHERE web_chat_history.game_mode_name = get_14_newest_server_messages.game_mode_name
  AND web_chat_history.server_name = get_14_newest_server_messages.server_name
ORDER BY timestamp DESC
LIMIT 14
$$
    LANGUAGE sql;

CREATE OR REPLACE PROCEDURE handle_insert_web_chat_history(user_uuid UUID, message TEXT, game_mode_name TEXT, server_name TEXT)
AS
$$
WITH cte AS (INSERT INTO web_chat_history (user_uuid, message, game_mode_name, server_name)
    VALUES (handle_insert_web_chat_history.user_uuid, handle_insert_web_chat_history.message,
            handle_insert_web_chat_history.game_mode_name, handle_insert_web_chat_history.server_name) RETURNING *)
SELECT pg_notify('chat', (SELECT json_build_object('uuid', cte.user_uuid, 'message', cte.message, 'game_mode_name',
                                                   cte.game_mode_name, 'server_name',
                                                   cte.server_name)::TEXT
                          FROM cte))
$$
    LANGUAGE sql;

CREATE OR REPLACE FUNCTION get_online_players()
    RETURNS TABLE
            (
                user_uuid      UUID,
                user_name      TEXT,
                game_mode_name TEXT,
                server_name    TEXT,
                faction_uuid   UUID,
                network_join   TIMESTAMPTZ,
                server_join    TIMESTAMPTZ
            )
AS
$$
SELECT user_uuid, user_name, game_mode_name, server_name, faction_uuid, network_join, server_join
FROM online_players
$$
    LANGUAGE sql;

CREATE OR REPLACE PROCEDURE handle_upsert_online_player(user_uuid UUID, user_name TEXT, game_mode_name TEXT,
                                                        server_name TEXT,
                                                        faction_uuid UUID)
AS
$$
WITH cte AS (INSERT
         INTO online_players (user_uuid, user_name, game_mode_name, server_name, faction_uuid)
             VALUES (handle_upsert_online_player.user_uuid, handle_upsert_online_player.user_name,
                     handle_upsert_online_player.game_mode_name, handle_upsert_online_player.server_name,
                     handle_upsert_online_player.faction_uuid)
             ON CONFLICT (user_uuid) DO UPDATE SET user_name = EXCLUDED.user_name,
                 game_mode_name = EXCLUDED.game_mode_name,
                 faction_uuid = EXCLUDED.faction_uuid,
                 server_join = NOW() RETURNING *)
SELECT pg_notify('online', (SELECT json_build_object('uuid', cte.user_uuid,
                                                     'name', cte.user_name, 'game_mode_name',
                                                     cte.game_mode_name,
                                                     'active_faction',
                                                     cte.faction_uuid,
                                                     'network_join',
                                                     cte.network_join,
                                                     'server_join',
                                                     cte.server_join)::TEXT
                            FROM cte))
$$
    LANGUAGE sql;

CREATE OR REPLACE PROCEDURE handle_delete_online_player(user_uuid UUID)
AS
$$
WITH cte AS (DELETE
    FROM online_players
        WHERE online_players.user_uuid = handle_delete_online_player.user_uuid
        RETURNING *)
SELECT pg_notify('offline', (SELECT json_build_object('uuid', cte.user_uuid, 'name',
                                                      user_name, 'game_mode_name',
                                                      game_mode_name,
                                                      'active_faction', faction_uuid,
                                                      'network_join', network_join, 'server_join',
                                                      server_join)::TEXT
                             FROM cte))
$$
    LANGUAGE sql;

CREATE OR REPLACE FUNCTION upsert_server_return_data(game_mode_name TEXT, server_name TEXT)
    RETURNS TABLE
            (
                server_id                         INTEGER,
                is_initially_whitelisted          BOOLEAN,
                attack_speed_id                   INTEGER,
                death_ban_minutes                 INTEGER,
                is_ip_deathban_else_full          BOOLEAN,
                world_border_radius               INTEGER,
                default_kit_name                  TEXT,
                default_koth_loot_factor          INTEGER,
                sharpness_limit                   INTEGER,
                power_limit                       INTEGER,
                protection_limit                  INTEGER,
                bard_regen_level                  INTEGER,
                bard_strength_level               INTEGER,
                is_weakness_enabled               BOOLEAN,
                is_bard_passive_debuffing_enabled BOOLEAN,
                dtr_freeze_timer                  INTEGER,
                dtr_max                           REAL,
                dtr_max_time                      INTEGER,
                dtr_off_peak_freeze_time          INTEGER,
                dtr_peak_freeze_time              INTEGER,
                off_peak_lives_needed_as_cents    INTEGER,

                attack_speed_name                 TEXT
            )
AS
$$
WITH cte AS (
    INSERT INTO servers (game_mode_name, name)
        VALUES (upsert_server_return_data.game_mode_name, server_name)
        ON CONFLICT (game_mode_name, name) DO UPDATE SET name = EXCLUDED.name
        RETURNING id)
INSERT
INTO server_data (server_id)
VALUES ((SELECT id FROM cte))
ON CONFLICT (server_id) DO UPDATE SET server_id = EXCLUDED.server_id
RETURNING *,
        (SELECT name FROM attack_speeds WHERE id = attack_speed_id) AS attack_speed_name;
$$ LANGUAGE sql;

CREATE OR REPLACE PROCEDURE update_server_default_loot_factor(loot_factor INTEGER, server_id INTEGER)
AS
$$
UPDATE server_data
SET default_koth_loot_factor = loot_factor
WHERE server_id = update_server_default_loot_factor.server_id;
$$ LANGUAGE sql;

CREATE OR REPLACE PROCEDURE update_server_death_ban_minutes(death_ban_minutes INTEGER, server_id INTEGER)
AS
$$
UPDATE server_data
SET death_ban_minutes = update_server_death_ban_minutes.death_ban_minutes
WHERE server_id = update_server_death_ban_minutes.server_id;
$$ LANGUAGE sql;

CREATE OR REPLACE PROCEDURE update_server_attack_speed(attack_speed_name TEXT, server_id INTEGER)
AS
$$
UPDATE server_data
SET attack_speed_id = (SELECT id FROM attack_speeds WHERE name = attack_speed_name)
WHERE server_id = update_server_attack_speed.server_id
$$ LANGUAGE sql;

CREATE OR REPLACE PROCEDURE update_server_sharpness_limit(sharpness_limit INTEGER, server_id INTEGER)
AS
$$
UPDATE server_data
SET sharpness_limit = update_server_sharpness_limit.sharpness_limit
WHERE server_id = update_server_sharpness_limit.server_id
$$ LANGUAGE sql;

CREATE OR REPLACE PROCEDURE update_server_protection_limit(protection_limit INTEGER, server_id INTEGER)
AS
$$
UPDATE server_data
SET protection_limit = update_server_protection_limit.protection_limit
WHERE server_id = update_server_protection_limit.server_id
$$ LANGUAGE sql;

CREATE OR REPLACE PROCEDURE update_server_power_limit(power_limit INTEGER, server_id INTEGER)
AS
$$
UPDATE server_data
SET power_limit = update_server_power_limit.power_limit
WHERE server_id = update_server_power_limit.server_id
$$ LANGUAGE sql;

CREATE OR REPLACE PROCEDURE update_server_regen_limit(regen_limit INTEGER, server_id INTEGER)
AS
$$
UPDATE server_data
SET bard_regen_level = update_server_regen_limit.regen_limit
WHERE server_id = update_server_regen_limit.server_id
$$ LANGUAGE sql;

CREATE OR REPLACE PROCEDURE update_server_strength_limit(strength_limit INTEGER, server_id INTEGER)
AS
$$
UPDATE server_data
SET bard_strength_level = update_server_strength_limit.strength_limit
WHERE server_id = update_server_strength_limit.server_id
$$ LANGUAGE sql;

CREATE OR REPLACE PROCEDURE update_server_world_border_radius(world_border_radius INTEGER, server_id INTEGER)
AS
$$
UPDATE server_data
SET world_border_radius = update_server_world_border_radius.world_border_radius
WHERE server_data.server_id = update_server_world_border_radius.server_id
$$ LANGUAGE sql;

CREATE OR REPLACE FUNCTION get_server_is_initially_whitelisted(server_id INTEGER)
    RETURNS BOOLEAN
AS
$$
SELECT is_initially_whitelisted
FROM server_data
WHERE server_data.server_id = get_server_is_initially_whitelisted.server_id
$$ LANGUAGE sql;

CREATE OR REPLACE FUNCTION get_server_max_dtr(server_id INTEGER)
    RETURNS REAL
AS
$$
SELECT dtr_max
FROM server_data
WHERE server_data.server_id = get_server_max_dtr.server_id
$$ LANGUAGE sql;

CREATE OR REPLACE FUNCTION get_server_datas()
    RETURNS TABLE
            (
                death_ban_minutes                 INTEGER,
                world_border_radius               INTEGER,
                default_koth_loot_factor          INTEGER,
                sharpness_limit                   INTEGER,
                power_limit                       INTEGER,
                protection_limit                  INTEGER,
                bard_regen_level                  INTEGER,
                bard_strength_level               INTEGER,
                is_weakness_enabled               BOOLEAN,
                is_bard_passive_debuffing_enabled BOOLEAN,
                dtr_freeze_timer                  INTEGER,
                dtr_max                           REAL,
                off_peak_lives_needed REAL,
                "timestamp"                       TIMESTAMPTZ,
                server_name                       TEXT,
                game_mode_name                    TEXT,
                attack_speed_name                 TEXT,
                is_initially_whitelisted          BOOLEAN
            )
AS
$$
SELECT death_ban_minutes,
       world_border_radius,
       default_koth_loot_factor,
       sharpness_limit,
       power_limit,
       protection_limit,
       bard_regen_level,
       bard_strength_level,
       is_weakness_enabled,
       is_bard_passive_debuffing_enabled,
       dtr_freeze_timer,
       dtr_max,
       off_peak_lives_needed_as_cents::REAL / 100,
       timestamp,
       servers.name,
       game_mode_name,
       attack_speeds.name,
       server_data.is_initially_whitelisted
FROM server_data
         JOIN servers ON id = server_id
         JOIN attack_speeds ON attack_speed_id = attack_speeds.id
$$
    LANGUAGE sql;

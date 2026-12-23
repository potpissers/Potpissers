CREATE OR REPLACE FUNCTION insert_user_fight_return_id(user_uuid UUID, server_id INTEGER)
    RETURNS INTEGER AS
$$
WITH cte AS (
    INSERT INTO fights (fight_uuid, server_id)
        VALUES (insert_user_fight_return_id.user_uuid, insert_user_fight_return_id.server_id)
        ON CONFLICT (fight_uuid, server_id)
            DO UPDATE SET fight_uuid = EXCLUDED.fight_uuid
        RETURNING id)
INSERT
INTO user_fights (user_uuid, fight_id)
VALUES (insert_user_fight_return_id.user_uuid, (SELECT id FROM cte))
RETURNING id
$$ LANGUAGE sql;

CREATE OR REPLACE FUNCTION get_12_latest_network_deaths()
    RETURNS TABLE
            (
                game_mode_name          TEXT,
                name                    TEXT,
                victim_user_fight_id    INTEGER,
                "timestamp"             TIMESTAMPTZ,
                victim_uuid             UUID,
                bukkit_victim_inventory BYTEA,
                death_world             TEXT,
                death_x                 INTEGER,
                death_y                 INTEGER,
                death_z                 INTEGER,
                death_message           TEXT,
                killer_uuid             UUID,
                bukkit_kill_weapon      BYTEA,
                bukkit_killer_inventory BYTEA
            )
AS
$$
SELECT servers.game_mode_name,
       name,
       victim_user_fight_id,
       user_deaths.timestamp,
       victim_uuid,
       bukkit_victim_inventory,
       death_world,
       death_x,
       death_y,
       death_z,
       death_message,
       killer_uuid,
       bukkit_kill_weapon,
       bukkit_killer_inventory
FROM user_deaths
         JOIN servers ON user_deaths.server_id = servers.id
ORDER BY timestamp DESC
LIMIT 12
$$
    LANGUAGE sql;

CREATE OR REPLACE FUNCTION get_12_latest_server_deaths(game_mode_name TEXT, server_name TEXT)
    RETURNS TABLE
            (
                game_mode_name          TEXT,
                name                    TEXT,
                victim_user_fight_id    INTEGER,
                "timestamp"             TIMESTAMPTZ,
                victim_uuid             UUID,
                bukkit_victim_inventory BYTEA,
                death_world             TEXT,
                death_x                 INTEGER,
                death_y                 INTEGER,
                death_z                 INTEGER,
                death_message           TEXT,
                killer_uuid             UUID,
                bukkit_kill_weapon      BYTEA,
                bukkit_killer_inventory BYTEA
            )
AS
$$
SELECT servers.game_mode_name,
       name,
       victim_user_fight_id,
       user_deaths.timestamp,
       victim_uuid,
       bukkit_victim_inventory,
       death_world,
       death_x,
       death_y,
       death_z,
       death_message,
       killer_uuid,
       bukkit_kill_weapon,
       bukkit_killer_inventory
FROM user_deaths
         JOIN servers ON user_deaths.server_id = servers.id
WHERE servers.game_mode_name = get_12_latest_server_deaths.game_mode_name
  AND name = server_name
ORDER BY timestamp DESC
LIMIT 12
$$
    LANGUAGE sql;

CREATE OR REPLACE FUNCTION insert_user_death_return_id(
    server_id INTEGER,
    victim_user_fight_id INTEGER,
    victim_uuid UUID,
    bukkit_victim_inventory BYTEA,
    death_world TEXT,
    death_x INTEGER,
    death_y INTEGER,
    death_z INTEGER,
    death_message TEXT,
    killer_uuid UUID,
    bukkit_kill_weapon BYTEA,
    bukkit_killer_inventory BYTEA
)
    RETURNS INTEGER AS
$$
DECLARE
    death_id INTEGER;
BEGIN
    INSERT INTO user_deaths (server_id, victim_user_fight_id, victim_uuid,
                             bukkit_victim_inventory,
                             death_world, death_x, death_y, death_z, death_message,
                             killer_uuid, bukkit_kill_weapon,
                             bukkit_killer_inventory)
    VALUES (insert_user_death_return_id.server_id, insert_user_death_return_id.victim_user_fight_id,
            insert_user_death_return_id.victim_uuid, insert_user_death_return_id.bukkit_victim_inventory,
            insert_user_death_return_id.death_world, insert_user_death_return_id.death_x,
            insert_user_death_return_id.death_y, insert_user_death_return_id.death_z,
            insert_user_death_return_id.death_message, insert_user_death_return_id.killer_uuid,
            insert_user_death_return_id.bukkit_kill_weapon, insert_user_death_return_id.bukkit_killer_inventory)
    RETURNING id INTO death_id;
PERFORM pg_notify('deaths',
                 (SELECT json_build_object('game_mode_name', (SELECT game_mode_name FROM servers WHERE id = server_id),
                                           'server_name',
                                           (SELECT name FROM servers WHERE id = server_id), 'victim_user_fight_id',
                                           insert_user_death_return_id.victim_user_fight_id, 'timestamp', null,
                                           'victim_uuid', insert_user_death_return_id.victim_uuid, 'death_world_name',
                                           insert_user_death_return_id.death_world, 'death_x',
                                           insert_user_death_return_id.death_x,
                                           'death_y', insert_user_death_return_id.death_y, 'death_z',
                                           insert_user_death_return_id.death_z, 'death_message',
                                           insert_user_death_return_id.death_message, 'killer_uuid',
                                           insert_user_death_return_id.killer_uuid)::TEXT));
    RETURN death_id;
END
$$ LANGUAGE plpgsql; -- TODO this piece of fucking shit pg_notify function will literally just not work if i use it in a cte

CREATE OR REPLACE FUNCTION get_user_kill_streak(user_uuid UUID, server_id INTEGER)
    RETURNS INTEGER AS
$$
WITH latest_death
         AS (SELECT COALESCE(MAX(timestamp), '-infinity'::timestamptz) AS timestamp
             FROM user_deaths
             WHERE user_deaths.victim_uuid = get_user_kill_streak.user_uuid
               AND user_deaths.server_id = get_user_kill_streak.server_id)
SELECT COUNT(*) AS kill_streak
FROM user_deaths
WHERE user_deaths.killer_uuid = get_user_kill_streak.user_uuid
  AND user_deaths.server_id = get_user_kill_streak.server_id
  AND timestamp > (SELECT timestamp FROM latest_death)
$$ LANGUAGE sql;

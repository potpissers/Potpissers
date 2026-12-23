-- Made-up sample data for local setups. It is never applied to production.
-- Every player, faction and number here is invented.

INSERT INTO servers (game_mode_name, name)
VALUES ('hub', ''), ('cubecore', ''), ('kollusion', ''), ('hcf', ''), ('mz', '');

-- Open (not whitelisted), so the website picks the HCF server up as the current one.
INSERT INTO server_data (server_id, is_initially_whitelisted)
SELECT id, FALSE FROM servers;

CREATE TEMPORARY TABLE sample_players AS
SELECT n, ('00000000-0000-4000-8000-' || lpad(n::TEXT, 12, '0'))::UUID AS uuid
FROM generate_series(1, 8) n;

INSERT INTO user_referrals (user_uuid, "timestamp")
SELECT uuid, NOW() - n * INTERVAL '1 day' FROM sample_players;

INSERT INTO user_data (user_uuid)
SELECT uuid FROM sample_players;

INSERT INTO factions (party_uuid, name, server_id)
SELECT f.party, f.name, s.id
FROM servers s,
     (VALUES ('00000000-0000-4000-9000-000000000001'::UUID, 'SampleRed'),
             ('00000000-0000-4000-9000-000000000002'::UUID, 'SampleBlue')) f (party, name)
WHERE s.game_mode_name = 'hcf';

INSERT INTO faction_data (faction_id, current_minimum_dtr, balance)
SELECT id, 3.5, 1000 * id FROM factions;

-- Rank 3 is leader, 0 is member.
INSERT INTO current_factions_members (user_uuid, faction_id, rank_id)
SELECT p.uuid, f.id, CASE WHEN p.n <= 2 THEN 3 ELSE 0 END
FROM sample_players p
         JOIN factions f ON f.name = CASE WHEN p.n % 2 = 1 THEN 'SampleRed' ELSE 'SampleBlue' END;

INSERT INTO playtimes (user_uuid, server_id, minutes_played)
SELECT p.uuid, s.id, p.n * 37 FROM sample_players p, servers s;

INSERT INTO user_diamond_ores_mined (user_uuid, server_id, amount)
SELECT p.uuid, s.id, p.n * 12 FROM sample_players p, servers s WHERE s.game_mode_name = 'hcf';

INSERT INTO user_deaths (server_id, "timestamp", victim_uuid, bukkit_victim_inventory, death_world, death_x, death_y,
                         death_z, death_message, killer_uuid)
SELECT s.id, NOW() - p.n * INTERVAL '1 hour', p.uuid, '\x', 'world', p.n * 10, 64, p.n * -10,
       'SamplePlayer' || p.n || ' was slain by a sample', killer.uuid
FROM sample_players p
         JOIN sample_players killer ON killer.n = p.n % 8 + 1
         JOIN servers s ON s.game_mode_name = 'hcf'
WHERE p.n <= 5;

INSERT INTO web_chat_history (user_uuid, message, game_mode_name, server_name, "timestamp")
SELECT uuid, 'sample chat message ' || n, 'hcf', '', NOW() - n * INTERVAL '1 minute'
FROM sample_players
WHERE n <= 3;

DROP TABLE sample_players;

-- Every SQL call the website makes, apart from LISTEN. After changing this file, run generate-sql.sh.
--
-- List the columns: sqlc can not expand * for a function that returns a table. It also can not tell which of a
-- function's columns can be null, so all are generated as pointers and the Go code unwraps the required ones.

-- name: GetNetworkDeaths :many
SELECT game_mode_name, name, victim_user_fight_id, "timestamp", victim_uuid, death_world, death_x, death_y, death_z, death_message, killer_uuid
FROM get_12_latest_network_deaths();

-- name: GetServerDeaths :many
SELECT game_mode_name, name, victim_user_fight_id, "timestamp", victim_uuid, death_world, death_x, death_y, death_z, death_message, killer_uuid
FROM get_12_latest_server_deaths($1, $2);

-- name: GetNetworkSupplyDrops :many
SELECT id, server_name, game_mode_name, start_timestamp, nullable_server_koth_id, is_koth_movement_restricted, world_name, x, y, z,
       radius, chest_open_timestamp, loot_factor, restock_timer, restock_amount, end_timestamp, win_message
FROM get_14_newest_network_supply_drops();

-- name: GetServerSupplyDrops :many
SELECT id, server_name, game_mode_name, start_timestamp, nullable_server_koth_id, is_koth_movement_restricted, world_name, x, y, z,
       radius, chest_open_timestamp, loot_factor, restock_timer, restock_amount, end_timestamp, win_message
FROM get_14_newest_network_supply_drops($1, $2);

-- name: GetNetworkMessages :many
SELECT user_uuid, message, game_mode_name, server_name, "timestamp"
FROM get_14_newest_network_messages();

-- name: GetServerMessages :many
SELECT user_uuid, message, game_mode_name, server_name, "timestamp"
FROM get_14_newest_server_messages($1, $2);

-- name: GetNetworkKoths :many
-- The function returns world and cap_message in each other's columns (see KNOWN_BUGS.md), so they are swapped back.
SELECT server_koths_id, start_timestamp, loot_factor, max_timer, is_movement_restricted, capping_user_uuid, end_timestamp,
       capping_party_uuid, world AS cap_message, cap_message AS world, x, y, z, game_mode_name, server_name, arena_name, creator
FROM get_14_newest_network_koths();

-- name: GetServerKoths :many
SELECT server_koths_id, start_timestamp, loot_factor, max_timer, is_movement_restricted, capping_user_uuid, end_timestamp,
       capping_party_uuid, cap_message, world, x, y, z, game_mode_name, server_name, arena_name, creator
FROM get_14_newest_server_koths($1, $2);

-- name: GetLineItems :many
SELECT game_mode_name, line_item_name, value_in_cents, description, is_plural
FROM get_line_items();

-- name: GetNewestPlayers :many
SELECT user_uuid, referrer, "timestamp", row_number
FROM get_10_newest_players();

-- name: GetOnlinePlayers :many
SELECT user_uuid, user_name, game_mode_name, server_name, faction_uuid, network_join, server_join
FROM get_online_players();

-- name: GetUnsuccessfulTransactions :many
SELECT order_id
FROM get_unsuccessful_transactions(sqlc.arg(order_ids)::text[]);

-- name: GetServerDatas :many
SELECT death_ban_minutes, world_border_radius, default_koth_loot_factor, sharpness_limit, power_limit, protection_limit,
       bard_regen_level, bard_strength_level, is_weakness_enabled, is_bard_passive_debuffing_enabled, dtr_freeze_timer, dtr_max,
       off_peak_lives_needed, "timestamp", server_name, game_mode_name, attack_speed_name, is_initially_whitelisted
FROM get_server_datas();

-- name: GetFactions :many
SELECT name, party_uuid, frozen_until, current_max_dtr, current_regen_adjusted_dtr
FROM get_7_factions($1, $2);

-- name: GetNewestBandits :many
SELECT user_uuid, death_id, death_timestamp, expiration_timestamp, bandit_message
FROM get_7_newest_bandits($1, $2);

-- name: GetTips :many
SELECT game_mode_name, tip_title, tip_message
FROM get_tips();

-- name: InsertSuccessfulTransaction :exec
CALL insert_successful_transaction($1, $2, $3, $4, $5, $6);

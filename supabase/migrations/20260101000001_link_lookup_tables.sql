-- The lookup tables used to be dropped and refilled on every load, so nothing could refer to them.
ALTER TABLE chat_ranks SET LOGGED;
ALTER TABLE line_items SET LOGGED;
ALTER TABLE attack_speeds SET LOGGED;
ALTER TABLE party_ranks SET LOGGED;
ALTER TABLE punishment_types SET LOGGED;
ALTER TABLE chat_types SET LOGGED;
ALTER TABLE server_tips SET LOGGED;

-- Functions look these rows up by name.
ALTER TABLE chat_ranks ADD UNIQUE (name);
ALTER TABLE line_items ADD UNIQUE (game_mode_name, line_item_name);
ALTER TABLE attack_speeds ADD UNIQUE (name);
ALTER TABLE party_ranks ADD UNIQUE (name);
ALTER TABLE punishment_types ADD UNIQUE (name);
ALTER TABLE chat_types ADD UNIQUE (name);

ALTER TABLE line_items ADD FOREIGN KEY (chat_rank_id) REFERENCES chat_ranks (id);
ALTER TABLE user_staff_ranks ADD FOREIGN KEY (chat_rank_id) REFERENCES chat_ranks (id);
ALTER TABLE successful_transactions ADD FOREIGN KEY (line_item_id) REFERENCES line_items (id);
ALTER TABLE server_data ADD FOREIGN KEY (attack_speed_id) REFERENCES attack_speeds (id);
ALTER TABLE player_attack_speeds ADD FOREIGN KEY (attack_speed_id) REFERENCES attack_speeds (id);
ALTER TABLE user_duels_data ADD FOREIGN KEY (attack_speed_id) REFERENCES attack_speeds (id);
ALTER TABLE party_invites ADD FOREIGN KEY (rank_id) REFERENCES party_ranks (id);
ALTER TABLE current_parties_members ADD FOREIGN KEY (rank_id) REFERENCES party_ranks (id);
ALTER TABLE current_factions_members ADD FOREIGN KEY (rank_id) REFERENCES party_ranks (id);
ALTER TABLE user_punishments ADD FOREIGN KEY (punishment_type_id) REFERENCES punishment_types (id);
ALTER TABLE user_data ADD FOREIGN KEY (chat_type_id) REFERENCES chat_types (id);

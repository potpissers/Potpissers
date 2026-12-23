package com.memeasaur.potpissersdefault.Util.Serialization.SQL.Sqlite;

public class Constants {
    public static final String RETURN_PLAYER_DATA_LOGGER_UPDATE = """
            SELECT pd.*, lu.health, lu.bukkit_location, lu.bukkit_inventory
            FROM users
                     JOIN player_data pd ON users.id = pd.user_id
                     JOIN logger_updates lu ON users.id = lu.user_id
            WHERE users.user_uuid = ?""";
    public static final String INSERT_LOGGER_UPDATE = """
            INSERT OR
            REPLACE INTO logger_updates (user_id, health, bukkit_location, bukkit_inventory)
            VALUES (?, ?, ?, ?)""";
    public static final String INSERT_NULL_LOGGER_UPDATE = """
            INSERT OR
            REPLACE INTO logger_updates (user_id, health, bukkit_location, bukkit_inventory)
            VALUES (?, NULL, NULL, NULL)""";
    public static final String RETURN_STASHED_STATE = """
            SELECT health, bukkit_location, bukkit_inventory
            FROM stashed_states
            WHERE user_id = ?""";
    public static final String UPSERT_STASHED_STATE = """
            INSERT OR
            REPLACE INTO stashed_states (user_id, health, bukkit_location, bukkit_inventory)
            VALUES (?, ?, ?, ?)""";
    public static final String INSERT_USER_UUID_RETURN_ID = """
            INSERT OR
            REPLACE INTO users (user_uuid)
            VALUES (?)
            RETURNING id""";
    public static final String INSERT_PLAYER_DATA = """
            INSERT OR
            REPLACE INTO player_data (user_id)
            VALUES (?)""";
    public static final String UPDATE_LOGGER_UPDATE_NULL = """
            UPDATE logger_updates
            SET health          = NULL,
                bukkit_location = NULL
            WHERE user_id = ?""";
    public static final String UPDATE_LOGGER_UPDATE_NULL_INVENTORY = """
            UPDATE logger_updates
            SET bukkit_inventory = NULL
            WHERE user_id = ?""";
    // Cubecore start
    public static final String RETURN_CURRENT_BALANCE = """
            SELECT current_balance
            FROM player_data
            WHERE user_id = ?""";
    public static final String UPDATE_SUBTRACT_CURRENT_BALANCE_RETURNING_OPTIONAL_NEW_BALANCE = """
            UPDATE player_data
            SET current_balance = current_balance - ?
            WHERE user_id = ?
              AND current_balance >= ?
            RETURNING current_balance""";
    public static final String UPDATE_ADD_CURRENT_BALANCE_RETURNING_NEW_BALANCE = """
            UPDATE player_data
            SET current_balance = current_balance + ?
            WHERE user_id = ?
            RETURNING current_balance""";
    public static final String UPDATE_SET_CURRENT_BALANCE_RETURNING_NEW_BALANCE = """
            UPDATE player_data
            SET current_balance = ?
            WHERE user_id = (SELECT id FROM users WHERE user_uuid = ?)
            RETURNING current_balance""";
    // Cubecore end
}

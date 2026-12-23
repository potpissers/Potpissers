package com.memeasaur.potpissersdefault.world;

import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.bukkit.entity.Zombie;
import org.bukkit.inventory.ItemStack;
import com.memeasaur.potpissersdefault.Classes.LocationCoordinate;
import java.sql.*;
import java.util.*;
import static com.memeasaur.potpissersdefault.PotpissersDefault.*;
import static com.memeasaur.potpissersdefault.server.ServerState.POSTGRES_POOL;
import static com.memeasaur.potpissersdefault.server.ServerState.MODE_JOIN_MESSAGES;



// State only kollusion and minez have. PotpissersDefault has what every mode shares.
public class KollusionState {
    public static final List<Component> KOLLUSION_JOIN_MESSAGES = MODE_JOIN_MESSAGES.getOrDefault("kollusion", List.of());

    public static HashMap<UUID, ItemStack[]> playerZombiesMap = new HashMap<>();

    public static Player grenadeExplosion = null; // single-threading
    public static HashMap<LocationCoordinate, Zombie> naturallySpawnedGiants = new HashMap<>();
    public static HashSet<Player> giantStomp = null;

    public static final Integer MINEZ_SERVER_ID;
    static { // TODO -> method-ize this
        try (Connection connection = POSTGRES_POOL.getConnection(); PreparedStatement preparedStatement = connection.prepareStatement("SELECT * FROM upsert_server_return_data(?, ?)")) {
            preparedStatement.setString(1, "mz");
            preparedStatement.setString(2, "");
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                resultSet.next();
                MINEZ_SERVER_ID = resultSet.getInt("server_id");
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}

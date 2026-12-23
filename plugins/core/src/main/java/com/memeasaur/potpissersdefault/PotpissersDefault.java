package com.memeasaur.potpissersdefault;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Server;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.Location;
import org.bukkit.entity.*;
import org.bukkit.inventory.BlockInventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.plugin.messaging.Messenger;
import org.bukkit.scheduler.BukkitScheduler;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.*;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.List;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Methods.Component.getFocusComponent;
import static com.memeasaur.potpissersdefault.Util.Serialization.IO.Methods.*;
import static com.memeasaur.potpissersdefault.Util.Serialization.IO.Constants.*;
import static com.memeasaur.potpissersdefault.Util.Serialization.SQL.Methods.*;
import com.memeasaur.potpissersdefault.hooks.ModeHooks;
import com.memeasaur.potpissersdefault.Util.LootChest.Methods;
import static com.memeasaur.potpissersdefault.server.ServerState.GAMEMODE_NAME;
import static com.memeasaur.potpissersdefault.server.ServerState.GAMEMODE_NAME_SUFFIX;
import static com.memeasaur.potpissersdefault.server.ServerState.plugin;
import static com.memeasaur.potpissersdefault.server.ServerState.config;
import static com.memeasaur.potpissersdefault.server.ServerState.SQLITE_POOL;
import static com.memeasaur.potpissersdefault.server.ServerState.POSTGRES_POOL;
import static com.memeasaur.potpissersdefault.server.ServerState.MODE_JOIN_MESSAGES;
import static com.memeasaur.potpissersdefault.server.ServerState.POTPISSERS_JOIN_MESSAGES;
import static com.memeasaur.potpissersdefault.server.ServerState.POSTGRESQL_SERVER_ID;
import static com.memeasaur.potpissersdefault.server.ServerState.worldBorderRadius;
import static com.memeasaur.potpissersdefault.server.ServerState.defaultKitName;
import static com.memeasaur.potpissersdefault.server.ServerState.defaultAttackSpeedName;
import static com.memeasaur.potpissersdefault.server.ServerState.sharpnessLimit;
import static com.memeasaur.potpissersdefault.server.ServerState.powerLimit;
import static com.memeasaur.potpissersdefault.server.ServerState.protectionLimit;
import static com.memeasaur.potpissersdefault.server.ServerState.blockingTasks;
import static com.memeasaur.potpissersdefault.world.WorldState.claims;
import static com.memeasaur.potpissersdefault.world.WorldState.claimsBlocks;
import static com.memeasaur.potpissersdefault.world.WorldState.arenaWarps;
import static com.memeasaur.potpissersdefault.world.WorldState.publicWarps;
import static com.memeasaur.potpissersdefault.world.WorldState.privateWarps;
import static com.memeasaur.potpissersdefault.world.WorldState.serverWarps;
import static com.memeasaur.potpissersdefault.world.WorldState.locationWarps;
import static com.memeasaur.potpissersdefault.world.WorldState.hubKit;



public final class PotpissersDefault extends JavaPlugin {



    static {
        HikariConfig sqliteConfig = new HikariConfig();
        sqliteConfig.setJdbcUrl("jdbc:sqlite:" + DATA_SQLITE);
        SQLITE_POOL = new HikariDataSource(sqliteConfig);
        try (Connection connection = SQLITE_POOL.getConnection(); Statement statement = connection.createStatement()) {
            for (String string : new String(Files.readAllBytes(Paths.get(System.getProperty("user.dir"), "semicolon-separated-sqlite.sql"))).split(";"))
                statement.execute(string);
        } catch (SQLException | IOException e) {
            handlePotpissersExceptions(null, e);
        }
    }
    private static Component getJoinMessageComponent(ResultSet resultSet, String endpoint) throws SQLException {
        Component bold = getFocusComponent(resultSet.getString("tip_title")).decorate(TextDecoration.BOLD).decorate(TextDecoration.UNDERLINED).clickEvent(ClickEvent.openUrl("potpissers.com/" + endpoint));
        Component rest = getFocusComponent(":").decoration(TextDecoration.BOLD, false).appendNewline().append(Component.text(resultSet.getString("tip_message")));
        return bold.append(rest);
    }
    static {
        try {
            Class.forName("org.postgresql.Driver"); // I'm not supposed to need this, but I do. probably because paper includes sqlite etc

            HikariConfig postgresConfig = new HikariConfig();
            // TODO -> this can't be good
            postgresConfig.setJdbcUrl(System.getenv("JAVA_POSTGRES_CONNECTION_STRING"));
            POSTGRES_POOL = new HikariDataSource(postgresConfig);

            try (Connection connection = POSTGRES_POOL.getConnection(); Statement statement = connection.createStatement()) {
                try (ResultSet resultSet = statement.executeQuery("SELECT * FROM get_tips()")) {
                    HashMap<String, List<Component>> joinMessages = new HashMap<>();
                    System.out.println(resultSet.getMetaData());
                    while (resultSet.next()) {
                        String tipModeName = resultSet.getString("game_mode_name");
                        String endpoint = "potpissers".equals(tipModeName) ? "" : ModeHooks.getModeTipEndpoint(tipModeName);
                        if (endpoint != null)
                            joinMessages.computeIfAbsent(tipModeName, k -> new ArrayList<>()).add(getJoinMessageComponent(resultSet, endpoint));
                    }
                    joinMessages.replaceAll((tipModeName, messages) -> List.copyOf(messages));
                    MODE_JOIN_MESSAGES = Map.copyOf(joinMessages);
                    POTPISSERS_JOIN_MESSAGES = MODE_JOIN_MESSAGES.getOrDefault("potpissers", List.of());
                }

                try (PreparedStatement preparedStatement = connection.prepareStatement("SELECT * FROM upsert_server_return_data(?, ?)")) {
                    preparedStatement.setString(1, GAMEMODE_NAME);
                    preparedStatement.setString(2, GAMEMODE_NAME_SUFFIX);
                    try (ResultSet resultSet = preparedStatement.executeQuery()) {
                        resultSet.next();
                        POSTGRESQL_SERVER_ID = resultSet.getInt("server_id");
                        worldBorderRadius = resultSet.getInt("world_border_radius");
                        defaultKitName = resultSet.getString("default_kit_name");
                        defaultAttackSpeedName = resultSet.getString("attack_speed_name");
                        sharpnessLimit = resultSet.getInt("sharpness_limit");
                        powerLimit = resultSet.getInt("power_limit");
                        protectionLimit = resultSet.getInt("protection_limit");
                        ModeHooks.handleModeServerData(resultSet);
                    }
                }

                catch (SQLException e) {
                    throw new RuntimeException(e);
                }
            }
        } catch (ClassNotFoundException | SQLException e) {
            handlePotpissersExceptions(null, e);
            throw new RuntimeException(e); // static initializer needs this even though above method does it (?)
        }
    }




    // Potion start
    // Potion end

    // Claims start






    // Claims end
    // LootChests start

    // LootChests end
    // Grapple start
    // Grapple end
    // FightTracker start
    // FightTracker end
    // SpawnCannon start
    // SpawnCannon end
    // Strength/weakness start
    // Strength/weakness end
    // Sharpness/mace/trident start
    // Sharpness/mace/trident end
    // Spawn kit start
    // Spawn kit end
    @Override
    public void onEnable() {
        // Default start
        Bukkit.setWhitelist(true);

        plugin = this;
        config = this.getConfig();

        // Default start
        CompletableFuture.allOf(new CompletableFuture[]{
                        ModeHooks.fetchModeStartupData(),
                        // Claims start
                        fetchBinaryFileObject(DATA_CLAIMS, ConcurrentHashMap.class)
                                .thenAccept(optionalClaims -> optionalClaims
                                .ifPresent(claims::putAll)),
                        fetchBinaryFileObject(DATA_CLAIMS_BLOCKS, HashMap.class) // TODO -> serialize this
                                .thenAccept(optionalClaims -> optionalClaims
                                .ifPresent(claimsBlocks::putAll)),
                        fetchBukkitBinaryFileObject(DATA_PUBLIC_WARPS, HashMap.class)
                                .thenAccept(optionalPublicWarps -> optionalPublicWarps
                                .ifPresent(publicWarps::putAll)),
                        fetchBukkitBinaryFileObject(DATA_PRIVATE_WARPS, HashMap.class)
                                .thenAccept(optionalPrivateWarps -> optionalPrivateWarps
                                .ifPresent(privateWarps::putAll)),
                        fetchBukkitBinaryFileObject(DATA_ARENAS, HashMap.class)
                                .thenAccept(optionalArenas -> optionalArenas.ifPresent(arenaWarps::putAll)),
                        // TODO re-add arenas serialization
                        // Claims end
                        // ServerWarping start
                        fetchBukkitBinaryFileObject(DATA_SERVER_WARPS, HashMap.class)
                                .thenAccept(optionalArenas -> optionalArenas.ifPresent(serverWarps::putAll)),
                        // ServerWarping end
                        // LocationWarping start
                        fetchBukkitBinaryFileObject(DATA_LOCATION_WARPS, HashMap.class)
                                .thenAccept(optionalArenas -> optionalArenas.ifPresent(locationWarps::putAll)),
                        // LocationWarping end
                        // LootChests start
                        fetchDictList(POSTGRES_POOL, "SELECT * FROM get_server_loot_chests(?)", new Object[]{POSTGRESQL_SERVER_ID})
                                .thenAccept(Methods::handleLootChestsDictList),
                        // LootChests end
                        // Spawn kit start
                        fetchBukkitBinaryFileObject(DATA_SPAWN_KIT, ItemStack[].class)
                                .thenAccept(optionalClaims -> optionalClaims
                                .ifPresent(kit -> hubKit = kit))
                        // Spawn kit end
                })
                .thenRun(() ->
                        fetchPgCallNonnullT("{? = call get_server_is_initially_whitelisted(?)}", Types.BOOLEAN, new Object[]{POSTGRESQL_SERVER_ID}, Boolean.class)
                                .thenAccept(isInitiallyWhitelisted -> {
                                    if (!isInitiallyWhitelisted)
                                        Bukkit.setWhitelist(false);
                                }));
        // Default end

        PotpissersStartup.start(this);
    }

    @Override
    public void onDisable() {
        ModeHooks.handleModeDisable();
        // Default start
        CompletableFuture.allOf(blockingTasks.toArray(new CompletableFuture[0]))
                .join();
        // Default end
    }
}

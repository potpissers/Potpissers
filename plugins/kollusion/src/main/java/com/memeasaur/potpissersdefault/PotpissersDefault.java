package com.memeasaur.potpissersdefault;

import com.memeasaur.potpissersdefault.Classes.LoggerData;
import com.memeasaur.potpissersdefault.Classes.LoggerUpdate;
import com.memeasaur.potpissersdefault.Classes.PlayerData;
import com.memeasaur.potpissersdefault.Classes.*;
import com.memeasaur.potpissersdefault.Commands.*;
import com.memeasaur.potpissersdefault.Listeners.*;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Server;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.Location;
import org.bukkit.*;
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

import static com.memeasaur.potpissersdefault.Util.Potpissers.Constants1.*;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Methods.Component.getFocusComponent;
import static com.memeasaur.potpissersdefault.Util.Serialization.IO.Methods.*;
import static com.memeasaur.potpissersdefault.Util.Serialization.IO.Constants.*;
import static com.memeasaur.potpissersdefault.Util.Serialization.SQL.Methods.*;
import static com.memeasaur.potpissersdefault.Util.Serialization.SQL.Postgres.Methods.*;

public final class PotpissersDefault extends JavaPlugin {
    public static final String GAMEMODE_NAME = "kollusion"; // Kollusion
    public static final String GAMEMODE_NAME_SUFFIX = "";
    public static final Server SERVER = Bukkit.getServer();
    public static final BukkitScheduler SCHEDULER = SERVER.getScheduler();
    public static final Messenger MESSENGER = SERVER.getMessenger();

    public static Plugin plugin;
    public static FileConfiguration config;

    public static boolean isExceptionShutdownable = true;

    public static final HikariDataSource SQLITE_POOL;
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
    public static final HikariDataSource POSTGRES_POOL;
    public static final List<Component> POTPISSERS_JOIN_MESSAGES;

    // Kollusion start
    public static final List<Component> KOLLUSION_JOIN_MESSAGES;
    // Kollusion end
    private static Component getJoinMessageComponent(ResultSet resultSet, String endpoint) throws SQLException {
        Component bold = getFocusComponent(resultSet.getString("tip_title")).decorate(TextDecoration.BOLD).decorate(TextDecoration.UNDERLINED).clickEvent(ClickEvent.openUrl("potpissers.com/" + endpoint));
        Component rest = getFocusComponent(":").decoration(TextDecoration.BOLD, false).appendNewline().append(Component.text(resultSet.getString("tip_message")));
        return bold.append(rest);
    }
    public static final int POSTGRESQL_SERVER_ID;
    public static Integer worldBorderRadius;
    public static String defaultKitName;
    public static String defaultAttackSpeedName;
    public static Integer sharpnessLimit;
    public static Integer powerLimit;
    public static Integer protectionLimit;
    static {
        try {
            Class.forName("org.postgresql.Driver"); // I'm not supposed to need this, but I do. probably because paper includes sqlite etc

            HikariConfig postgresConfig = new HikariConfig();
            // TODO -> this can't be good
            postgresConfig.setJdbcUrl(System.getenv("JAVA_POSTGRES_CONNECTION_STRING"));
            POSTGRES_POOL = new HikariDataSource(postgresConfig);

            try (Connection connection = POSTGRES_POOL.getConnection(); Statement statement = connection.createStatement()) {
                try (ResultSet resultSet = statement.executeQuery("SELECT * FROM get_tips()")) {
                    ArrayList<Component> potpissersJoinMessages = new ArrayList<>();

                    // Kollusion start
                    ArrayList<Component> kollusionJoinMessages = new ArrayList<>();
                    // Kollusion end
                    System.out.println(resultSet.getMetaData());
                    while (resultSet.next()) {
                        switch (resultSet.getString("game_mode_name")) {
                            case "potpissers" ->
                                    potpissersJoinMessages.add(getJoinMessageComponent(resultSet, ""));

                            // Kollusion start
                            case "kollusion" ->
                                    kollusionJoinMessages.add(getJoinMessageComponent(resultSet, "mz"));
                            // Kollusion end
                        }
                    }
                    POTPISSERS_JOIN_MESSAGES = List.copyOf(potpissersJoinMessages);

                    // Kollusion start
                    KOLLUSION_JOIN_MESSAGES = List.copyOf(kollusionJoinMessages);
                    // Kollusion end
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

    public static boolean isMobDamageImmunityToggled = false;

    public static final Set<CompletableFuture<?>> blockingTasks = Collections.newSetFromMap(new WeakHashMap<>());

    public static final WeakHashMap<Player, PlayerData> playerDataCache = new WeakHashMap<>();
    public static final WeakHashMap<Piglin, LoggerData> loggerDataCache = new WeakHashMap<>();
    public static final WeakHashMap<UUID, Piglin> playerLoggerCache = new WeakHashMap<>();
    public static final WeakHashMap<UUID, LoggerUpdate> loggerUpdateCache = new WeakHashMap<>();

    // Potion start
    public static final Set<ThrownPotion> headSplashPotions = Collections.newSetFromMap(new WeakHashMap<>());
    // Potion end
    public static final Set<Player> loggerUpdateDeadPlayers = Collections.newSetFromMap(new WeakHashMap<>());

    // Claims start

    public static final ConcurrentHashMap<ClaimCoordinate, Object> claims = new ConcurrentHashMap<>();
    public static CompletableFuture<Void> saveClaimsTask = CompletableFuture.completedFuture(null);
    public static CompletableFuture<Void> queueSaveClaimsTaskTask = CompletableFuture.completedFuture(null);

    public static final HashMap<String, CompletableFuture<Void>> serializationTasks = new HashMap<>(Map.ofEntries(
            Map.entry("arenas", CompletableFuture.completedFuture(null)),
            Map.entry("claimsBlocks", CompletableFuture.completedFuture(null)), // TODO impl
            Map.entry("publicWarps", CompletableFuture.completedFuture(null)),
            Map.entry("privateWarps", CompletableFuture.completedFuture(null)),
            Map.entry("locationWarps", CompletableFuture.completedFuture(null)),
            Map.entry("serverWarps", CompletableFuture.completedFuture(null))
    ));

    public static final HashMap<LocationCoordinate, int[]> claimsBlocks = new HashMap<>(); // TODO: serialize this so restarts doing cause damage
    public static final HashMap<String, ArrayList<Location>> arenaWarps = new HashMap<>();
    public static final HashMap<String, Location> publicWarps = new HashMap<>();
    public static final HashMap<String, Location> privateWarps = new HashMap<>();

    public static List<String> immutableDefaultKitNamesCache;
    public static List<String> consumableKitNamesCache;
    public static List<String> arenaNamesCache;

    public static final LinkedHashMap<PlayerData, DuelOptions> playerDuelQueue = new LinkedHashMap<>(); // auto-remove when logout TODO
    public static final LinkedHashMap<AbstractPartyData, DuelOptions> partyDuelQueue = new LinkedHashMap<>();
    public static final WeakHashMap<Entity, DuelTracker> duelEntities = new WeakHashMap<>(); // TODO -> make serialize these and remove them onenable, especially duelitems
    public static final WeakHashMap<ItemStack, DuelTracker> duelDeathItemStacks = new WeakHashMap<>();

    public static final HashMap<LocationCoordinate, String> serverWarps = new HashMap<>();
    public static final HashMap<LocationCoordinate, Location> locationWarps = new HashMap<>();
    // Claims end
    // LootChests start
    public static final HashMap<LocationCoordinate, LootChestData> lootChestsCache = new HashMap<>();
    public static final Set<Entity> lootChestItems = Collections.newSetFromMap(new WeakHashMap<>());
    public static final Set<BlockInventoryHolder> openedLootChests = Collections.newSetFromMap(new WeakHashMap<>());

    public static final Set<CompletableFuture<Void>> currentSupplyDropChestQueries = Collections.newSetFromMap(new WeakHashMap<>()); // TODO -> this doesn't differ between different supply drops, which is fine for now
    // LootChests end
    // Grapple start
    public static final Set<FishHook> grappleHooks = Collections.newSetFromMap(new WeakHashMap<>());
    // Grapple end
    // FightTracker start
    public static final Set<ItemStack> fightTrackerItemStacks = Collections.newSetFromMap(new WeakHashMap<>());
    // FightTracker end
    // SpawnCannon start
    public static final HashMap<UUID, ItemStack> spawnCannonChestplates = new HashMap<>(); // TODO same as claimsBlockMap
    // SpawnCannon end
    // Strength/weakness start
    public static final boolean IS_REVERTED_STRENGTH = false;
    // Strength/weakness end
    // Sharpness/mace/trident start
    public static final boolean IS_NETHERITE_SWORD_NERFED = false;
    // Sharpness/mace/trident end
    // Spawn kit start
    public static ItemStack[] hubKit;
    public static final boolean IS_JOIN_SPAWN_TELEPORT = false; // Kollusion
    // Spawn kit end
    public static final boolean IS_KIT_SERVER = true;

    // Kollusion start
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
    // Kollusion end
    @Override
    public void onEnable() {
        // Default start
        Bukkit.setWhitelist(true);

        plugin = this;
        config = this.getConfig();

        // Default start
        CompletableFuture.allOf(new CompletableFuture[]{

                        // Kollusion start
                        fetchDictList(POSTGRES_POOL, "SELECT * FROM get_server_loot_chests(?)", new Object[]{MINEZ_SERVER_ID})
                                .thenAccept(PotpissersStartup::handleLootChestsDictList),
                        // Kollusion end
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
                                .thenAccept(PotpissersStartup::handleLootChestsDictList),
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

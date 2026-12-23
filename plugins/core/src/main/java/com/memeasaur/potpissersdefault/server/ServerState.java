package com.memeasaur.potpissersdefault.server;

import com.zaxxer.hikari.HikariDataSource;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Server;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.*;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.messaging.Messenger;
import org.bukkit.scheduler.BukkitScheduler;
import java.sql.*;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.List;
import java.util.WeakHashMap;
import com.memeasaur.potpissersdefault.mode.ModeConstants;
import com.memeasaur.potpissersdefault.mode.ModeInfo;
import static com.memeasaur.potpissersdefault.PotpissersDefault.*;


// Server-wide handles, settings and database pools. PotpissersDefault assigns the ones without a value here.
public class ServerState {
    public static final String GAMEMODE_NAME = ModeInfo.GAMEMODE_NAME;
    public static final String GAMEMODE_NAME_SUFFIX = "";
    public static final Server SERVER = Bukkit.getServer();
    public static final BukkitScheduler SCHEDULER = SERVER.getScheduler();
    public static final Messenger MESSENGER = SERVER.getMessenger();
    public static Plugin plugin;
    public static FileConfiguration config;
    public static boolean isExceptionShutdownable = ModeConstants.IS_EXCEPTION_SHUTDOWNABLE;
    public static HikariDataSource SQLITE_POOL;
    public static HikariDataSource POSTGRES_POOL;
    public static Map<String, List<Component>> MODE_JOIN_MESSAGES; // keyed by game_mode_name, only the ones this mode shows
    public static List<Component> POTPISSERS_JOIN_MESSAGES;
    public static int POSTGRESQL_SERVER_ID;
    public static Integer worldBorderRadius;
    public static String defaultKitName;
    public static String defaultAttackSpeedName;
    public static Integer sharpnessLimit;
    public static Integer powerLimit;
    public static Integer protectionLimit;
    public static boolean isMobDamageImmunityToggled = false;
    public static final Set<CompletableFuture<?>> blockingTasks = Collections.newSetFromMap(new WeakHashMap<>());
    public static final HashMap<String, CompletableFuture<Void>> serializationTasks = new HashMap<>(Map.ofEntries(
            Map.entry("arenas", CompletableFuture.completedFuture(null)),
            Map.entry("claimsBlocks", CompletableFuture.completedFuture(null)), // TODO impl
            Map.entry("publicWarps", CompletableFuture.completedFuture(null)),
            Map.entry("privateWarps", CompletableFuture.completedFuture(null)),
            Map.entry("locationWarps", CompletableFuture.completedFuture(null)),
            Map.entry("serverWarps", CompletableFuture.completedFuture(null))
    ));
    public static final boolean IS_REVERTED_STRENGTH = ModeConstants.IS_REVERTED_STRENGTH;
    public static final boolean IS_NETHERITE_SWORD_NERFED = ModeConstants.IS_NETHERITE_SWORD_NERFED;
    public static final boolean IS_JOIN_SPAWN_TELEPORT = ModeConstants.IS_JOIN_SPAWN_TELEPORT;
    public static final boolean IS_KIT_SERVER = ModeInfo.IS_KIT_SERVER;
}

package com.memeasaur.potpissersdefault.player;

import com.memeasaur.database.postgres.Routines;
import com.memeasaur.database.sqlite.tables.records.PlayerDataRecord;
import com.memeasaur.database.sqlite.tables.records.LoggerUpdatesRecord;
import org.jooq.Record2;
import org.jooq.exception.DataAccessException;
import static com.memeasaur.database.sqlite.Tables.LOGGER_UPDATES;
import static com.memeasaur.potpissersdefault.Util.Serialization.SQL.PlayerDataUpdates.fetchSavedPlayer;
import static com.memeasaur.potpissersdefault.Util.Serialization.SQL.PlayerDataUpdates.fetchReplaceUserReturnId;
import static com.memeasaur.potpissersdefault.Util.Serialization.SQL.PlayerDataUpdates.fetchReplacePlayerDataVoid;
import static com.memeasaur.potpissersdefault.Util.Serialization.SQL.PlayerDataUpdates.fetchUpsertLoggerUpdateVoid;
import io.papermc.paper.scoreboard.numbers.NumberFormat;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.scoreboard.*;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;
import static com.memeasaur.potpissersdefault.player.AbstractPartyData.executeNetworkPartyMessage;
import static com.memeasaur.potpissersdefault.player.NetworkPartyData.fetchExistingNetworkParty;
import static com.memeasaur.potpissersdefault.player.ScoreboardData.SCOREBOARD_STRING;
import static com.memeasaur.potpissersdefault.player.LogoutMethods.handleLogoutTeleport;
import static com.memeasaur.potpissersdefault.Util.Constants.Claim.Constants.SPAWN_CLAIM;
import static com.memeasaur.potpissersdefault.player.CombatMethods.handleCombatTag;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Constants.LogoutTeleport.STRING_TPA;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Constants1.*;
import static com.memeasaur.potpissersdefault.Util.Claim.Methods.getClaim;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Methods.Component.*;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Methods.Component.getDangerComponent;
import static com.memeasaur.potpissersdefault.player.Timer.handleTimerCancel;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Methods1.executeNetworkPlayerMessage;
import static com.memeasaur.potpissersdefault.Util.Serialization.IO.Methods.handlePotpissersExceptions;
import static com.memeasaur.potpissersdefault.Util.Serialization.SQL.Methods.*;
import static com.memeasaur.potpissersdefault.Util.Serialization.IO.Methods.fetchBukkitObject;
import com.memeasaur.potpissersdefault.Classes.ClaimCoordinate;
import com.memeasaur.potpissersdefault.Classes.LocationCoordinate;
import static com.memeasaur.potpissersdefault.server.ServerState.GAMEMODE_NAME;
import static com.memeasaur.potpissersdefault.server.ServerState.GAMEMODE_NAME_SUFFIX;
import static com.memeasaur.potpissersdefault.server.ServerState.SCHEDULER;
import static com.memeasaur.potpissersdefault.server.ServerState.plugin;
import static com.memeasaur.potpissersdefault.server.ServerState.SQLITE_POOL;
import static com.memeasaur.potpissersdefault.server.ServerState.POSTGRES_POOL;
import static com.memeasaur.potpissersdefault.server.ServerState.POSTGRESQL_SERVER_ID;
import static com.memeasaur.potpissersdefault.player.PlayerCaches.loggerUpdateDeadPlayers;
import static com.memeasaur.potpissersdefault.player.PlayerCaches.playerDuelQueue;

// The player data every mode has. Each mode's PlayerData extends this with its own fields.
public abstract class BasePlayerData extends AbstractData {
    public final Integer sqliteId; // TODO -> refactor ALL_CAPS
    public boolean frozen;

    public static final List<Component> JOIN_MESSAGES = PlayerModeHooks.getModeJoinMessages();
    public transient final HashSet<Component> unViewedTipsCache = new HashSet<>(JOIN_MESSAGES);

    // Tag + logout start
    public int combatTag;

    public int logoutTeleportTimer;
    public Location logoutTeleportLocation;
    public String logoutTeleportString;

    public transient BukkitTask logoutTeleportTask;
    // Tag + logout end

    // Duels/claims start
    public final NetworkPartyData[] mutableNetworkParty = new NetworkPartyData[]{null};

    {
        fetchExistingNetworkParty(uuid)
                .thenAccept(optionalParty -> optionalParty
                        .ifPresent(party -> {
                            mutableNetworkParty[0] = party;
                            executeNetworkPartyMessage(uuid, fetchName(), getNormalComponent(Bukkit.getOfflinePlayer(uuid).getName() + " has logged in to " + GAMEMODE_NAME));
                        }));
    }

    public transient Object currentClaim;
    public final transient Location claimPos1;
    public final transient Location claimPos2;

    transient final Set<Player> outgoingTpaRequests = Collections.newSetFromMap(new WeakHashMap<>());

    public void handleRequestTpa(Player p, Player pArg, PlayerData dataArg) {
        if (!dataArg.outgoingTpaHereRequests.contains(p)) {
            outgoingTpaRequests.add(pArg);
            p.sendMessage(getNormalComponent(pArg.getName() + " tpa request sent, don't move"));
            pArg.sendMessage(getFocusComponent("tpa requested by " + p.getName() + ". /tpahere (" + p.getName() + ") to accept"));
        } else {
            handleLogoutTeleport(p, self(), STRING_TPA, pArg.getLocation());
            dataArg.activeTpaHereTasks.put(self(), p);
            pArg.sendMessage(getFocusComponent(p.getName() + " tpa here started, don't move"));
        }
    }

    transient final Set<Player> outgoingTpaHereRequests = Collections.newSetFromMap(new WeakHashMap<>());

    public void handleRequestTpaHere(Player p, Player pArg, PlayerData dataArg) {
        if (!dataArg.outgoingTpaRequests.contains(p)) {
            outgoingTpaHereRequests.add(pArg);
            p.sendMessage(getNormalComponent(pArg.getName() + " tpa here request sent, don't move"));
            pArg.sendMessage(getFocusComponent("tpa here requested by " + p.getName() + ". /tpa (" + p.getName() + ") to accept"));
        } else {
            handleLogoutTeleport(pArg, dataArg, STRING_TPA, p.getLocation());
            dataArg.activeTpaHereTasks.put(self(), p);
            p.sendMessage(getFocusComponent(p.getName() + " tpa here started, don't move"));
        }
    }

    transient final WeakHashMap<PlayerData, Player> activeTpaHereTasks = new WeakHashMap<>();

    public void handleTpaCancel(LivingEntity playerEntity) {
        for (Player pArg : outgoingTpaRequests) {
            pArg.sendMessage(getDangerComponent("tp request from " + Bukkit.getOfflinePlayer(this.uuid).getName() + " was cancelled"));
            playerEntity.sendMessage(getDangerComponent("tp request cancelled"));
        }
        outgoingTpaRequests.clear();

        for (Map.Entry<PlayerData, Player> entry : activeTpaHereTasks.entrySet()) {
            handleTimerCancel(entry.getKey(), entry.getValue());
            playerEntity.sendMessage(getDangerComponent("tp cancelled by " + playerEntity.getName()));
        }
        activeTpaHereTasks.clear();
    }
    public Set<Location> spawnGlassLocations = Collections.newSetFromMap(new WeakHashMap<>());

    // Duels/claims end
    // Movement cd start
    public final ScoreboardTimer movementTimer;
    // Movement cd end
    // FightTracker start
    public PlayerFightTracker playerFightTracker;
    // FightTracker end
    // Cubecore swords start
    public final transient Set<String> currentAttackBuffs = Collections.newSetFromMap(new WeakHashMap<>());
    // Cubecore swords end
    // Harming cd start
    public transient int harmingDamageCd;
    // Harming cd end
    // Shulker cd start
    public int shulkerCd;
    public transient BukkitTask shulkerTimerTask;
    public LocationCoordinate shulkerLocation;
    // Shulker cd end
    // Deathbans start
    public transient String hostAddress;
    // Deathbans end

    public static CompletableFuture<PlayerData> handlePlayerLogin(UUID uuid, Player p, String playerAddress) {
        CompletableFuture<PlayerData> futurePlayerData = new CompletableFuture<>();

        fetchSqlite(db -> fetchSavedPlayer(db, uuid))
                .thenAccept(optionalRow -> {
                    try {
                        if (optionalRow.orElse(null) instanceof Record2<PlayerDataRecord, LoggerUpdatesRecord> row) {
                            handleLoggerUpdate(row.value2(), p, row.value1().getUserId());
                            futurePlayerData.complete(new PlayerData(uuid, row.value1(), p, playerAddress));
                        } else
                            handleSqliteDataCreation(uuid, futurePlayerData, p, playerAddress);
                    } catch (Exception ex) {
                        handlePotpissersExceptions(null, ex);
                    }
                });

        return futurePlayerData;
    }

    protected BasePlayerData(UUID uuid, PlayerDataRecord saved, Player p, String playerAddress) {
        super(uuid);

        sqliteId = saved.getUserId();
        frozen = saved.getFrozen();

        Scoreboard scoreboard = Bukkit.getScoreboardManager().getNewScoreboard();
        p.setScoreboard(scoreboard);
        Objective o = scoreboard.registerNewObjective(SCOREBOARD_STRING, Criteria.DUMMY, getConsoleComponent(SCOREBOARD_STRING));
        o.setDisplaySlot(DisplaySlot.SIDEBAR);
        o.numberFormat(NumberFormat.blank());

        for (ScoreboardData scoreboardData : ScoreboardData.values()) {
            Team team = scoreboard.registerNewTeam(scoreboardData.string);
            team.addEntry(scoreboardData.string);
            team.color(scoreboardData.color);
        }
        // Tag + logout start
        this.combatTag = saved.getCombatTag();
        this.logoutTeleportTimer = saved.getLogoutTeleportTimer();
        // Tag + logout end

        // Claims start
        this.claimPos1 = new Location(p.getWorld(), 0, 64, 0);
        this.claimPos2 = new Location(p.getWorld(), 0, 64, 0);
        this.currentClaim = getClaim(new ClaimCoordinate(p.getLocation()));
        // Claims end
        // Movement cd start
        this.movementTimer = new ScoreboardTimer(ScoreboardData.MOVEMENT, saved.getMovementCd(), 0, self(), uuid, sqliteId);
        // Movement cd end
        // Shulker cd start
        this.shulkerCd = saved.getShulkerCd();
        // Shulker cd end
        this.hostAddress = playerAddress;
    }

    // Each mode's constructor calls these once its own timers exist.
    protected void sendDiscordLink(Player p) {
        SCHEDULER.runTaskLater(plugin, () ->
                p.sendMessage(getFocusComponent("discord: ").append(Component.text("https://discord.gg/Cqnvktf7EF").clickEvent(ClickEvent.openUrl("https://discord.gg/Cqnvktf7EF")).decorate(TextDecoration.UNDERLINED))
                ), RANDOM.nextLong(600, 1800)); // TODO -> make method + make youtube/reddit etc work
    }
    protected void resumeCombatTag() {
        if (combatTag != 0)
            handleCombatTag(self(), combatTag);
    }
    protected void upsertOnlinePlayer(Player p) {
        String name = p.getName();
        fetchPgVoid(c -> Routines.handleUpsertOnlinePlayer(c, uuid, name, GAMEMODE_NAME, GAMEMODE_NAME_SUFFIX, null)); // TODO -> faction
    }

    private PlayerData self() {
        return (PlayerData) this;
    }

    static void handleSqliteDataCreation(UUID uuid, CompletableFuture<PlayerData> futurePlayerData, Player p, String playerAddress) {
        fetchReplaceUserReturnId(uuid)
                .thenAccept(sqliteId ->
                        CompletableFuture.allOf(fetchReplacePlayerDataVoid(sqliteId), fetchUpsertLoggerUpdateVoid(sqliteId, null, null, null))
                                .thenRun(() ->
                                        fetchSqlite(db -> fetchSavedPlayer(db, uuid).orElseThrow(() -> new DataAccessException("THE METHOD CLEARLY SAYS NON NULL!")))
                                                .thenAccept(row -> {
                                                    try {
                                                        handleLoggerUpdate(row.value2(), p, sqliteId);
                                                        futurePlayerData.complete(new PlayerData(uuid, row.value1(), p, playerAddress));
                                                    } catch (Exception ex) {
                                                        handlePotpissersExceptions(null, ex);
                                                    }
                                                })));
    }

    private static void handleLoggerUpdate(LoggerUpdatesRecord saved, Player p, Integer sqliteId) {
        if (saved.getHealth() instanceof Double health) {
            if (health == 0)
                loggerUpdateDeadPlayers.add(p);
            else
                PlayerModeHooks.handleModeLoggedInAlive(p);
            p.setHealth(health);
        }
        if (saved.getBukkitLocation() instanceof byte[] bytes) // TODO health != null && bukkit_location == null would be a problem, shouldn't be possible
            fetchBukkitObject(bytes, Location.class)
                    .thenAccept(location -> {
                        p.teleport(location);
                        fetchSqliteVoid(db -> db.update(LOGGER_UPDATES)
                                .setNull(LOGGER_UPDATES.HEALTH)
                                .setNull(LOGGER_UPDATES.BUKKIT_LOCATION)
                                .where(LOGGER_UPDATES.USER_ID.eq(sqliteId))
                                .execute());
                    });
        if (saved.getBukkitInventory() instanceof byte[] bytes) {
            CompletableFuture<ItemStack[]> futureInventory = fetchBukkitObject(bytes, ItemStack[].class);
            fetchSqliteVoid(db -> db.update(LOGGER_UPDATES)
                    .setNull(LOGGER_UPDATES.BUKKIT_INVENTORY)
                    .where(LOGGER_UPDATES.USER_ID.eq(sqliteId))
                    .execute())
                    .thenRun(() -> futureInventory
                            .thenAccept(inventory -> p.getInventory().setContents(inventory)));
        }
    }

    public AbstractPartyData[] getActiveMutableParty() {
        return mutableNetworkParty;
    }

    public Stream<? extends AbstractPartyData> getCurrentParties() {
        return Stream.of(mutableNetworkParty[0]).filter(Objects::nonNull);
    }

    public void handleAbstractPartyLeave(UUID partyUUID) {
        if (mutableNetworkParty[0] instanceof AbstractPartyData party && party.uuid.equals(partyUUID))
            mutableNetworkParty[0] = null;
    }

    public CompletableFuture<Integer> fetchCurrentKillStreak() {
        return fetchPgNonnull(c -> Routines.getUserKillStreak(c, uuid, POSTGRESQL_SERVER_ID));
    }

    private String getName() {
        return Bukkit.getOfflinePlayer(uuid).getName();
    }

    @Override
    protected void executeNetworkMessage(Component msg) {
        executeNetworkPlayerMessage(this.uuid, msg);
    }

    @Override
    public boolean isInSpawn() {
        return currentClaim.equals(SPAWN_CLAIM);
    }

    @Override
    protected CompletableFuture<String> fetchName() {
        return CompletableFuture.completedFuture(getName());
    }

    @Override
    protected boolean isSubclassQueued() {
        return playerDuelQueue.containsKey(this);
    }

    @Override
    protected void handleSubclassQueueCancel() {
        playerDuelQueue.remove(this);
    }

    @Override
    protected CompletableFuture<Void> fetchHandleDuelMapVoid(ConcurrentHashMap<UUID, String> map) {
        map.put(uuid, getName());
        return CompletableFuture.completedFuture(null);
    }
}

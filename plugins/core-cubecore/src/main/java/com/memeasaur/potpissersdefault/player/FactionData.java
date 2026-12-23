package com.memeasaur.potpissersdefault.player;

import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;
import java.sql.Types;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;
import static com.memeasaur.potpissersdefault.player.TeamType.*;
import static com.memeasaur.potpissersdefault.PotpissersDefault.*;
import static com.memeasaur.potpissersdefault.Util.Claim.Constants.*;
import static com.memeasaur.potpissersdefault.Util.Claim.Methods.*;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Methods.Component.getNormalComponent;
import static com.memeasaur.potpissersdefault.Util.Serialization.SQL.Methods.*;
import static com.memeasaur.potpissersdefault.mode.ModeConstants.FREE_CLAIM_ITERATIONS;
import static com.memeasaur.potpissersdefault.mode.ModeConstants.SPAWNER_BLOCK_DATA;
import static com.memeasaur.potpissersdefault.world.CubecoreState.*;
import com.memeasaur.potpissersdefault.Classes.ClaimCoordinate;
import static com.memeasaur.potpissersdefault.server.ServerState.GAMEMODE_NAME;
import static com.memeasaur.potpissersdefault.server.ServerState.SERVER;
import static com.memeasaur.potpissersdefault.server.ServerState.SCHEDULER;
import static com.memeasaur.potpissersdefault.server.ServerState.plugin;
import static com.memeasaur.potpissersdefault.server.ServerState.POSTGRES_POOL;
import static com.memeasaur.potpissersdefault.server.ServerState.POSTGRESQL_SERVER_ID;
import static com.memeasaur.potpissersdefault.world.WorldState.claims;
import static com.memeasaur.potpissersdefault.player.PlayerCaches.playerDataCache;



public class FactionData extends AbstractPartyData {
    public static Stream<FactionData> getOnlineFactions() {
        return playerDataCache.values().stream()
                .map(PlayerData::getNullableFaction)
                .distinct()
                .filter(Objects::nonNull);
    }
    public static CompletableFuture<Optional<UUID>> fetchExistingFactionUUID(UUID playerUUID) {
        return fetchPgCallOptionalT("{? = call get_user_faction_uuid(?, ?)}", Types.OTHER, new Object[]{playerUUID, POSTGRESQL_SERVER_ID}, UUID.class);
    }
    public static CompletableFuture<FactionData> fetchHandleNewFactionVoid(PlayerData data, Player p, String name) {
        UUID factionUUID = UUID.randomUUID();
        String message = name + " has been created by " + p.getName();

        return fetchPgCallNonnullT("{? = call handle_faction_creation (?, ?, ?, ?, ?)}", Types.BOOLEAN, new Object[]{factionUUID, name, POSTGRESQL_SERVER_ID, message, data.uuid}, Boolean.class)
                .thenCompose(wasCreated -> {
                    if (!wasCreated) {
                        p.sendMessage("invalid (name)");
                        return CompletableFuture.completedFuture(null);
                    }
                    else {
                        data.handleSetFaction(new FactionData(factionUUID, new HashSet<>(), new HashSet<>()), p);
                        Bukkit.broadcast(getNormalComponent(message));
                        return CompletableFuture.completedFuture(data.getNullableFaction());
                    }
                });
    }
    public static CompletableFuture<Optional<FactionData>> fetchExistingFaction(UUID playerUuid) {
        return fetchExistingFactionUUID(playerUuid)
                .thenCompose(optionalPartyUUID -> {
                    if (optionalPartyUUID.isEmpty())
                        return CompletableFuture.completedFuture(Optional.empty());
                    else {
                        UUID partyUUID = optionalPartyUUID.get();
                        if (getOnlineFactions().filter(faction -> faction.uuid.equals(partyUUID)).findAny().orElse(null) instanceof FactionData factionData)
                            return CompletableFuture.completedFuture(Optional.of(factionData));
                        else
                            return fetchDictList(POSTGRES_POOL, "SELECT * FROM get_party_relations(?)", new Object[]{partyUUID})
                                    .thenCompose(dictList -> {
                                        HashSet<UUID> allies = new HashSet<>();
                                        HashSet<UUID> enemies = new HashSet<>();
                                        for (HashMap<String, Object> dict : dictList) {
                                            if ((Boolean) dict.get("is_ally_else_enemy"))
                                                allies.add((UUID) dict.get("party_arg_uuid"));
                                            else
                                                enemies.add((UUID) dict.get("party_arg_uuid"));
                                        }
                                        return CompletableFuture.completedFuture(Optional.of(new FactionData(partyUUID, allies, enemies)));
                                    });
                    }
                });
    }
    public static CompletableFuture<HashMap<String, Object>> fetchNonnullFactionCurrentDtr(UUID factionUUID) {
        return fetchNonnullDict(POSTGRES_POOL, "SELECT * FROM get_dtr_data(?, ?)", new Object[]{POSTGRESQL_SERVER_ID, factionUUID});
    }
    private Location home;
    public Location getHomeClone() {
        return home.clone();
    }
    public void setHome(Location location, String pName, CompletableFuture<String> futurePartyName) { // TODO -> faction timestamps
        fetchQueryVoid(POSTGRES_POOL, "call update_faction_home(?, ?, ?, ?, ?, ?, ?)", new Object[]{location != null ? location.getWorld().getName() : null, location != null ? location.getBlockX() : null, location != null ? location.getBlockY() : null, location != null ? location.getBlockZ() : null, location != null ? location.getPitch() : null, location != null ? location.getYaw() : null, uuid})
                .thenRun(() -> {
                    home = location;
                    executeNetworkPartyMessage(uuid, futurePartyName, getNormalComponent(pName + " has set your faction's home location (" + (home == null ? "null" : home.getBlockX() + ", " + home.getBlockY() + ", " + home.getBlockZ() + ")")));
                });
    }

    public transient boolean friendlyFire = false;
//    public transient Boolean isRaidable; {
//        // TODO -> query raidable on server start
//        handleExecuteRegenNotificationsTask();
//    }
    private transient BukkitTask regenNotificationsTask;
    public void handleExecuteRegenNotificationsTask() {
        if (regenNotificationsTask == null || regenNotificationsTask.isCancelled())
            regenNotificationsTask =
                    new BukkitRunnable() {
                        float lastIterationDtr = Float.MAX_VALUE;
                        @Override
                        public void run() {
                            fetchNonnullFactionCurrentDtr(uuid)
                                    .thenAccept(resultDict -> {
                                        float currentRegenAdjustedDtr = (float) resultDict.get("current_regen_adjusted_dtr");
                                        if (currentRegenAdjustedDtr == (float) resultDict.get("current_max_dtr")) {
                                            executeNetworkPartyMessage(uuid, fetchName(), getNormalComponent("dtr: " + currentRegenAdjustedDtr));
                                            cancel();
                                            return;
                                        }
                                        else if (raidableFactionsCacheContains(uuid) && currentRegenAdjustedDtr > 0)
                                            fetchNonnullPartyName(uuid)
                                                    .thenAccept(partyName -> {
                                                        Bukkit.broadcast(getNormalComponent(partyName + " is no longer raid-able"));
                                                        raidableFactionsCacheRemove(uuid);
                                                    });
                                        else if ((int) lastIterationDtr < (int) currentRegenAdjustedDtr)
                                            executeNetworkPartyMessage(uuid, fetchName(), getNormalComponent("dtr: " + currentRegenAdjustedDtr));

                                        lastIterationDtr = currentRegenAdjustedDtr;
                                    });
                        }
                    }.runTaskTimer(plugin, 40L, 40L);
    }

    @Override
    public Stream<PlayerData> getOnlineRosterPlayerDataStream() {
        return playerDataCache.values().stream().filter(data -> data.getNullableFaction() == this);
    }

    @Override
    public Stream<? extends Player> getOnlineRosterPlayerStream() {
        return Bukkit.getOnlinePlayers().stream().filter(p -> playerDataCache.get(p).getNullableFaction() == this);
    }

    @Override
    public CompletableFuture<String> fetchNonnullPlayerRankName(UUID uuid) {
        return fetchPgCallNonnullT("{? = call get_user_faction_rank_name(?, ?)}", Types.VARCHAR, new Object[]{uuid, this.uuid}, String.class);
    }

    @Override
    public CompletableFuture<Void> fetchKickVoid(UUID kickedUuid) {
        return fetchQueryVoid(POSTGRES_POOL, "call delete_user_current_faction(?, ?)", new Object[]{kickedUuid, this.uuid});
    }

    @Override
    public CompletableFuture<Void> fetchJoinVoid(UUID playerUUID, String perms) {
        return fetchQueryVoid(POSTGRES_POOL, "CALL upsert_user_current_faction(?, ?, ?)", new Object[]{playerUUID, this.uuid, perms});
    }

    @Override
    public CompletableFuture<Void> fetchDisbandVoid() {
        return fetchQueryVoid(POSTGRES_POOL, "CALL handle_faction_disband(?)", new Object[]{this.uuid});
    }

    @Override
    public void executeLeaderChange(UUID newLeaderUUID) {
        fetchQueryVoid(POSTGRES_POOL, "CALL update_current_faction_leader(?, ?)", new Object[]{this.uuid, newLeaderUUID});
    }

    private FactionData(UUID factionUUID, HashSet<UUID> allies, HashSet<UUID> enemies) {
        super(factionUUID, allies, enemies);
    }
    private static float cachedDtrMax;
    private static void handleCachedDtrMax() {
        fetchPgCallNonnullT("{? = call get_server_max_dtr(?)}", Types.REAL, new Object[]{POSTGRESQL_SERVER_ID}, Float.class)
                .thenAccept(value -> cachedDtrMax = value);
    }
    static {
        handleCachedDtrMax();
    }
    public boolean getIsAbsolutelyRiskingRaidable() {
        handleCachedDtrMax();
        return this.getOnlineRosterPlayerStream().count() > cachedDtrMax;
    }
    public static void handleNameplateReset(Scoreboard s) {
        for (TeamType teamType : TeamType.values()) {
            if (s.getTeam(teamType.name()) instanceof Team team)
                team.unregister();
            {
                Team team = s.registerNewTeam(teamType.name());
                team.color(teamType.color);
                team.setCanSeeFriendlyInvisibles(false);
            }

            if (s.getTeam(teamType.taggedTeamName) instanceof Team team)
                team.unregister();
            {
                Team team = s.registerNewTeam(teamType.taggedTeamName);
                team.color(teamType.taggedColor);
                team.setCanSeeFriendlyInvisibles(false);
            }
        }
    }
    public void handleNameplateCreate(Scoreboard s, Player p, PlayerData data) {
        executeNetworkPartyMessage(uuid, fetchName(), getNormalComponent(p.getName() + " has logged in to " + GAMEMODE_NAME));

        handleNameplateReset(s);

        for (String string : List.of(TEAMMATE.name(), TEAMMATE.taggedTeamName)) {
            Team team = s.getTeam(string);
            team.setCanSeeFriendlyInvisibles(true);
            team.setOption(Team.Option.COLLISION_RULE, Team.OptionStatus.FOR_OWN_TEAM);
        }

        handleNameplates(s, Bukkit.getOnlinePlayers(), data, p);
    }
    public void handleNameplates(Scoreboard s, Collection<? extends Player> collection, PlayerData data, Player p) {
        Team teammates = s.getTeam(TEAMMATE.name());
        Team taggedTeammates = s.getTeam(TEAMMATE.taggedTeamName);

        Team allies = s.getTeam(TeamType.ALLY.name());
        Team taggedAllies = s.getTeam(ALLY.taggedTeamName);
        Team enemies = s.getTeam(ENEMY.name());
        Team taggedEnemies = s.getTeam(ENEMY.taggedTeamName);
        Team neutrals = s.getTeam(NEUTRAL.name());
        Team taggedNeutrals = s.getTeam(NEUTRAL.taggedTeamName);
        Team solos = s.getTeam(SOLO.name());
        Team taggedSolos = s.getTeam(SOLO.taggedTeamName);

        for (Player p1 : collection) {
            PlayerData data1 = playerDataCache.get(p1);
            FactionData factionData1 = data1.getNullableFaction();
            UUID activePartyDataUUID1 = data1.getActiveMutableParty()[0] instanceof AbstractPartyData abstractPartyData ? abstractPartyData.uuid : null;
            if (this == factionData1) { // TODO -> this is weird for being in one ally faction and one enemy party etc, which it probably has to be
                if (data1.hasIncomingClassTags())
                    taggedTeammates.addPlayer(p1);
                else
                    teammates.addPlayer(p1);
                if (data.hasIncomingClassTags())
                    p1.getScoreboard().getTeam(TEAMMATE.taggedTeamName).addPlayer(p);
                else
                    p1.getScoreboard().getTeam(TEAMMATE.name()).addPlayer(p);
            }
            else if (this.allyCache.contains(activePartyDataUUID1)) {
                if (data1.getIsArgTaggingMe(data))
                    taggedAllies.addPlayer(p1);
                else
                    allies.addPlayer(p1);
                if (factionData1 != null) {
                    if (data.getIsArgTaggingMe(data1))
                        p1.getScoreboard().getTeam(ALLY.taggedTeamName).addPlayer(p);
                    else
                        p1.getScoreboard().getTeam(ALLY.name()).addPlayer(p);
                }

            }
            else {
                if (this.enemyCache.contains(activePartyDataUUID1)) {
                    if (data1.getIsArgTaggingMe(data))
                        taggedEnemies.addPlayer(p1);
                    else
                        enemies.addPlayer(p1);
                }
                else if (factionData1 != null && factionData1.getIsAbsolutelyRiskingRaidable()) {
                    if (data1.getIsArgTaggingMe(data))
                        taggedNeutrals.addPlayer(p1);
                    else
                        neutrals.addPlayer(p1);
                } else {
                    if (data1.getIsArgTaggingMe(data))
                        taggedSolos.addPlayer(p1);
                    else
                        solos.addPlayer(p1);
                }

                if (factionData1 != null) {
                    if (factionData1.enemyCache.contains(this.uuid)) {
                        if (data.getIsArgTaggingMe(data1))
                            p1.getScoreboard().getTeam(ENEMY.taggedTeamName).addPlayer(p);
                        else
                            p1.getScoreboard().getTeam(ENEMY.name()).addPlayer(p);
                    }
                    else if (this.getIsAbsolutelyRiskingRaidable()) {
                        if (data.getIsArgTaggingMe(data1))
                            p1.getScoreboard().getTeam(NEUTRAL.taggedTeamName).addPlayer(p);
                        else
                            p1.getScoreboard().getTeam(NEUTRAL.name()).addPlayer(p);
                    }
                    else {
                        if (data.getIsArgTaggingMe(data1))
                            p1.getScoreboard().getTeam(SOLO.taggedTeamName).addPlayer(p);
                        else
                            p1.getScoreboard().getTeam(SOLO.name()).addPlayer(p);
                    }
                }
            }
        }
    }
    public void handleNameplateUpdate(UUID teamArgUUID, TeamType teamType) {
        this.getOnlineRosterPlayerStream()
                .forEach(player -> {
                    PlayerData data = playerDataCache.get(player);
                    Scoreboard scoreboard = player.getScoreboard();
                    getOnlinePartyStream().filter(party -> party.uuid.equals(teamArgUUID))
                            .findAny()
                            .ifPresent(partyArg -> partyArg.getOnlineRosterPlayerStream()
                                    .forEach(playerArg -> {
                                        if (playerDataCache.get(playerArg).getIsArgTaggingMe(data))
                                            scoreboard.getTeam(teamType.taggedTeamName).addPlayer(playerArg);
                                        else
                                            scoreboard.getTeam(teamType.name()).addPlayer(playerArg);
                                    }));
                });
    }
    long getCurrentClaimSize() {
        return claims.values().stream().filter(claim -> claim.equals(uuid)).count();
    }
    public void handleClaimAttempt(ClaimCoordinate pos1, ClaimCoordinate pos2, Player p, CompletableFuture<String> futurePartyName) {
        SCHEDULER.runTaskAsynchronously(plugin, () -> {
            int minX = Math.min(pos1.x(), pos2.x());
            int maxX = Math.max(pos1.x(), pos2.x());
            int minZ = Math.min(pos1.z(), pos2.z());
            int maxZ = Math.max(pos1.z(), pos2.z());
            long currentClaimSize = getCurrentClaimSize();
            boolean isValid = currentClaimSize == 0;
            int claimCounter = 0;
            String worldName = pos1.worldName();
            for (int x = minX; x <= maxX; x++)
                for (int z = minZ; z <= maxZ; z++) {
                    ClaimCoordinate claimCoordinate = new ClaimCoordinate(worldName, x, z);
                    Object claim = getClaim(claimCoordinate);
                    if (claim.equals(uuid))
                        isValid = true;
                    else if (claim.equals(WILDERNESS_CLAIM))
                        claimCounter++;
                    else {
                        SCHEDULER.runTask(plugin, () ->
                                p.sendMessage("invalid (conflicting claim)"));
                        return;
                    }
                }
            if (!isValid)
                for (int x = minX; x <= maxX; x++)
                    if (getClaim(new ClaimCoordinate(worldName, x, minZ - 1)).equals(uuid) ||
                            getClaim(new ClaimCoordinate(worldName, x, maxZ + 1)).equals(uuid)) {
                        isValid = true;
                        break;
                    }
            if (!isValid)
                for (int z = minZ; z <= maxZ; z++)
                    if (getClaim(new ClaimCoordinate(worldName, minX - 1, z)).equals(uuid)
                            || getClaim(new ClaimCoordinate(worldName, maxX + 1, z)).equals(uuid)) {
                        isValid = true;
                        break;
                    }
            if (!isValid)
                SCHEDULER.runTask(plugin, () ->
                        p.sendMessage("invalid (multiple claims)"));
            else {
                long adjustedOriginalClaimSize = Math.max(currentClaimSize - FREE_CLAIM_ITERATIONS, 0);
                long adjustedFinalClaimSize = Math.max(currentClaimSize + claimCounter - FREE_CLAIM_ITERATIONS, 0);
                double totalFinalClaimCost = .0002F * Math.pow(adjustedFinalClaimSize, 2) + adjustedFinalClaimSize;
                double originalFinalClaimCost = .0002F * Math.pow(adjustedOriginalClaimSize, 2) + adjustedOriginalClaimSize;

                int claimCost = (int) Math.round(totalFinalClaimCost - originalFinalClaimCost);
                int finalClaimCounter = claimCounter;

                fetchPgCallOptionalT("{? = CALL update_faction_balance_subtract_return_result(?, ?)}", Types.INTEGER, new Object[]{claimCost, uuid}, Integer.class)
                        .thenAccept(optionalNewBalance -> {
                            if (optionalNewBalance.isEmpty())
                                SCHEDULER.runTask(plugin, () ->
                                        p.sendMessage("invalid (balance)"));
                            else {
                                int blockedClaimCounter = doClaimIterationReturnCounter(pos1, pos2, uuid);
                                List<ClaimCoordinate> factionClaims = claims.entrySet().stream()
                                        .filter(entry -> entry.getValue().equals(uuid))
                                        .map(Map.Entry::getKey).toList();
                                SCHEDULER.runTask(plugin, () -> {
                                    World world = SERVER.getWorld(pos1.worldName());

                                    HashSet<Chunk> claimNearbyChunks = new HashSet<>();
                                    CompletableFuture.allOf(factionClaims.stream().map(coordinate -> world.getChunkAtAsync(coordinate.x() >> 4, coordinate.z() >> 4).thenAccept(claimNearbyChunks::add)).toArray(CompletableFuture[]::new))
                                            .thenRun(() -> {
                                                int claimedChunkSpawners = 0;
                                                for (Chunk chunk : claimNearbyChunks)
                                                    if (chunk.contains(SPAWNER_BLOCK_DATA))
                                                        claimedChunkSpawners++;
                                                executeNetworkPartyMessage(uuid, futurePartyName, getNormalComponent(p.getName() + " has claimed " + finalClaimCounter + "/" + adjustedFinalClaimSize + " blocks for your faction ($" + claimCost + "/$" + totalFinalClaimCost + "), " + blockedClaimCounter + " iterations were blocked by existing claims. total nearby chunks containing both friendly claims and spawners: " + claimedChunkSpawners));
                                            });
                                });
                            }
                        });
            }
        });
    }
    public void handleUnclaimArea(ClaimCoordinate pos1, ClaimCoordinate pos2, Player p, CompletableFuture<String> futurePartyName, UUID playerUUID) {
        SCHEDULER.runTaskAsynchronously(plugin, () -> {
            long currentClaimSize = getCurrentClaimSize();
            int unclaimCounter = doUnclaimIterationReturnCounter(pos1, pos2, uuid);

            handleUnclaimRefundSync(unclaimCounter, p, currentClaimSize, futurePartyName, playerUUID);
        });
    }
    public void handleUnclaimAll(Player p, CompletableFuture<String> futurePartyName, UUID playerUUID) {
        SCHEDULER.runTaskAsynchronously(plugin, () -> {
            long currentClaimSize = getCurrentClaimSize();
            doObjectUnclaim(uuid);

            handleUnclaimRefundSync(currentClaimSize, p, currentClaimSize, futurePartyName, playerUUID);
        });
    }
    public void executeUpdateBalanceAdd(String message, UUID playerUUID, int value) {
        fetchPgCallNonnullT("{? = CALL update_faction_balance_add_return_result(?, ?, ?, ?)}", Types.INTEGER, new Object[]{uuid, message, playerUUID, value}, Integer.class)
                .thenAccept(newFactionBalance ->
                        executeNetworkPartyMessage(uuid, fetchName(), getNormalComponent(message + ". new balance: " + newFactionBalance)));
    }
    void handleUnclaimRefundSync(long unClaimCounter, Player p, long originalClaimSize, CompletableFuture<String> futurePartyName, UUID playerUUID) {
        if (unClaimCounter <= 0)
            SCHEDULER.runTask(plugin, () -> p.sendMessage("invalid (claim)"));
        else {

            long adjustedOriginalClaimSize = Math.max(originalClaimSize - FREE_CLAIM_ITERATIONS, 0);
            long adjustedFinalClaimSize = Math.max(originalClaimSize - unClaimCounter - FREE_CLAIM_ITERATIONS, 0);
            double originalFinalClaimCost = .0002F * Math.pow(adjustedOriginalClaimSize, 2) + adjustedOriginalClaimSize;
            double totalFinalClaimCost = .0002F * Math.pow(adjustedFinalClaimSize, 2) + adjustedFinalClaimSize;

            int unClaimRefundAmount = (int) ((originalFinalClaimCost - totalFinalClaimCost) * .9F); // TODO -> config this

            SCHEDULER.runTask(plugin, () -> {
                if (!getClaim(new ClaimCoordinate(home)).equals(uuid))
                    setHome(null, p.getName(), futurePartyName);
                executeUpdateBalanceAdd(p.getName() + " has unclaimed " + unClaimCounter + " blocks.", playerUUID, unClaimRefundAmount);
            });
        }
    }
    // Cubecore end
}

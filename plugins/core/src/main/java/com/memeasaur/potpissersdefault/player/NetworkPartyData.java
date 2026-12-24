package com.memeasaur.potpissersdefault.player;

import com.memeasaur.database.postgres.Routines;
import com.memeasaur.database.postgres.tables.records.GetPartyRelationsRecord;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;
import static com.memeasaur.potpissersdefault.player.PlayerCaches.playerDataCache;
import static com.memeasaur.potpissersdefault.server.ServerState.POSTGRES_POOL;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Constants1.PARTY_RANK_LEADER;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Methods.Component.getNormalComponent;
import static com.memeasaur.potpissersdefault.Util.Serialization.SQL.Methods.*;

public class NetworkPartyData extends AbstractPartyData {
    private NetworkPartyData(UUID partyUuid, HashSet<UUID> allyCache, HashSet<UUID> enemyCache) {
        super(partyUuid, allyCache, enemyCache);
    }
    public static CompletableFuture<Optional<UUID>> fetchExistingNetworkPartyUUID(UUID playerUUID) {
        return fetchPgOptional(c -> Routines.getUserPartyUuid(c, playerUUID));
    }
    public static CompletableFuture<NetworkPartyData> fetchHandleNewNetworkPartyVoid(PlayerData data, Player p) {
        UUID partyUUID = UUID.randomUUID();
        return fetchPgVoid(c -> Routines.handleInsertPartyMember(c, data.uuid, partyUUID, PARTY_RANK_LEADER))
                .thenCompose(v -> {
                    data.mutableNetworkParty[0] = new NetworkPartyData(partyUUID, new HashSet<>(), new HashSet<>());
                    p.sendMessage(getNormalComponent("party created"));
                    return CompletableFuture.completedFuture(data.mutableNetworkParty[0]);
                });
    }
    public static CompletableFuture<Optional<NetworkPartyData>> fetchExistingNetworkParty(UUID playerUuid) {
        return fetchExistingNetworkPartyUUID(playerUuid)
                .thenCompose(optionalPartyUUID -> {
                    if (optionalPartyUUID.isEmpty()) // TODO -> method-ize this for factionData
                        return CompletableFuture.completedFuture(Optional.empty());
                    else {
                        UUID partyUUID = optionalPartyUUID.get();
                        if (getOnlinePartyStream().filter(party -> party.uuid.equals(partyUUID)).findAny().orElse(null) instanceof NetworkPartyData partyData)
                            return CompletableFuture.completedFuture(Optional.of(partyData));
                        else
                            return fetchPg(c -> Routines.getPartyRelations(c, partyUUID))
                                .thenCompose(dictList -> {
                                    HashSet<UUID> allies = new HashSet<>();
                                    HashSet<UUID> enemies = new HashSet<>();
                                    for (GetPartyRelationsRecord dict : dictList) {
                                        if (dict.getIsAllyElseEnemy())
                                            allies.add(dict.getPartyArgUuid());
                                        else
                                            enemies.add(dict.getPartyArgUuid());
                                    }
                                    return CompletableFuture.completedFuture(Optional.of(new NetworkPartyData(partyUUID, allies, enemies)));
                                });
                    }
                });
    }
    @Override
    public CompletableFuture<Void> fetchDisbandVoid() {
        return fetchPgVoid(c -> Routines.handleNetworkPartyDelete(c, this.uuid));
    }
    @Override
    public CompletableFuture<Void> fetchKickVoid(UUID kickedPlayerUuid) {
        return fetchPgVoid(c -> Routines.deleteUserParty(c, kickedPlayerUuid, this.uuid));
    }

    @Override
    public CompletableFuture<Void> fetchJoinVoid(UUID playerUUID, String perms) {
        return fetchPgVoid(c -> Routines.deletePartyInvite(c, playerUUID, uuid))
                .thenCompose(v -> fetchPgVoid(c -> Routines.insertCurrentPartiesMembersUser(c, playerUUID, uuid, perms)));
    }

    @Override
    public CompletableFuture<String> fetchNonnullPlayerRankName(UUID uuid) {
        return fetchPgNonnull(c -> Routines.getUserNetworkPartyRankName(c, uuid));
    }

    @Override
    public void executeLeaderChange(UUID newLeaderUUID) {
        fetchPgVoid(c -> Routines.handleUpdatePartyLeader(c, this.uuid, newLeaderUUID));
    }

    @Override
    public Stream<PlayerData> getOnlineRosterPlayerDataStream() {
        return playerDataCache.values().stream()
                .filter(data -> data.mutableNetworkParty[0] == this);
    }

    @Override
    public Stream<? extends Player> getOnlineRosterPlayerStream() {
        return Bukkit.getOnlinePlayers().stream()
                .filter(player -> playerDataCache.get(player).mutableNetworkParty[0] == this);
    }
}

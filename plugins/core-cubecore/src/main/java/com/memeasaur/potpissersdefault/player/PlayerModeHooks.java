package com.memeasaur.potpissersdefault.player;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.*;
import java.sql.Types;
import java.sql.*;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import static com.memeasaur.potpissersdefault.player.FactionData.*;
import static com.memeasaur.potpissersdefault.PotpissersDefault.*;
import static com.memeasaur.potpissersdefault.Util.Serialization.SQL.Methods.*;
import javax.annotation.Nullable;
import java.util.UUID;
import java.util.Optional;
import static com.memeasaur.potpissersdefault.player.AbstractPartyData.*;
import java.util.function.Supplier;
import java.util.List;
import org.bukkit.entity.*;
import static com.memeasaur.potpissersdefault.mode.ModeConstants.PLACEABLE_CLAIMS;
import static org.bukkit.event.entity.EntityPotionEffectEvent.Cause.*;
import static org.bukkit.potion.PotionEffectType.*;
import org.bukkit.event.entity.*;
import static com.memeasaur.potpissersdefault.player.CombatMethods.*;
import org.bukkit.block.*;
import static com.memeasaur.potpissersdefault.Util.CubecoreClasses.Utils.*;
import java.util.stream.Stream;
import static com.memeasaur.potpissersdefault.world.CubecoreState.*;
import static com.memeasaur.potpissersdefault.hooks.ModeHooks.*;
import static com.memeasaur.potpissersdefault.server.ServerState.POTPISSERS_JOIN_MESSAGES;
import static com.memeasaur.potpissersdefault.server.ServerState.POSTGRESQL_SERVER_ID;
import static com.memeasaur.potpissersdefault.player.PlayerModeHookDefaults.handleModeScoreboardTimerTick;
import static com.memeasaur.potpissersdefault.player.PlayerModeHookDefaults.getModeJoinMessages;
import static com.memeasaur.potpissersdefault.player.PlayerModeHookDefaults.handleModeMainPartyUUID;
import static com.memeasaur.potpissersdefault.player.PlayerModeHookDefaults.handleModePartyName;


// The mode hooks that player data calls, kept below it. Same hiding rule as ModeHooks.
public class PlayerModeHooks extends PlayerModeHookDefaults {
    // each lookup queries the database, so an explosion asks once per faction rather than once per block
    private static final Map<UUID, Boolean> raidableThisTick = new HashMap<>();
    private static int raidableTick;
    public static boolean isRaidableThisTick(UUID factionUUID) {
        if (raidableTick != Bukkit.getCurrentTick()) {
            raidableTick = Bukkit.getCurrentTick();
            raidableThisTick.clear();
        }
        return raidableThisTick.computeIfAbsent(factionUUID, uuid -> raidableFactionsCacheContains(uuid));
    }
    public static void handleModeScoreboardTimerTick(ScoreboardTimer scoreboardTimer) {
        // Cubecore start
        if (scoreboardTimer instanceof ScoreboardClassItemTimer classTimer && classTimer.booster > 0) {
            classTimer.booster--;
            if (scoreboardTimer.timer > 0)
                scoreboardTimer.timer--;
        }
        // Cubecore end
    }
    // true when this actor may not change the claim. A null actor (not a player, or not loaded yet) is an outsider
    public static boolean isUnbreakableClaim(Object blockClaim, @Nullable PlayerData optionalData) { // Cubecore
        return (blockClaim instanceof String && !PLACEABLE_CLAIMS.contains(blockClaim))
                || (blockClaim instanceof UUID factionUUID
                && !(optionalData != null && optionalData.getNullableFaction() instanceof FactionData factionData && factionData.uuid.equals(factionUUID))
                && !isRaidableThisTick(factionUUID))
                || blockClaim instanceof Integer; // Cubecore
    }
    public static CompletableFuture<Optional<UUID>> handleModeMainPartyUUID(UUID playerUUID, CompletableFuture<Optional<UUID>> futureOptionalNetworkPartyUUID) {
        // Cubecore start
        return fetchExistingFactionUUID(playerUUID).thenCompose(optional -> {
            if (optional.isPresent())
                return CompletableFuture.completedFuture(optional);
            else
        // Cubecore end
        return futureOptionalNetworkPartyUUID; // !
            // Cubecore start
        });
        // Cubecore end
    }
    public static CompletableFuture<String> handleModePartyName(UUID partyUuid, Supplier<CompletableFuture<String>> futureName) {
        // Cubecore start
        return fetchPgCallOptionalT("{? = call get_faction_name(?, ?)}", Types.VARCHAR, new Object[]{partyUuid, POSTGRESQL_SERVER_ID}, String.class)
                .thenCompose(optional -> {
                    if (optional.isPresent())
                        return CompletableFuture.completedFuture(optional.get());
                    else
        // Cubecore end
        return futureName.get();
                    // Cubecore start
                });
        // Cubecore end
    }
    public static List<Component> getModeJoinMessages() {
        return Stream.of(POTPISSERS_JOIN_MESSAGES, CUBECORE_JOIN_MESSAGES, CUBECORE_CLASSES_JOIN_MESSAGES)
                .flatMap(List::stream) // TODO -> line items
                .toList();
    }
}

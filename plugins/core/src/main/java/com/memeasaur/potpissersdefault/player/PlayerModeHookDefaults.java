package com.memeasaur.potpissersdefault.player;

import org.bukkit.entity.Player;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import static com.memeasaur.potpissersdefault.player.AbstractPartyData.*;
import static com.memeasaur.potpissersdefault.PotpissersDefault.*;
import java.util.function.Supplier;
import java.util.List;
import net.kyori.adventure.text.Component;
import static org.bukkit.event.entity.EntityPotionEffectEvent.Cause.*;
import org.bukkit.event.entity.*;
import org.bukkit.*;
import static org.bukkit.potion.PotionEffectType.*;
import org.bukkit.entity.*;
import java.util.*;
import static com.memeasaur.potpissersdefault.server.ServerState.POTPISSERS_JOIN_MESSAGES;
import static com.memeasaur.potpissersdefault.player.PlayerModeHooks.handleModeScoreboardTimerTick;
import static com.memeasaur.potpissersdefault.player.PlayerModeHooks.getModeJoinMessages;
import static com.memeasaur.potpissersdefault.player.PlayerModeHooks.handleModeMainPartyUUID;
import static com.memeasaur.potpissersdefault.player.PlayerModeHooks.handleModePartyName;
import static com.memeasaur.potpissersdefault.player.PlayerModeHooks.handleModeLoggedInAlive;


// What a mode does unless its PlayerModeHooks declares a method with the same signature.
// Always call these through PlayerModeHooks.
public class PlayerModeHookDefaults {
    public static void handleModeScoreboardTimerTick(ScoreboardTimer scoreboardTimer) {
    }
    public static CompletableFuture<Optional<UUID>> handleModeMainPartyUUID(UUID playerUUID, CompletableFuture<Optional<UUID>> futureOptionalNetworkPartyUUID) {
        return futureOptionalNetworkPartyUUID;
    }
    public static CompletableFuture<String> handleModePartyName(UUID partyUuid, Supplier<CompletableFuture<String>> futureName) {
        return futureName.get();
    }
    public static List<Component> getModeJoinMessages() {
        return POTPISSERS_JOIN_MESSAGES;
    }
    public static void handleModeLoggedInAlive(Player p) {
    }
}

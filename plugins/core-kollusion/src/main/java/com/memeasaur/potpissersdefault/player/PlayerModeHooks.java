package com.memeasaur.potpissersdefault.player;

import org.bukkit.entity.Player;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Methods.Component.*;
import java.sql.*;
import java.util.*;
import static com.memeasaur.potpissersdefault.PotpissersDefault.*;
import java.util.List;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Methods.Component.getDangerComponent;
import static org.bukkit.event.entity.EntityPotionEffectEvent.Cause.*;
import org.bukkit.event.entity.*;
import org.bukkit.*;
import static org.bukkit.potion.PotionEffectType.*;
import org.bukkit.entity.*;
import static com.memeasaur.potpissersdefault.world.KollusionState.*;
import java.util.stream.Stream;
import static com.memeasaur.potpissersdefault.hooks.ModeHooks.*;
import static com.memeasaur.potpissersdefault.server.ServerState.POTPISSERS_JOIN_MESSAGES;
import static com.memeasaur.potpissersdefault.player.PlayerModeHookDefaults.handleModeLoggedInAlive;
import static com.memeasaur.potpissersdefault.player.PlayerModeHookDefaults.getModeJoinMessages;


// The mode hooks that player data calls, kept below it. Same hiding rule as ModeHooks.
public class PlayerModeHooks extends PlayerModeHookDefaults {
    public static boolean isUnbreakableClaim(Object blockClaim) {
        return true;// Kollusion !blockClaim.equals(WILDERNESS_CLAIM);
    }
    public static boolean isUnbreakableClaim(Object blockClaim, PlayerData optionalData) {
        return isUnbreakableClaim(blockClaim);
    }
    public static List<Component> getModeJoinMessages() {
        return Stream.concat(POTPISSERS_JOIN_MESSAGES.stream(), KOLLUSION_JOIN_MESSAGES.stream()).toList();
    }
    public static void handleModeLoggedInAlive(Player p) {
        Component loginMessage = getDangerComponent("a player has appeared nearby");
        for (Player playerIteration : p.getLocation().getNearbyPlayers(72)) {
            Component localDistance = Component.text(" [" + Math.round(p.getLocation().distance(playerIteration.getLocation())) + "]").color(NamedTextColor.WHITE);
            playerIteration.sendMessage(loginMessage.append(localDistance));
        }
    }
}

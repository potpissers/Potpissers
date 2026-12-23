package com.memeasaur.potpissersdefault.Listeners.Cubecore;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerTeleportEvent;
import static com.memeasaur.potpissersdefault.PotpissersDefault.*;
import static com.memeasaur.potpissersdefault.mode.ModeConstants.PROTECTED_WARZONE_CLAIM;
import static com.memeasaur.potpissersdefault.Util.Claim.Constants.SPAWN_CLAIM;
import static com.memeasaur.potpissersdefault.Util.Claim.Methods.getClaim;
import static com.memeasaur.potpissersdefault.player.CombatMethods.handleCombatTag;
import static com.memeasaur.potpissersdefault.Util.Constants.Cubecore.Cooldowns.*;
import static com.memeasaur.potpissersdefault.Util.Cubecore.Methods.CombatUtils.handleIsRestrictedMovementKothCheck;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Constants1.CONSUMABLE_BUFFER;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Constants1.getCombatGlow;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Methods.Component.getDangerComponent;
import static com.memeasaur.potpissersdefault.player.Timer.handleScoreboardTimer;
import com.memeasaur.potpissersdefault.Classes.ClaimCoordinate;
import com.memeasaur.potpissersdefault.player.AbstractData;
import com.memeasaur.potpissersdefault.player.ScoreboardTimer;
import com.memeasaur.potpissersdefault.player.PlayerData;
import static com.memeasaur.potpissersdefault.server.ServerState.SCHEDULER;
import static com.memeasaur.potpissersdefault.server.ServerState.plugin;
import static com.memeasaur.potpissersdefault.world.WorldState.privateWarps;
import static com.memeasaur.potpissersdefault.player.PlayerCaches.playerDataCache;


public class PlayerTeleportListener implements Listener {
    @EventHandler
    void onPlayerTeleport(PlayerTeleportEvent e) {
        Player p = e.getPlayer();
        PlayerData data = playerDataCache.get(p);
        if (data.isQueued() || data.getCurrentParties().anyMatch(AbstractData::isQueued)) { // TODO -> upstream this
            e.setCancelled(true);
            p.sendMessage(getDangerComponent("cancelled (queued)"));
        }
        switch (e.getCause()) {
            case ENDER_PEARL -> {
                Object fromClaim = data.currentClaim;
                Location to = e.getTo();
                Object toClaim = getClaim(new ClaimCoordinate(to));
                if (!fromClaim.equals(SPAWN_CLAIM) && toClaim.equals(SPAWN_CLAIM)) {
                    e.setCancelled(true);
                    p.sendMessage(getDangerComponent("cancelled (spawn)"));
                    return;
                }
                if (handleIsRestrictedMovementKothCheck(toClaim, e, p))
                    return;
            }
            case CHORUS_FRUIT -> {
                Location to = e.getTo();
                Object toClaim = getClaim(new ClaimCoordinate(to));
                if (toClaim.equals(SPAWN_CLAIM) && !data.currentClaim.equals(SPAWN_CLAIM)) {
                    e.setCancelled(true); // TODO get new teleport meme
                    p.sendMessage("teleport cancelled, this should retry the teleport in future update");
                    return;
                }
                if (!e.isCancelled()) {
                    ScoreboardTimer scoreboardTimer = data.movementTimer;
                    if (handleIsRestrictedMovementKothCheck(toClaim, e, p))
                        return;
                    else if (scoreboardTimer.timer == 0) {
                        handleScoreboardTimer(scoreboardTimer, CHORUS_CD, data, data.uuid, data.sqliteId);
                        scoreboardTimer.optionalSpamBuffer = Math.max(scoreboardTimer.optionalSpamBuffer, CONSUMABLE_BUFFER);
                        handleChorusFallDamage(p);
                    }
                    else if (scoreboardTimer.optionalSpamBuffer > 0) {
                        p.addPotionEffect(getCombatGlow(CHORUS_CD * 20));
                        handleScoreboardTimer(scoreboardTimer, CHORUS_CD, data, data.uuid, data.sqliteId);
                        scoreboardTimer.optionalSpamBuffer = Math.max(scoreboardTimer.optionalSpamBuffer, CONSUMABLE_BUFFER);
                        handleChorusFallDamage(p);
                        handleCombatTag(data, data.movementTimer.timer);
                    }
                    else {
                        e.setCancelled(true);
                        p.sendMessage(getDangerComponent("cancelled (cooldown)"));
                    }
                }
            }
            case UNKNOWN -> {
                if (e.getFrom().getWorld().getEnvironment().equals(World.Environment.THE_END) && e.getTo().getWorld().getEnvironment().equals(World.Environment.NORMAL) && Math.abs(e.getFrom().getX()) > 5)
                    e.setTo(privateWarps.get("endExit"));
            }
            case END_GATEWAY -> {
                if (data.currentClaim.equals(PROTECTED_WARZONE_CLAIM) && data.combatTag != 0) {
                    e.setCancelled(true);
                    p.sendMessage(getDangerComponent("invalid (tagged)"));
                }

            }
            case END_PORTAL -> {
                e.setTo(privateWarps.get("end")); // TODO -> upstream/config this
            }
        }
    }
    void handleChorusFallDamage(Player p) {
        float fallDistance = p.getFallDistance();
        SCHEDULER.runTaskLater(plugin, () ->
                p.setFallDistance(fallDistance), 1L);
    }
}

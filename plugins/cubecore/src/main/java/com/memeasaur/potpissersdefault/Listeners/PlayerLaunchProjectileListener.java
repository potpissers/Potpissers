package com.memeasaur.potpissersdefault.Listeners;

import com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent;
import com.memeasaur.potpissersdefault.Classes.DuelTracker;
import com.memeasaur.potpissersdefault.Classes.PlayerData;
import com.memeasaur.potpissersdefault.Classes.ScoreboardTimer;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.entity.ThrownPotion;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.UUID;

import static com.memeasaur.potpissersdefault.PotpissersDefault.*;

import static com.memeasaur.potpissersdefault.Util.Combat.Methods.handleCombatTag;
import static com.memeasaur.potpissersdefault.Util.Constants.Cubecore.Cooldowns.*;
import static com.memeasaur.potpissersdefault.Util.Cubecore.Methods.CombatUtils.doClientMovementTimers;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Constants1.*;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Methods.Component.getDangerComponent;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Methods.Timer.handleScoreboardTimer;
import static com.memeasaur.potpissersdefault.ModeConstants.GRAPPLE_CD;

public class PlayerLaunchProjectileListener implements Listener {
    @EventHandler
    void onProjectileLaunchCubecore(PlayerLaunchProjectileEvent e) {
        switch (e.getProjectile().getType()) {
            case POTION -> {
                Player p = e.getPlayer();
                ThrownPotion tp = (ThrownPotion) e.getProjectile();
                if (p.getPitch() < 35F) {
                    new BukkitRunnable() {
                        @Override
                        public void run() {
                            if (!tp.isValid()) {
                                cancel();
                                return;
                            }
                            if (tp.getBoundingBox().overlaps(p.getBoundingBox())) {
                                Location location = p.getLocation().add(p.getLocation().getDirection().normalize().multiply(1.25).add(p.getVelocity()));
                                location.setY(tp.getY());
                                tp.teleport(location);
                                tp.hitEntity(p);
                                cancel();
                            }
                        }
                    }.runTaskTimer(plugin, 3L, 1L);
                }
                if (p.getPitch() < -65F)
                    headSplashPotions.add(tp);

                // Duels start
                PlayerData data = playerDataCache.get(p);
                if (data.playerFightTracker != null && data.playerFightTracker.statTracker instanceof DuelTracker duelTracker) {
                    duelEntities.put(tp, duelTracker);
                    tp.setVisibleByDefault(false);
                    for (UUID uuid : duelTracker.players.keySet())
                        if (Bukkit.getPlayer(uuid) instanceof Player player)
                            player.showEntity(plugin, tp);
                }
                // Duels end
            }
            // Cubecore start
            case ENDER_PEARL -> {
                Player p = e.getPlayer();
                PlayerData data = playerDataCache.get(p);
                if (data.movementTimer.timer == 0) { // TODO || data.movementSpamBuffer[0] > 0
                    handleScoreboardTimer(data.movementTimer, PEARL_CD, data, data.uuid, data.sqliteId);
                    doClientMovementTimers(p, tickPEARL_CD); // TODO move to onsuccessfulteleport probably
                } else {
//                    e.setCancelled(true);
                    e.getProjectile().remove(); // TODO this is a temporary bug surely
                    p.sendMessage(getDangerComponent("cancelled (cooldown)"));
                }
            }
            case WIND_CHARGE -> {
                Player p = e.getPlayer();
                PlayerData data = playerDataCache.get(p);
                ScoreboardTimer scoreboardTimer = data.movementTimer;

//                if (handleIsRestrictedMovementKothCheck(data.currentClaim, e, p))
//                    return; // TODO ?
                if (scoreboardTimer.timer == 0) {
                    handleScoreboardTimer(scoreboardTimer, GRAPPLE_CD, data, data.uuid, data.sqliteId);
                    scoreboardTimer.optionalSpamBuffer = Math.max(scoreboardTimer.optionalSpamBuffer, CONSUMABLE_BUFFER);
                }
                else if (scoreboardTimer.optionalSpamBuffer > 0) {
                    p.addPotionEffect(getCombatGlow(CHORUS_CD * 20));
                    handleScoreboardTimer(scoreboardTimer, CHORUS_CD, data, data.uuid, data.sqliteId);
                    handleCombatTag(data, data.movementTimer.timer);
                }
                else {
                    e.setCancelled(true);
                    p.sendMessage(getDangerComponent("cancelled (cooldown)"));
                }
            }
            // Cubecore end
        }
    }
}
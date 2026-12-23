package com.memeasaur.potpissersdefault.Listeners.Cubecore;

import com.memeasaur.potpissersdefault.player.PlayerData;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityToggleGlideEvent;
import static com.memeasaur.potpissersdefault.PotpissersDefault.*;
import static com.memeasaur.potpissersdefault.Util.Constants.Cubecore.Cooldowns.*;
import static com.memeasaur.potpissersdefault.player.Timer.handleScoreboardTimer;
import static com.memeasaur.potpissersdefault.server.ServerState.SCHEDULER;
import static com.memeasaur.potpissersdefault.server.ServerState.plugin;
import static com.memeasaur.potpissersdefault.player.PlayerCaches.playerDataCache;


public class EntityToggleGlideListener implements Listener {
    @EventHandler
    void onElytraGlide (EntityToggleGlideEvent e) {
        if (e.getEntity() instanceof Player p && e.isGliding()) {

//            scheduler.runTaskLater(plugin, () -> TODO
//                    p.setPose(Pose.STANDING), 1L);
            PlayerData data = playerDataCache.get(p);
            if (data.movementTimer.timer < BOOST_CD)
                handleScoreboardTimer(data.movementTimer, ELYTRA_CD, data, data.uuid, data.sqliteId);

            if (data.elytraTask == null || data.elytraTask.isCancelled()) {
                data.elytraTask = SCHEDULER.runTaskTimer(plugin, () -> {
                    if (p.isGliding())
                        handleScoreboardTimer(data.movementTimer, 2, data, data.uuid, data.sqliteId);
                    else
                        data.elytraTask.cancel();
                }, 20L, 20L);
            }
        }
    }
}

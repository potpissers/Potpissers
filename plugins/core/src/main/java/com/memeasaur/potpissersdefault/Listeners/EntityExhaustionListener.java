package com.memeasaur.potpissersdefault.Listeners;

import com.memeasaur.potpissersdefault.player.PlayerData;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityExhaustionEvent;
import static com.memeasaur.potpissersdefault.player.PlayerCaches.playerDataCache;
import static com.memeasaur.potpissersdefault.Util.Constants.Claim.Constants.SPAWN_CLAIM;
import com.memeasaur.potpissersdefault.hooks.ModeHooks;

public class EntityExhaustionListener implements Listener {
    @EventHandler
    void onPlayerHunger(EntityExhaustionEvent e) {
        Player p = (Player) e.getEntity();
        PlayerData data = playerDataCache.get(p);
        if (data == null)
            return; // TODO retarded
        if (data.currentClaim.equals(SPAWN_CLAIM)) {
            e.setCancelled(true);
            return;
        }
        ModeHooks.handleModeExhaustion(e, p, data);
    }
}

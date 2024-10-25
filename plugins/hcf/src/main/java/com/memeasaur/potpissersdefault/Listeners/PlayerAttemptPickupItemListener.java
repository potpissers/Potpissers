package com.memeasaur.potpissersdefault.Listeners;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerAttemptPickupItemEvent;

import static com.memeasaur.potpissersdefault.PotpissersDefault.*;

public class PlayerAttemptPickupItemListener implements Listener {
    @EventHandler
    void onPlayerCollectItemStack(PlayerAttemptPickupItemEvent e) {
        if (playerDataCache.get(e.getPlayer()).pvpProtectionTimer != 0 && fightTrackerItemStacks.contains(e.getItem().getItemStack())) {
            e.setCancelled(true);
            e.getPlayer().sendMessage("cancelled (pvp protection)");
            return;
        }
    }
}

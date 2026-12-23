package com.memeasaur.potpissersdefault.Listeners;

import com.memeasaur.potpissersdefault.hooks.ModeHooks;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerAttemptPickupItemEvent;

public class PlayerAttemptPickupItemListener implements Listener {
    @EventHandler
    void onPlayerCollectItemStack(PlayerAttemptPickupItemEvent e) {
        ModeHooks.handleModePickup(e);
    }
}

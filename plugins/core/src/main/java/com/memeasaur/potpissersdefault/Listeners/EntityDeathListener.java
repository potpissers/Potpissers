package com.memeasaur.potpissersdefault.Listeners;

import com.memeasaur.potpissersdefault.player.LoggerData;
import com.memeasaur.potpissersdefault.player.LoggerUpdate;
import com.memeasaur.potpissersdefault.player.PlayerData;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.ItemStack;
import java.util.*;
import static com.memeasaur.potpissersdefault.player.AbstractPartyData.executeNetworkPartyMessage;
import static com.memeasaur.potpissersdefault.player.AbstractPartyData.fetchNonnullPartyName;
import static com.memeasaur.potpissersdefault.player.LoggerData.KEY_PIGLIN_LOGGER;
import static com.memeasaur.potpissersdefault.Listeners.PlayerDeathListener.handlePlayerDeath;
import static com.memeasaur.potpissersdefault.mode.ModeConstants.TOTEM_CD;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Methods.Component.getFocusComponent;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Methods.Component.getNormalComponent;
import static com.memeasaur.potpissersdefault.player.Timer.handleScoreboardTimer;
import com.memeasaur.potpissersdefault.hooks.ModeHooks;
import static com.memeasaur.potpissersdefault.player.PlayerCaches.loggerDataCache;



public class EntityDeathListener implements Listener {
    @EventHandler
    void onEntityDeath(EntityDeathEvent e) {
        if (ModeHooks.handleModeEntityDeathStart(e))
            return;
        if (e.getEntity() instanceof Piglin piglin && piglin.getPersistentDataContainer().has(KEY_PIGLIN_LOGGER)) {
            e.getDrops().clear();
            e.setDroppedExp(0);
            if (loggerDataCache.getOrDefault(piglin, null) instanceof LoggerData loggerData) {
                for (ItemStack is : loggerData.playerInventory)
                    if (is != null && is.getType().equals(Material.TOTEM_OF_UNDYING) && ModeHooks.isModeLoggerTotemReady(loggerData)) {
                        loggerData.doTotemLogger();
                        e.setCancelled(true); // TODO cancel eat?
                        e.setReviveHealth(1);
                        is.setAmount(is.getAmount() - 1);
                        PlayerData data = loggerData.playerData;
                        handleScoreboardTimer(data.totemTimer, TOTEM_CD, data, data.uuid, data.sqliteId);
                        Location location = piglin.getLocation();
                        data.getCurrentParties().forEach(party ->
                                executeNetworkPartyMessage(party.uuid, fetchNonnullPartyName(party.uuid), getFocusComponent(piglin.getName() + ": just used my totem at " + location.getBlockX() + ", " + location.getBlockY() + ", " + location.getBlockZ())));
                        return;
                    }
                e.setDroppedExp((int) loggerData.exp);
                Collections.addAll(e.getDrops(), loggerData.playerInventory);
                loggerDataCache.remove(piglin);

                // todo check piglin logger player data saving, it should already be doing it, though
                new LoggerUpdate(0D, piglin.getLocation(), new ItemStack[0]).handleLoggerUpdateData(loggerData.playerData, piglin);
                handlePlayerDeath(e, loggerData.playerData, getNormalComponent(piglin.getName() + "'s logger has been slain"), loggerData.playerInventory);
                // TODO -> get the piglin death message, wherever that is
            }
        }
        else
            ModeHooks.handleModeEntityDeath(e);
    }

}

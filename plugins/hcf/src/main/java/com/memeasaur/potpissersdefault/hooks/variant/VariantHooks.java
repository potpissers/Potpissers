package com.memeasaur.potpissersdefault.hooks.variant;

import com.memeasaur.potpissersdefault.player.PlayerData;
import com.memeasaur.potpissersdefault.Commands.Cubecore.CubecoreCommands;
import com.memeasaur.potpissersdefault.Commands.Cubecore.CubecoreOpCommands;
import org.bukkit.command.Command;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.player.PlayerAttemptPickupItemEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import static com.memeasaur.potpissersdefault.PotpissersDefault.*;
import static com.memeasaur.potpissersdefault.loot.LootTableType.*;
import static com.memeasaur.potpissersdefault.mode.ModeConstants.PROTECTED_WARZONE_CLAIM;
import static com.memeasaur.potpissersdefault.player.CombatMethods.getLootTableLoot;
import static com.memeasaur.potpissersdefault.Util.Constants.CombatConstants.PVP_PROTECTION_TIMER;
import static com.memeasaur.potpissersdefault.player.PvpProtection.*;
import org.bukkit.Bukkit;
import java.util.HashMap;
import java.util.List;



public class VariantHooks {
    public static void onEnableVariantExtras(JavaPlugin plugin, CubecoreCommands cubecoreCommands, CubecoreOpCommands cubecoreOpCommands) {
        plugin.getCommand("pvpenable").setExecutor(cubecoreCommands);
        plugin.getCommand("enablepvpprotection").setExecutor(cubecoreOpCommands);
    }
    public static void handleVariantLogin(PlayerData data, HashMap<String, Object> resultDict, Player p) {
        int timer = PVP_TIMER_SAVES.recall(data.uuid, (int) resultDict.get("pvp_protection_timer"));
        if (timer == 0 && !p.hasPlayedBefore())
            timer = PVP_PROTECTION_TIMER;
        if (!p.isConnected()) { // quit while loading
            data.pvpProtectionTimer = timer;
            savePvpProtectionTimer(data);
        } else if (timer != 0)
            handlePvpProtectionTimer(data, timer);
    }
    public static void handleVariantQuit(PlayerData data) {
        if (data == null)
            return;
        if (data.pvpProtectionTimerTask != null)
            data.pvpProtectionTimerTask.cancel();
        savePvpProtectionTimer(data);
    }
    public static void handleVariantLoggerRejoin(PlayerData data) {
        if (data.pvpProtectionTimer != 0)
            handlePvpProtectionTimer(data, 0);
    }
    public static void handleVariantDisable() {
        try {
            for (Player p : Bukkit.getOnlinePlayers())
                handleVariantQuit(playerDataCache.get(p));
            PVP_TIMER_SAVES.flush();
        } catch (RuntimeException e) { // the other saves must still finish
            plugin.getLogger().log(java.util.logging.Level.SEVERE, "pvp timers were not all saved", e);
        }
    }
    public static void addVariantKothLoot(List<ItemStack> kothLoot) {
        kothLoot.addAll(getLootTableLoot(1, 1, COMBAT_KOTH_LOOT));
        kothLoot.addAll(getLootTableLoot(1, 0, ECON_KOTH_LOOT));
    }
    public static boolean handleVariantCommand(Command command, Player p, String[] strings) {
        switch (command.getName().toLowerCase()) {
            case "pvpenable" -> { // TODO -> make opCommand instead of this weird shit
                if (p.isOp() && strings.length > 0) {
                    Player pArg = Bukkit.getPlayer(strings[0]);
                    if (pArg != null && playerDataCache.get(pArg).pvpProtectionTimer > 0) {
                        playerDataCache.get(pArg).pvpProtectionTimer = 0;
                        p.sendMessage("done");
                        return true;
                    }
                }
                PlayerData data = playerDataCache.get(p);
                if (data.pvpProtectionTimer == 0) {
                    p.sendMessage("invalid (timer)");
                    return true;
                }
                else {
                    data.pvpProtectionTimer = 0;
                    p.sendMessage("pvp enabled");
                    return true;
                }
            }
        }
        return false;
    }
    public static boolean handleVariantOpCommand(Command command, Player p, String[] strings) {
        switch (command.getName().toLowerCase()) {
            case "enablepvpprotection" -> {
                if (strings.length < 1) {
                    p.sendMessage("?");
                    return true;
                }
                Player pArg = Bukkit.getPlayer(strings[0]);
                if (pArg == null) {
                    p.sendMessage("?");
                    return true;
                }
                handlePvpProtectionTimer(playerDataCache.get(pArg), PVP_PROTECTION_TIMER);
                p.sendMessage("done");
                return true;
            }
        }
        return false;
    }
    public static void handleVariantRespawn(PlayerRespawnEvent e) {
        PlayerData data = playerDataCache.get(e.getPlayer());
        handlePvpProtectionTimer(data, PVP_PROTECTION_TIMER);
    }
    public static boolean handleVariantAttackProtected(EntityDamageByEntityEvent e, Player p, PlayerData data, PlayerData data1) {
        if (data.pvpProtectionTimer != 0 || data1.pvpProtectionTimer != 0) {
            e.setCancelled(true);
            p.sendMessage("cancelled (pvp protection)");
            return true;
        }
        return false;
    }
    public static boolean handleVariantDeathStart(EntityDeathEvent e, Player p, Object claim) {
        if (playerDataCache.get(p).pvpProtectionTimer != 0 && claim.equals(PROTECTED_WARZONE_CLAIM)) {
            e.setCancelled(true);
            p.sendMessage("cancelled (pvp protection)");
            return true;
        }
        return false;
    }
    public static void handleVariantPickup(PlayerAttemptPickupItemEvent e) {
        PlayerData data = playerDataCache.get(e.getPlayer());
        if (data != null && data.pvpProtectionTimer != 0 && fightTrackerItemStacks.contains(e.getItem().getItemStack())) {
            e.setCancelled(true);
            e.getPlayer().sendMessage("cancelled (pvp protection)");
            return;
        }
    }
}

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
import java.util.HashMap;
import java.util.List;


public class VariantHooks {
    public static void onEnableVariantExtras(JavaPlugin plugin, CubecoreCommands cubecoreCommands, CubecoreOpCommands cubecoreOpCommands) {
    }
    public static void handleVariantLogin(PlayerData data, HashMap<String, Object> resultDict, Player p) {
    }
    public static void addVariantKothLoot(List<ItemStack> kothLoot) {
    }
    public static boolean handleVariantCommand(Command command, Player p, String[] strings) {
        return false;
    }
    public static boolean handleVariantOpCommand(Command command, Player p, String[] strings) {
        return false;
    }
    public static void handleVariantRespawn(PlayerRespawnEvent e) {
    }
    public static boolean handleVariantAttackProtected(EntityDamageByEntityEvent e, Player p, PlayerData data, PlayerData data1) {
        return false;
    }
    public static boolean handleVariantDeathStart(EntityDeathEvent e, Player p, Object claim) {
        return false;
    }
    public static void handleVariantPickup(PlayerAttemptPickupItemEvent e) {
    }
    public static void handleVariantQuit(PlayerData data) {
    }
    public static void handleVariantLoggerRejoin(PlayerData data) {
    }
    public static void handleVariantDisable() {
    }
}

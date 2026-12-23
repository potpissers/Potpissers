package com.memeasaur.potpissersdefault;

import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import static com.memeasaur.potpissersdefault.ModeConstants.MCSG_REGEN;
import org.bukkit.event.player.PlayerInteractEvent;

public class ModeHooks {
    public static PotionEffect getCombatGlow(int duration) {
        return new PotionEffect(PotionEffectType.GLOWING, duration, 0);
    }
    public static void handleModeMeleeDamage(EntityDamageByEntityEvent e) {
    }
    public static void handleModeFishingBobberHit(EntityDamageByEntityEvent e) {
    }
    public static void handleModeKillReward(Player p) {
        // Mcsg start
        if (p.getGameMode() != GameMode.SPECTATOR // duel deaths are spectators by now
                && p.getLastDamageCause() != null && p.getLastDamageCause().getDamageSource().getCausingEntity() instanceof Player p1 && p1 != p) {
            p1.addPotionEffect(MCSG_REGEN);
            p1.getInventory().addItem(new ItemStack(Material.GOLDEN_APPLE));
            p1.getInventory().addItem(new ItemStack(Material.ARROW, 8));
        }
        // Mcsg end
    }
    public static void handleModeItemUse(PlayerInteractEvent e, Player p, ItemStack is) {
    }
}

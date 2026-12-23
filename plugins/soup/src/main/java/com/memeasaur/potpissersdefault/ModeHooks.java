package com.memeasaur.potpissersdefault;

import org.bukkit.entity.*;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import static com.memeasaur.potpissersdefault.Util.Constants.CombatConstants.*;
import static com.memeasaur.potpissersdefault.PotpissersDefault.*;
import static com.memeasaur.potpissersdefault.Util.Constants.ScoreboardConstants.*;
import org.bukkit.entity.Player;
import org.bukkit.Material;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

public class ModeHooks {
    public static void handleModeMeleeDamage(EntityDamageByEntityEvent e) {
        // Soup start
        e.setDamage(Math.max(e.getDamage() - 1, 1));
        // Soup end
    }
    public static void handleModeFishingBobberHit(EntityDamageByEntityEvent e) {
        e.setCancelled(true);
    }
    public static void handleModeKillReward(Player p) {
    }
    public static void handleModeItemUse(PlayerInteractEvent e, Player p, ItemStack is) {
        switch (is.getType()) {
            // Soup start
            case MUSHROOM_STEW -> {
                if (e.getHand() != null) {
                    if (p.getHealth() == 20) {
                        if (p.getFoodLevel() <= 20)
                            p.setFoodLevel(Math.min(p.getFoodLevel() + 6, 20));
                    }
                    else
                        p.setHealth(Math.min(p.getHealth() + 8, 20));
                    p.getInventory().setItem(e.getHand(), new ItemStack(Material.BOWL));
                }
            }
            // Soup end
        }
    }
}

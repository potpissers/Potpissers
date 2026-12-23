package com.memeasaur.potpissersdefault;

import com.memeasaur.potpissersdefault.Classes.PlayerData;
import org.bukkit.entity.Player;
import com.memeasaur.potpissersdefault.Classes.ScoreboardTimer;
import static com.memeasaur.potpissersdefault.Util.Claim.Constants.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.entity.AbstractArrow;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.enchantments.Enchantment;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Methods.Component.getDangerComponent;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Methods.Timer.handleScoreboardTimer;
import static com.memeasaur.potpissersdefault.ModeConstants.KNOCKBACK_CD;
import org.bukkit.event.Cancellable;

public class ModeHooks extends ModeHookDefaults {
    public static boolean isUnbreakableClaim(Object blockClaim) {
        return !blockClaim.equals(WILDERNESS_CLAIM);
    }
    public static boolean isUnbreakableClaim(Object blockClaim, PlayerData optionalData) {
        return isUnbreakableClaim(blockClaim);
    }
    private static void handleKnockbackArrow(AbstractArrow aa, PlayerData data, Cancellable e, Player p) {
        ItemStack weapon = aa.getWeapon();
        if (weapon != null && weapon.getEnchantmentLevel(Enchantment.PUNCH) > 0) {
            ScoreboardTimer timer = data.movementTimer;
            if (timer.timer != 0) {
                e.setCancelled(true);
                p.sendMessage(getDangerComponent("punch arrow cancelled (movement cd)"));
                return;
            } else {
                handleScoreboardTimer(timer, KNOCKBACK_CD * weapon.getEnchantmentLevel(Enchantment.PUNCH), data, data.uuid, data.sqliteId);
            }
        }
    }
    public static void handleModeArrowHit(AbstractArrow aa, PlayerData data, EntityDamageByEntityEvent e, Player p, Player p1, PlayerData data1, boolean isSelfInflicted) {
        handleKnockbackArrow(aa, data, e, p);
    }
}

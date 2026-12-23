package com.memeasaur.potpissersdefault.Listeners;

import com.memeasaur.potpissersdefault.Classes.PlayerData;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityExhaustionEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import static com.memeasaur.potpissersdefault.PotpissersDefault.playerDataCache;
import static com.memeasaur.potpissersdefault.Util.Claim.Constants.SPAWN_CLAIM;
import static com.memeasaur.potpissersdefault.Util.Kollusion.Constants.KOLLUSION_EXHAUSTION_NOISE_EXEMPT_REASONS;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Methods.Component.getDangerComponent;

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

        // Kollusion start
        if (e.getExhaustionReason().equals(EntityExhaustionEvent.ExhaustionReason.REGEN)) {
            e.setCancelled(true);
            return;
        }
        float exhaustion = e.getExhaustion();
        if (data.hydrationExhaustion > exhaustion)
            data.hydrationExhaustion -= exhaustion;
        else if (p.getLevel() > 0) {
            data.hydrationExhaustion = data.hydrationExhaustion - exhaustion + 10;
            p.setLevel(p.getLevel() - 1);
        } else {
            if (!data.currentClaim.equals(SPAWN_CLAIM)) {
                p.damage(1);
                p.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 80, 3));
                p.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 80, 0));
                p.addPotionEffect(new PotionEffect(PotionEffectType.NAUSEA, 80, 0));
                p.addPotionEffect(new PotionEffect(PotionEffectType.DARKNESS, 80, 0));
            }
            p.sendMessage(getDangerComponent("your thirst is killing you, you need water"));
        }

        if (!KOLLUSION_EXHAUSTION_NOISE_EXEMPT_REASONS.contains(e.getExhaustionReason())) {
            p.setExp(e.getExhaustion());
            for (LivingEntity entity : p.getLocation().getNearbyLivingEntities(35)) {
                if (entity instanceof Mob mob && mob.getTarget() == null)
                    mob.setTarget(p);
            }
        }
        // Kollusion end
    }
}

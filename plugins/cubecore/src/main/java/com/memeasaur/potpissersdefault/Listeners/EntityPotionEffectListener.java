package com.memeasaur.potpissersdefault.Listeners;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPotionEffectEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.EnumSet;

import static org.bukkit.event.entity.EntityPotionEffectEvent.Cause.*;
import static org.bukkit.event.entity.EntityPotionEffectEvent.Cause.POTION_SPLASH;
import static com.memeasaur.potpissersdefault.PotpissersDefault.bardRegenLevel;
import static com.memeasaur.potpissersdefault.PotpissersDefault.bardStrengthLevel;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Methods.Component.getDangerComponent;
import static org.bukkit.potion.PotionEffectType.*;
import static org.bukkit.potion.PotionEffectType.SLOW_FALLING;

public class EntityPotionEffectListener implements Listener {
    private static final EnumSet<EntityPotionEffectEvent.Cause> PLAYER_DEBUFF_EFFECT_CAUSES = EnumSet.of(ARROW, AREA_EFFECT_CLOUD, POTION_SPLASH);

    // Cubecore start
    private static final EnumSet<EntityPotionEffectEvent.Cause> PLAYER_POTION_EFFECT_CAUSES = EnumSet.of(ARROW, AREA_EFFECT_CLOUD, POTION_DRINK, POTION_SPLASH);
    // Cubecore end
    @EventHandler
    void onPotionEffect (EntityPotionEffectEvent e) {
        if (e.getEntity() instanceof Player p && e.getNewEffect() instanceof PotionEffect potionEffect) {
            PotionEffectType potionEffectType = potionEffect.getType();
            EntityPotionEffectEvent.Cause cause = e.getCause();

            // Cubecore start
//            if (cause.equals(EntityPotionEffectEvent.Cause.ARROW)) {
//                if (DEBUFF_EFFECT_TYPES.contains(e.getNewEffect().getType())) {
//                    e.getModifiedType()
//                }
////                switch (e.getNewEffect().getType()) {
////                    case PotionEffectType.LONG_SLOWNESS, LONG_WEAKNESS, STRONG_HARMING, LONG_POISON, LONG_SLOW_FALLING ->
////                            handleDebuffArrow(data, p, e, GAPPLE_CD * 2);
////                    case SLOWNESS, STRONG_SLOWNESS, POISON, STRONG_POISON, WEAKNESS, SLOW_FALLING, HARMING ->
////                            handleDebuffArrow(data, p, e, GAPPLE_CD);
////                }
//            }
            if (PLAYER_DEBUFF_EFFECT_CAUSES.contains(cause)) {
                if (potionEffectType.equals(STRENGTH) && bardStrengthLevel < potionEffect.getAmplifier()) {
                    e.setCancelled(true); // TODO just make strength not affect pvp damage?
                    p.sendMessage(getDangerComponent("strength effect cancelled"));
                    return;
                }
                else if (potionEffectType.equals(REGENERATION) && bardRegenLevel < potionEffect.getAmplifier()) {
                    e.setCancelled(true);
                    p.sendMessage(getDangerComponent("regen effect cancelled"));
                    return;
                }
                else if (potionEffectType.equals(FIRE_RESISTANCE)) { // TODO config + invis
                    e.setCancelled(true);
                    p.addPotionEffect(new PotionEffect(FIRE_RESISTANCE, (int) Math.round((double) potionEffect.getDuration() * .625), 0));
                    return;
                } else if (potionEffectType.equals(INVISIBILITY)) {
                    e.setCancelled(true);
                    p.addPotionEffect(new PotionEffect(INVISIBILITY, (int) Math.round((double) potionEffect.getDuration() * .625), 0));
                    return;
                }
            }
            // Cubecore end
            if (potionEffectType.equals(SLOW_FALLING) && PLAYER_DEBUFF_EFFECT_CAUSES.contains(cause)) { // TODO -> config this, vanilla combat with it might just be no-combo, which is fun
                e.setCancelled(true);
                p.addPotionEffect(new PotionEffect(SLOW_FALLING, potionEffect.getDuration() / 15, 0));
            }
        }
    }
}

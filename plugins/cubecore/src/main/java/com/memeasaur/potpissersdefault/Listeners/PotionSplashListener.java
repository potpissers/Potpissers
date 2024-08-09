package com.memeasaur.potpissersdefault.Listeners;

import com.memeasaur.potpissersdefault.Classes.ClaimCoordinate;
import com.memeasaur.potpissersdefault.Classes.CubecoreClass;
import com.memeasaur.potpissersdefault.Classes.FactionData;
import com.memeasaur.potpissersdefault.Classes.PlayerData;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.ThrownPotion;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PotionSplashEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.potion.PotionType;

import static com.memeasaur.potpissersdefault.PotpissersDefault.*;
import static com.memeasaur.potpissersdefault.Util.Claim.Constants.SPAWN_CLAIM;
import static com.memeasaur.potpissersdefault.Util.Claim.Methods.getClaim;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Constants.Potion.DEBUFF_EFFECTS;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Constants.Potion.NOT_NERFED_SPLASH_EFFECTS;
import static com.memeasaur.potpissersdefault.Util.Combat.Methods.handleCombatTag;
import static com.memeasaur.potpissersdefault.Util.Constants.Cubecore.Collections.*;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Constants1.COMBAT_TAG;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Methods.Component.getDangerComponent;

public class PotionSplashListener implements Listener {
    @EventHandler
    void onSplashPotion (PotionSplashEvent e) {
        if (e.getPotion().getShooter() instanceof Player p) {
            ThrownPotion thrownPotion = e.getPotion();
            PotionType potionType = thrownPotion.getPotionMeta().getBasePotionType();
            if (!NOT_NERFED_SPLASH_EFFECTS.contains(potionType) && !headSplashPotions.contains(thrownPotion)) {
                for (Entity entity : e.getAffectedEntities()) {
                    if (entity == p) {
                        e.setIntensity(p, e.getIntensity(p) * .85);
                    }
                }
            }
            // Combat tag start
            if (DEBUFF_EFFECTS.contains(potionType) && e.getAffectedEntities().stream().anyMatch(entity -> entity instanceof Player p1 && e.getIntensity(p1) > 0 && p != p1))
                handleCombatTag(playerDataCache.get(p), COMBAT_TAG);
            // Combat tag end

            // Duels start
            if (duelEntities.containsKey(e.getPotion())) {
                for (LivingEntity entity : e.getAffectedEntities())
                    if (entity instanceof Player player && !player.canSee(e.getPotion()))
                        e.setIntensity(player, 0);
            }
            // Duels end

            // Cubecore start
            if (!e.getPotion().getItem().getType().equals(Material.LINGERING_POTION)) {
                if (DEBUFF_EFFECTS.contains(potionType) && getClaim(new ClaimCoordinate(p.getLocation())).equals(SPAWN_CLAIM))
                    for (LivingEntity entity : e.getAffectedEntities())
                        if (entity instanceof Player p1 && p != p1) e.setIntensity(entity, 0);

                PlayerData data = playerDataCache.get(p);
                if (data.currentCubecoreClass instanceof CubecoreClass cubecoreClass && data.getNullableFaction() instanceof FactionData factionData) {
                    switch (cubecoreClass) {
                        case BARD -> {
                            if (BARD_LINGERING_DEBUFF_EFFECTS.contains(potionType))
                                for (LivingEntity entity : e.getAffectedEntities())
                                    if (entity instanceof Player && factionData.equals(playerDataCache.get(entity).getNullableFaction())) {
                                        e.setIntensity(entity, 0);
                                        p.sendMessage("peel debuff negated on " + entity.getName());
                                        entity.sendMessage(p.getName() + " peel debuff negated");
                                    } else
                                        e.setIntensity(p, 0);
                            else if (BARD_LINGERING_BUFF_EFFECTS.contains(potionType))
                                for (LivingEntity entity : e.getAffectedEntities())
                                    if (entity instanceof Player && !factionData.equals(playerDataCache.get(entity).getNullableFaction())) {
                                        e.setIntensity(entity, 0);
                                        p.sendMessage("buff negated on " + entity.getName());
                                        entity.sendMessage(p.getName() + " buff negated");
                                    }
                        }
                        case WARRIOR -> {
                            if (DEBUFF_EFFECTS.contains(potionType)) {
                                for (LivingEntity entity : e.getAffectedEntities())
                                    if (entity instanceof Player && factionData.equals(playerDataCache.get(entity).getNullableFaction())) {
                                        e.setIntensity(entity, 0);
                                        p.sendMessage("debuff negated on " + entity.getName());
                                        entity.sendMessage(p.getName() + " debuff negated");
                                    } else
                                        e.setIntensity(p, 0);
                            }
                        }
                    }
                }
                if (potionType != null && !isBardPassiveDebuffingEnabled) {
                    switch (potionType) {
                        case LONG_POISON -> {
                            for (Entity entity : e.getAffectedEntities())
                                if (entity instanceof Player p1) {
                                    p1.addPotionEffect(new PotionEffect(PotionEffectType.POISON, (int) (e.getIntensity(p1) * 900), 0));
                                    e.setIntensity(p1, 0);
                                    p.sendMessage(getDangerComponent("effect nerfed (player)"));
                                }
                        }
                        case LONG_SLOWNESS -> {
                            for (Entity entity : e.getAffectedEntities())
                                if (entity instanceof Player p1) {
                                    p1.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, (int) (e.getIntensity(p1) * 1800), 0));
                                    e.setIntensity(p1, 0);
                                    p.sendMessage(getDangerComponent("effect nerfed (player)"));
                                }
                        }
                        case LONG_WEAKNESS -> {
                            for (Entity entity : e.getAffectedEntities())
                                if (entity instanceof Player p1) {
                                    p1.addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, (int) (e.getIntensity(p1) * 1800), 0));
                                    e.setIntensity(p1, 0);
                                    p.sendMessage(getDangerComponent("effect nerfed (player)"));
                                }
                        }
                    }
                }
            }
            // Cubecore end
        }
    }
}

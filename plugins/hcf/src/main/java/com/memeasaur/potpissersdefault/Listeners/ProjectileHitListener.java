package com.memeasaur.potpissersdefault.Listeners;

import com.memeasaur.potpissersdefault.Classes.FactionData;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.EnderPearl;
import org.bukkit.Material;
import org.bukkit.entity.FishHook;
import org.bukkit.entity.Piglin;
import org.bukkit.entity.Player;
import com.memeasaur.potpissersdefault.Classes.ClaimCoordinate;
import com.memeasaur.potpissersdefault.Classes.PlayerData;
import org.bukkit.Bukkit;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.potion.PotionType;

import java.util.Objects;

import static com.memeasaur.potpissersdefault.Classes.CubecoreClass.WARRIOR;
import static com.memeasaur.potpissersdefault.PotpissersDefault.*;
import static com.memeasaur.potpissersdefault.PotpissersDefault.grappleHooks;
import static com.memeasaur.potpissersdefault.Util.Claim.Constants.SPAWN_CLAIM;
import static com.memeasaur.potpissersdefault.Util.Claim.Methods.getClaim;
import static com.memeasaur.potpissersdefault.Util.Constants.Cubecore.Collections.*;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Constants.Potion.DEBUFF_EFFECTS;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Methods.Component.getConsoleComponent;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Methods.Component.getDangerComponent;

public class ProjectileHitListener implements Listener {
    @EventHandler
    void onProjectileHit(ProjectileHitEvent e) {
        if (e.getEntity().getShooter() instanceof Player p) {
            switch (e.getEntity().getType()) {
                case FISHING_BOBBER -> {
                    FishHook fh = (FishHook) e.getEntity();
                    if (grappleHooks.contains(fh) && e.getHitBlockFace() != null)
                        fh.setNoPhysics(true);
                    // if rogue go through teammate thanks kayla // TODO
                    if (e.getHitEntity() instanceof Player p1 && playerDataCache.get(p1).combatTag != 0) {
                        p1.hideEntity(plugin, fh);
                        p1.sendActionBar(Component.text("hiding fish hook"));
                    }
                }
                case ENDER_PEARL -> {
                    EnderPearl enderPearl = (EnderPearl) e.getEntity();
                    if (enderPearl.getShooter() instanceof Piglin piglin && loggerDataCache.containsKey(piglin))
                        piglin.damage(5);

                    // Cubecore start
                    if (getClaim(new ClaimCoordinate(enderPearl.getLocation())).equals(SPAWN_CLAIM) && !playerDataCache.get(p).currentClaim.equals(SPAWN_CLAIM)) {
                        e.setCancelled(true);
                        p.sendMessage(getDangerComponent("invalid (entering spawn)"));
                        enderPearl.remove();
                        return;
                    }
                    else if (e.getHitBlock() != null && e.getHitBlock().getType().equals(Material.END_GATEWAY) && playerDataCache.get(p).combatTag != 0) {
                        e.setCancelled(true);
                        p.sendMessage(getDangerComponent("cancelled (tagged)"));
                        enderPearl.remove();
                        return;
                    }
                    // Cubecore end
                }

                // Cubecore start
                case POTION -> {
                    ThrownPotion tp = (ThrownPotion) e.getEntity();
                    if (rogueDebuffs.containsKey(tp)) {
                        p = Bukkit.getPlayer(rogueDebuffs.get(tp));
                        tp.setShooter(p);
                        rogueDebuffs.remove(tp);
                    }
                    if (p != null) {
                        PlayerData data = playerDataCache.get(p);
                        if (e.getHitEntity() instanceof Player p1 && data.getNullableFaction() instanceof FactionData factionData) {
                            PotionType potionType = tp.getPotionMeta().getBasePotionType();
                            boolean isTeammate = factionData.getOnlineRosterPlayerStream()
                                    .anyMatch(player -> player == p1);
                            if (BUFF_ARROW_CLASSES.contains(data.currentCubecoreClass)) {
                                if (BARD_LINGERING_DEBUFF_EFFECTS.contains(potionType) && isTeammate) {
                                    doPotionWarp(tp, e, p1, p);
                                    return;
                                } else if (BARD_LINGERING_BUFF_EFFECTS.contains(potionType) && !isTeammate) {
                                    doPotionWarp(tp, e, p1, p);
                                    return;
                                }
                            } else if (OFFENSIVE_CHASE_CLASSES.contains(data.currentCubecoreClass) && DEBUFF_EFFECTS.contains(potionType) && isTeammate) {
                                doPotionWarp(tp, e, p1, p);
                                return;
                            }
                        }
                    }
                }
                case ARROW -> {
                    Arrow aa = (Arrow)e.getEntity();
                    if (archerArrows.containsKey(aa)) {
                        p = Bukkit.getPlayer(archerArrows.get(aa));
                        aa.setShooter(p);
                        archerArrows.remove(aa);
                    }
                    if (p != null) {
                        if (e.getHitEntity() instanceof Player p1) {
                            PlayerData data = playerDataCache.get(p);
                            if (data.getNullableFaction() instanceof FactionData factionData) {
                                boolean isTeammate = factionData.getOnlineRosterPlayerStream()
                                        .anyMatch(player -> player == p1);
                                if (CHASE_CLASSES.contains(data.currentCubecoreClass) && isTeammate
                                        && (aa.getBasePotionType() == null || DEBUFF_EFFECTS.contains(aa.getBasePotionType()))) {
                                    doArrowWarp(e, aa, p1, p);
                                    return;
                                } else if (BUFF_ARROW_CLASSES.contains(data.currentCubecoreClass) && !isTeammate && BARD_LINGERING_BUFF_EFFECTS.contains(aa.getBasePotionType())) {
                                    doArrowWarp(e, aa, p1, p);
                                    return;
                                } else if (Objects.equals(data.currentCubecoreClass, WARRIOR) && DEBUFF_EFFECTS.contains(aa.getBasePotionType())) {
                                    doArrowWarp(e, aa, p1, p);
                                    return;
                                }
                            }
                        }
                    }
                }
                case SPECTRAL_ARROW -> {
                    SpectralArrow aa = (SpectralArrow) e.getEntity();
                    if (archerArrows.containsKey(aa)) {
                        p = Bukkit.getPlayer(archerArrows.get(aa));
                        aa.setShooter(p);
                        archerArrows.remove(aa);
                    }
                    if (e.getHitEntity() instanceof Player p1) {
                        PlayerData data = playerDataCache.get(p);
                        if (CHASE_CLASSES.contains(data.currentCubecoreClass) && data.getNullableFaction() instanceof FactionData factionData && factionData.getOnlineRosterPlayerStream().anyMatch(player -> player == p1)) {
                            aa.remove();
                            e.setCancelled(true);
                            SpectralArrow arrow = (SpectralArrow) aa.getWorld().spawnEntity(aa.getLocation(), EntityType.SPECTRAL_ARROW);
                            arrow.setVelocity(aa.getVelocity());
                            arrow.setDamage(aa.getDamage());
                            arrow.setPierceLevel(aa.getPierceLevel());
                            arrow.setFireTicks(aa.getFireTicks());
                            arrow.setKnockbackStrength(aa.getKnockbackStrength());
                            aa.setShotFromCrossbow(aa.isShotFromCrossbow());
                            arrow.setCritical(aa.isCritical());
                            arrow.setShooter(p1);
                            arrow.setHasLeftShooter(false);
                            archerArrows.put(arrow, data.uuid);
                            return;
                        }
                    }
                }
                case TRIDENT -> {
                    Trident aa = (Trident)e.getEntity();
                    if (archerArrows.containsKey(aa)) {
                        p = Bukkit.getPlayer(archerArrows.get(aa));
                        aa.setShooter(p);
                        archerArrows.remove(aa);
                    }
                    PlayerData data = playerDataCache.get(p);
                    if (CHASE_CLASSES.contains(data.currentCubecoreClass) && data.getNullableFaction() instanceof FactionData factionData && e.getHitEntity() instanceof Player p1 && factionData.getOnlineRosterPlayerStream().anyMatch(player -> player == p1)) {
                        aa.remove();
                        e.setCancelled(true);
                        Trident trident = (Trident) aa.getWorld().spawnEntity(aa.getLocation(), EntityType.TRIDENT);
                        trident.setVelocity(aa.getVelocity());
                        trident.setDamage(aa.getDamage());
                        trident.setCritical(aa.isCritical());
                        trident.setFireTicks(aa.getFireTicks());
                        trident.setHasDealtDamage(aa.hasDealtDamage());
                        trident.setGlint(aa.hasGlint());
                        trident.setLoyaltyLevel(aa.getLoyaltyLevel());
                        trident.setShooter(p1);
                        trident.setHasLeftShooter(false);
                        archerArrows.put(trident, data.uuid);
                        return;
                    }
                }
                // Cubecore end
            }
        }
    }
    // Cubecore start
    void doArrowWarp(ProjectileHitEvent e, Arrow aa, Player p1, Player p) {
        aa.remove();
        e.setCancelled(true);
        Arrow arrow = aa.getWorld().spawnArrow(aa.getLocation(), aa.getVelocity(), 0F, 0F);
        arrow.setVelocity(aa.getVelocity());
        arrow.setDamage(aa.getDamage());
        arrow.setPierceLevel(aa.getPierceLevel());
        arrow.setBasePotionType((aa).getBasePotionType());
        arrow.setFireTicks(aa.getFireTicks());
        arrow.setKnockbackStrength(aa.getKnockbackStrength());
        aa.setShotFromCrossbow(aa.isShotFromCrossbow());
        arrow.setCritical(aa.isCritical());
        arrow.setShooter(p1);
        arrow.setHasLeftShooter(false);
        archerArrows.put(arrow, p.getUniqueId());
        p.sendMessage(getConsoleComponent("arrow warped through player"));
    }
    void doPotionWarp(ThrownPotion tp, ProjectileHitEvent e, Player p1, Player p) {
        tp.remove();
        e.setCancelled(true);
        ThrownPotion thrownPotion = (ThrownPotion) tp.getWorld().spawnEntity(tp.getLocation(), EntityType.POTION);
        thrownPotion.setVelocity(tp.getVelocity());
        thrownPotion.setPotionMeta(tp.getPotionMeta());
        thrownPotion.setFireTicks(tp.getFireTicks());
        thrownPotion.setShooter(p1);
        thrownPotion.setHasLeftShooter(false);
        rogueDebuffs.put(thrownPotion, p.getUniqueId());
    }
    // Cubecore end
}

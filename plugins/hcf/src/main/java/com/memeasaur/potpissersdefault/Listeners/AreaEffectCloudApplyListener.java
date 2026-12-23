package com.memeasaur.potpissersdefault.Listeners;

import com.memeasaur.potpissersdefault.Classes.CubecoreClass;
import com.memeasaur.potpissersdefault.Classes.FactionData;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.ThrownPotion;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.AreaEffectCloudApplyEvent;
import org.bukkit.potion.PotionType;

import static com.memeasaur.potpissersdefault.PotpissersDefault.playerDataCache;
import static com.memeasaur.potpissersdefault.Util.Claim.Constants.SPAWN_CLAIM;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Constants.Potion.DEBUFF_EFFECTS;
import static com.memeasaur.potpissersdefault.Util.Combat.Methods.handleCombatTag;
import static com.memeasaur.potpissersdefault.Util.Constants.Cubecore.Collections.*;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Constants1.COMBAT_TAG;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Methods.Component.getNormalComponent;

public class AreaEffectCloudApplyListener implements Listener {
    @EventHandler
    void onLingeringTick(AreaEffectCloudApplyEvent e) {
        if (e.getEntity().getSource() instanceof ThrownPotion tp && tp.getShooter() instanceof Player p) {
            if (DEBUFF_EFFECTS.contains(tp.getPotionMeta().getBasePotionType())) {
                for (LivingEntity entity : e.getAffectedEntities())
                    if (entity instanceof Player p1) {
                        // Claims start
                        if (playerDataCache.get(p1).currentClaim.equals(SPAWN_CLAIM)) {
                            e.setCancelled(true);
                            return;
                        }
                        else
                            // Claims end
                            handleCombatTag(playerDataCache.get(p), COMBAT_TAG); // Claims
                    }
            }
            // Cubecore start
            if (playerDataCache.get(p).currentCubecoreClass instanceof CubecoreClass cubecoreClass)
                switch (cubecoreClass) {
                    case BARD -> {
                        PotionType type = e.getEntity().getBasePotionType();
                        if (BARD_LINGERING_BUFF_EFFECTS.contains(type)) {
                            FactionData factionData = playerDataCache.get(p).getNullableFaction();
                            e.getAffectedEntities().removeIf(entity -> {
                                if (entity instanceof Player player &&
                                        (player != p && (factionData == null || !factionData.equals(playerDataCache.get(player).getNullableFaction())))) {
                                    entity.sendActionBar(getNormalComponent("hostile bard effect cloud buff negated"));
                                    return true;
                                }

                                return false;
                            });
                        } else if (BARD_LINGERING_DEBUFF_EFFECTS.contains(type)) {
                            FactionData factionData = playerDataCache.get(p).getNullableFaction();
                            e.getAffectedEntities().removeIf(entity -> {
                                if (entity instanceof Player player &&
                                        (player != p && (factionData == null || factionData.equals(playerDataCache.get(player).getNullableFaction())))) {
                                    entity.sendActionBar(getNormalComponent("friendly bard effect cloud debuff negated"));
                                    return true;
                                }

                                return false;
                            });
                        }
                    }
                    case WARRIOR -> {
                        if (DEBUFF_EFFECTS.contains(e.getEntity().getBasePotionType())) {
                            FactionData factionData = playerDataCache.get(p).getNullableFaction();
                            e.getAffectedEntities().removeIf(entity -> {
                                if (entity instanceof Player player &&
                                        (player != p && (factionData == null || factionData.equals(playerDataCache.get(player).getNullableFaction())))) {
                                    entity.sendActionBar(getNormalComponent("friendly bard effect cloud debuff negated"));
                                    return true;
                                }

                                return false;
                            });
                        }
                    }
                }
            // Cubecore end
        }
    }
}

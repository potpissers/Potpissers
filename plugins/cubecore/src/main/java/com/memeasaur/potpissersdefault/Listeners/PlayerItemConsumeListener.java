package com.memeasaur.potpissersdefault.Listeners;

import com.memeasaur.potpissersdefault.Classes.PlayerData;
import com.memeasaur.potpissersdefault.Classes.ScoreboardTimer;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.List;
import java.util.UUID;

import static com.memeasaur.potpissersdefault.PotpissersDefault.playerDataCache;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Constants1.*;
import static com.memeasaur.potpissersdefault.Util.Constants.Cubecore.Cooldowns.*;
import static com.memeasaur.potpissersdefault.Util.Constants.Cubecore.NamespacedKeys.KEY_ANTIDOTE;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Constants1.getCombatGlow;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Methods.Component.getDangerComponent;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Methods.Timer.handleScoreboardTimer;
import static org.bukkit.potion.PotionEffectType.*;
import static org.bukkit.potion.PotionEffectType.SLOW_FALLING;
import static com.memeasaur.potpissersdefault.ModeConstants.OPPLE_CD;
import static com.memeasaur.potpissersdefault.ModeConstants.TICK_OPPLE_CD;
import static com.memeasaur.potpissersdefault.ModeConstants.TOTEM_CD;
import static com.memeasaur.potpissersdefault.ModeConstants.TICK_TOTEM_CD;

public class PlayerItemConsumeListener implements Listener {
    @EventHandler
    void onPlayerMaterialEat(PlayerItemConsumeEvent e) {
        Player p = e.getPlayer();
        switch (e.getItem().getType()) {
            case ENCHANTED_GOLDEN_APPLE -> {
                PlayerData data = playerDataCache.get(p);
                if (e.getItem().getItemMeta().getPersistentDataContainer().has(KEY_OPPLE_TOTEM)) {
                    e.setCancelled(true);
                    if (data.totemTimer.timer != 0 || data.oppleTimer.timer != 0) {
                        p.sendMessage(getDangerComponent("cancelled (cooldown)"));
                        return;
                    }
                    else {
                        p.getWorld().playSound(p, Sound.ENTITY_PLAYER_BURP, 1f, 1f);
                        ItemStack is = p.getInventory().getItem(e.getHand());
                        is.setAmount(is.getAmount() - 1);
                        p.setFoodLevel(Math.min(p.getFoodLevel() + 4, 20));
                        p.setSaturation(Math.min(p.getSaturation() + 9.6F, 20F));
                        p.removePotionEffect(POISON);
                        p.removePotionEffect(SLOWNESS);
                        p.removePotionEffect(WEAKNESS);
                        p.removePotionEffect(SLOW_FALLING);
                        p.addPotionEffects(List.of(new PotionEffect(ABSORPTION, 2400, 3), new PotionEffect(PotionEffectType.REGENERATION, 600, 4), new PotionEffect(PotionEffectType.FIRE_RESISTANCE, 6000, 0), new PotionEffect(RESISTANCE, 6000, 0)));
                        UUID uuid = data.uuid;
                        int sqliteId = data.sqliteId;
                        handleScoreboardTimer(data.oppleTimer, OPPLE_CD, data, uuid, sqliteId);
                        handleScoreboardTimer(data.totemTimer, TOTEM_CD, data, uuid, sqliteId);
                        p.setCooldown(Material.TOTEM_OF_UNDYING, TICK_TOTEM_CD);
                    }
                }
                else {
                    if (data.oppleTimer.timer == 0) {
                        handleScoreboardTimer(data.oppleTimer, OPPLE_CD, data, data.uuid, data.sqliteId);
                        data.oppleTimer.optionalSpamBuffer = CONSUMABLE_BUFFER;
                    }
                    else if (data.oppleTimer.optionalSpamBuffer > 0) {
                        handleScoreboardTimer(data.oppleTimer, OPPLE_CD, data, data.uuid, data.sqliteId);
                        handleScoreboardTimer(data.movementTimer, CONSUMABLE_BUFFER, data, data.uuid, data.sqliteId);
                        data.oppleTimer.optionalSpamBuffer = CONSUMABLE_BUFFER;
                    }
                    else {
                        e.setCancelled(true);
                        p.sendMessage(getDangerComponent("cancelled (cooldown)"));
                        return;
                    }
                }
            }
            case TOTEM_OF_UNDYING -> { // TODO impl eating totems
                if (handleTotemCdReturnValid(p, e, e.getItem())) {
                    p.clearActivePotionEffects();
                    doAbstractTotemConsume(p, 1, 0.6f, p.getWorld(), List.of(new PotionEffect(PotionEffectType.ABSORPTION, 900, 1), new PotionEffect(PotionEffectType.REGENERATION, 900, 1), new PotionEffect(PotionEffectType.FIRE_RESISTANCE, 900, 0)));
                }
            }

            // Cubecore start
            case GOLDEN_APPLE ->
                    handleGappleCd(p, playerDataCache.get(p), e);
            case FIREWORK_ROCKET -> {
                if (playerDataCache.get(p).movementTimer.timer != 0) { // TODO -> spam buffer
                    e.setCancelled(true);
                    p.sendMessage(getDangerComponent("cancelled (cooldown)"));
                }
            }
            case HONEY_BOTTLE -> {
                PlayerData data = playerDataCache.get(p);
                if (data.gappleTimer.timer != 0 && data.movementTimer.timer == 0) {
                    e.setCancelled(true);
                    return;
                }
                if (e.getItem().getItemMeta().getPersistentDataContainer().has(KEY_ANTIDOTE)) {
                    boolean hasPoison = p.getPotionEffect(PotionEffectType.POISON) != null;
                    boolean hasSlowness = p.getPotionEffect(SLOWNESS) != null;
                    boolean hasWeakness = p.getPotionEffect(PotionEffectType.WEAKNESS) != null;
                    int counter = (hasPoison ? 1 : 0) + (hasSlowness ? 1 : 0) + (hasWeakness ? 1 : 0);
                    if (data.movementTimer.timer == 0 || counter <= 1) {
                        if (hasPoison)
                            handleGappleCd(p, data, e);
                        if (hasSlowness) {
                            p.removePotionEffect(SLOWNESS);
                            handleGappleCd(p, data, e);
                        }
                        if (hasWeakness) {
                            p.removePotionEffect(PotionEffectType.WEAKNESS);
                            handleGappleCd(p, data, e);
                        }
                        return;
                    }
                    else {
                        e.setCancelled(true);
                        p.sendMessage(getDangerComponent("cancelled (cooldown)"));
                    }
                }
                else {
                    if (p.getPotionEffect(PotionEffectType.POISON) != null)
                        handleGappleCd(p, data, e);
                    else if (p.getPotionEffect(SLOWNESS) != null) {
                        p.removePotionEffect(SLOWNESS);
                        handleGappleCd(p, data, e);
                    }
                    else if (p.getPotionEffect(PotionEffectType.WEAKNESS) != null) {
                        p.removePotionEffect(PotionEffectType.WEAKNESS);
                        handleGappleCd(p, data, e);
                    }
                }
            }
            case MILK_BUCKET -> {
                if (e.getItem().getItemMeta().getPersistentDataContainer().has(KEY_ANTIDOTE)) {
                    e.setCancelled(true);
                    PlayerData data = playerDataCache.get(p);
                    if (data.antidoteMilkTimer.timer != 0) {
                        p.sendMessage(getDangerComponent("cancelled (antidoteMilk cd)"));
                        return;
                    }
                    p.getInventory().setItemInMainHand(new ItemStack(Material.BUCKET));
                    p.setFoodLevel(Math.min(p.getFoodLevel() + 4, 20));
                    p.setSaturation(Math.min(p.getSaturation() + 9.6F, 20));
                    p.removePotionEffect(POISON);
                    p.removePotionEffect(SLOWNESS);
                    p.removePotionEffect(WEAKNESS);
                    p.addPotionEffects(List.of(new PotionEffect(FIRE_RESISTANCE, 3600, 0), new PotionEffect(ABSORPTION, 2400, 0), new PotionEffect(REGENERATION, 100, 1)));
                    handleScoreboardTimer(data.antidoteMilkTimer, ANTIDOTE_MILK_CD, data, data.uuid, data.sqliteId);
                }
            }
            // Cubecore end
        }
    }
    public static boolean handleTotemCdReturnValid(Player p, Cancellable e, ItemStack is) {
        PlayerData data = playerDataCache.get(p);
        ScoreboardTimer totemTimer = data.totemTimer;
        if (totemTimer.timer != 0) {
            e.setCancelled(true);
            p.sendMessage(getDangerComponent("cancelled (totem cd)"));
            return false;
        }
        else if (is.getItemMeta().getPersistentDataContainer().has(KEY_OPPLE_TOTEM)) {
            e.setCancelled(true);
            if (data.oppleTimer.timer != 0)
                p.sendMessage(getDangerComponent("cancelled (opple cd)"));
            else {
                if (e instanceof PlayerItemConsumeEvent)
                    p.getWorld().playSound(p.getLocation(), Sound.ENTITY_PLAYER_BURP, 1f, 1f);

                doAbstractTotemConsume(p, 4, 9.6f, p.getWorld(), List.of(new PotionEffect(PotionEffectType.RESISTANCE, 0, 1000)));
                p.removePotionEffect(POISON);
                p.removePotionEffect(SLOWNESS);
                p.removePotionEffect(WEAKNESS);
                p.removePotionEffect(SLOW_FALLING);

                handleScoreboardTimer(data.oppleTimer, OPPLE_CD, data, data.uuid, data.sqliteId);
                p.setCooldown(Material.ENCHANTED_GOLDEN_APPLE, TICK_OPPLE_CD / 2);

                handleScoreboardTimer(totemTimer, TOTEM_CD, data, data.uuid, data.sqliteId);
                p.setCooldown(Material.TOTEM_OF_UNDYING, TICK_TOTEM_CD / 2);

                is.setAmount(is.getAmount() - 1);
            }
            return false;
        }
        else {
            handleScoreboardTimer(totemTimer, TOTEM_CD, data, data.uuid, data.sqliteId);
            p.setCooldown(Material.TOTEM_OF_UNDYING, TICK_TOTEM_CD / 2);
            return true;
        }
    }
    static void doAbstractTotemConsume(Player p, int hungerGain, float saturationGain, World world, List<PotionEffect> potionEffects) {
        p.setHealth(p.getHealth() + 1);
        p.setFoodLevel(Math.min(p.getFoodLevel() + hungerGain, 20));
        p.setSaturation(Math.min(p.getSaturation() + saturationGain, 20));
        p.playEffect(EntityEffect.PROTECTED_FROM_DEATH);
        world.playSound(p, Sound.ITEM_TOTEM_USE, 1L, 1L);
        world.spawnParticle(Particle.TOTEM_OF_UNDYING, p.getLocation(), 1);
        p.addPotionEffects(potionEffects);
    }

    // Cubecore start
    void handleGappleCd(Player p, PlayerData data, Cancellable e) {
        if (data.gappleTimer.timer == 0) {
            handleScoreboardTimer(data.gappleTimer, GAPPLE_CD, data, data.uuid, data.sqliteId);
            data.gappleTimer.optionalSpamBuffer = CONSUMABLE_BUFFER;
        }
        else if (data.gappleTimer.optionalSpamBuffer > 0) {
            p.addPotionEffect(getCombatGlow(GAPPLE_CD));
            UUID uuid = data.uuid;
            int sqliteId = data.sqliteId;
            handleScoreboardTimer(data.gappleTimer, GAPPLE_CD, data, uuid, sqliteId);
            data.gappleTimer.optionalSpamBuffer = CONSUMABLE_BUFFER;
        }
        else {
            e.setCancelled(true);
            p.sendMessage(getDangerComponent("cancelled (cooldown)"));
        }
    }
    // Cubecore end
}

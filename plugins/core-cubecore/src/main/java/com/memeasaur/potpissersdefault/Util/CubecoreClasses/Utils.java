package com.memeasaur.potpissersdefault.Util.CubecoreClasses;

import com.memeasaur.potpissersdefault.player.Timer;
import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Piglin;
import org.bukkit.entity.Player;
import org.bukkit.entity.Wolf;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.potion.PotionEffect;
import org.bukkit.scheduler.BukkitRunnable;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.stream.Collectors;
import static com.memeasaur.potpissersdefault.PotpissersDefault.*;
import static com.memeasaur.potpissersdefault.Util.Claim.Constants.SPAWN_CLAIM;
import static com.memeasaur.potpissersdefault.Util.Claim.Methods.getClaim;
import static com.memeasaur.potpissersdefault.player.CombatMethods.handleCombatTag;
import static com.memeasaur.potpissersdefault.Util.Constants.Cubecore.Cooldowns.*;
import static com.memeasaur.potpissersdefault.Util.Constants.Cubecore.Sounds.CLASS_ACTIVE_SOUND;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Constants1.*;
import static com.memeasaur.potpissersdefault.player.Timer.handleScoreboardTimer;
import com.memeasaur.potpissersdefault.Classes.ClaimCoordinate;
import com.memeasaur.potpissersdefault.player.LoggerData;
import com.memeasaur.potpissersdefault.Util.Constants.Cubecore.CubecoreClass;
import com.memeasaur.potpissersdefault.player.FactionData;
import com.memeasaur.potpissersdefault.player.PlayerData;
import com.memeasaur.potpissersdefault.player.ScoreboardClassItemTimer;
import static com.memeasaur.potpissersdefault.server.ServerState.plugin;
import static com.memeasaur.potpissersdefault.player.PlayerCaches.playerDataCache;
import static com.memeasaur.potpissersdefault.player.PlayerCaches.loggerDataCache;



public class Utils {
    public static PotionEffect getStackingPotionEffect(LivingEntity livingEntity, PotionEffect potionEffect) {
        if (livingEntity.getPotionEffect(potionEffect.getType()) instanceof PotionEffect currentPotionEffect)
            return new PotionEffect(potionEffect.getType(), potionEffect.getDuration(), currentPotionEffect.getAmplifier() + 1);
        else
            return potionEffect;
    }
    public static BiConsumer<LivingEntity, LivingEntity> getPotionEffectConsumer(boolean isActive, PotionEffect potionEffect, String isType) {
        return isActive
                ? (livingEntity, source) -> handleBardActivePotionEffect(livingEntity, potionEffect, source, isType)
                : (livingEntity, source) -> livingEntity.addPotionEffect(potionEffect);
    }
    public static void handleBardActivePotionEffect(LivingEntity livingEntity, PotionEffect potionEffect, LivingEntity source, String isType) {
        handleActivePotionEffect(livingEntity, potionEffect);
        livingEntity.sendActionBar(Component.text(getBardActiveMaterialMessage(source.getName(), isType)));
    }
    public static void handleActivePotionEffect(LivingEntity livingEntity, PotionEffect potionEffect) {
        livingEntity.addPotionEffect(potionEffect);
        livingEntity.getWorld().playSound(livingEntity, CLASS_ACTIVE_SOUND, 1f, 1f);
    }
    public static String getBardActiveMaterialMessage(String name, String material) {
        return name + "'s " + material + " applied";
    }
    public static void doBardEffect(BardEffect bardEffect, Player p, PlayerData data) {
        bardEffect.classEffect.accept(p, p); // TODO -> combat loggers should continue holding effects
        BiConsumer<LivingEntity, LivingEntity> bardConsumer = bardEffect.bardEffect;
        BiConsumer<LivingEntity, LivingEntity> optionalEnemyConsumer = bardEffect.enemyEffect;
        int radius = bardEffect.radius;
        boolean isActive = bardEffect.isActive;

        byte counter = 0;
        Set<UUID> roster = data.getNullableFaction() instanceof FactionData party
                ? party.getOnlineRosterPlayerDataStream().map(rosterData -> rosterData.uuid).collect(Collectors.toSet())
                : Set.of();

        Location location = p.getLocation();
        boolean isBardInSpawn = data.currentClaim.equals(SPAWN_CLAIM);

        for (Player pNear : location.getNearbyPlayers(bardEffect.radius)) {
            if (p != pNear) {
                if (roster.contains(pNear.getUniqueId())) {
                    if (!isActive || !isBardInSpawn || playerDataCache.get(pNear).currentClaim.equals(SPAWN_CLAIM)) {
                        bardConsumer.accept(pNear, p);
                        counter++;
                        if (pNear.getVehicle() instanceof LivingEntity livingEntity)
                            bardConsumer.accept(livingEntity, p);
                    }
                }
                else if (!isBardInSpawn && optionalEnemyConsumer != null && !playerDataCache.get(pNear).currentClaim.equals(SPAWN_CLAIM)) {
                    optionalEnemyConsumer.accept(pNear, p);
                    if (pNear.getVehicle() instanceof LivingEntity livingEntity)
                        optionalEnemyConsumer.accept(livingEntity, p);
                }
            }
        }
        for (Wolf wolf : location.getNearbyEntitiesByType(Wolf.class, radius)) {
            if (roster.contains(wolf.getOwnerUniqueId()))
                bardConsumer.accept(wolf, p);
            else if (wolf.getOwner() != null && wolf.isAngry() && !isBardInSpawn && !getClaim(new ClaimCoordinate(wolf.getLocation())).equals(SPAWN_CLAIM) && optionalEnemyConsumer != null)
                optionalEnemyConsumer.accept(wolf, p);
        }
        for (Piglin piglin : location.getNearbyEntitiesByType(Piglin.class, radius))
            if (loggerDataCache.get(piglin) instanceof LoggerData loggerData) {
                if (roster.contains(loggerData.playerData.uuid))
                    bardConsumer.accept(piglin, p);
                else if (!isBardInSpawn && !getClaim(new ClaimCoordinate(piglin.getLocation())).equals(SPAWN_CLAIM) && optionalEnemyConsumer != null)
                    optionalEnemyConsumer.accept(piglin, p);
            }

        p.sendActionBar(Component.text(counter + " teammates affected"));
        if (isActive && counter > 0) {
            p.addPotionEffect(getCombatGlow(BARD_ACTIVE_EFFECT_DURATION));
            handleCombatTag(data, COMBAT_TAG);
        }
    }
    public static void handleHoldEffect(Runnable nullableRunnable, ScoreboardClassItemTimer timer, PlayerData data, Player p) {
        if (nullableRunnable != null)
            nullableRunnable.run();

        if (timer.booster == 0) // TODO -> make this work without class to boost timer without being in class
            new BukkitRunnable() { // TODO -> storing these in a playerData hashSet and only needing one task would be better
                final CubecoreClass cubecoreClass = data.currentCubecoreClass;
                final PlayerInventory playerInventory = p.getInventory();
                final Material material = timer.material;
                @Override
                public void run() {
                    if (Objects.equals(data.currentCubecoreClass, cubecoreClass) &&
                            (material.equals(playerInventory.getItemInMainHand().getType()) || material.equals(playerInventory.getItemInOffHand().getType()))) {
                        timer.booster = BARD_HOLD_EFFECT_DURATION / 20;

                        if (nullableRunnable != null)
                            nullableRunnable.run();
                    }
                    if (timer.optionalSpamBuffer != null && timer.optionalSpamBuffer > 0)
                        timer.optionalSpamBuffer--;

                    if (timer.booster > 0)
                        timer.booster--;
                    else
                        cancel();
                }
            }.runTaskTimer(plugin, 0L, 20L);

        timer.booster = BARD_HOLD_EFFECT_DURATION / 20;
    }
    public static void handleClassActive(ScoreboardClassItemTimer timer, PlayerData data, int cooldown, Player p, Runnable classRunnable, ItemStack is) {
        if (handleClassCooldownReturnAvailable(timer, data, cooldown, p))
            doClassActive(classRunnable, p, timer, cooldown, data, is);
    }
    public static void handleBardActive(ScoreboardClassItemTimer timer, PlayerData data, int cooldown, Player p, BardEffect bardEffect, ItemStack is) {
        if (handleClassCooldownReturnAvailable(timer, data, cooldown, p))
            doBardActive(bardEffect, p, data, timer, cooldown, is);
    }
    private static boolean handleClassCooldownReturnAvailable(ScoreboardClassItemTimer timer, PlayerData data, int cooldown, Player p) {
        if (timer.timer == 0)
            return true;
        else if (timer.optionalSpamBuffer instanceof Integer spamBuffer && spamBuffer > 0) {
            UUID uuid = data.uuid;
            int sqliteId = data.sqliteId;
            handleScoreboardTimer(data.totemTimer, cooldown, data, uuid, sqliteId);
            handleScoreboardTimer(data.oppleTimer, cooldown, data, uuid, sqliteId);
            return true;
        }
        else if (timer.optionalSpamBuffer != null && data.oppleTimer.timer == 0 && data.totemTimer.timer == 0) {
            UUID uuid = data.uuid;
            int sqliteId = data.sqliteId;
            handleScoreboardTimer(data.totemTimer, cooldown, data, uuid, sqliteId);
            handleScoreboardTimer(data.oppleTimer, cooldown, data, uuid, sqliteId);
            timer.optionalSpamBuffer = CONSUMABLE_BUFFER;
            return true;
        }
        else {
            p.sendMessage("invalid (cooldown)");
            return false;
        }
    }
    private static void doBardActive(BardEffect bardEffect, Player p, PlayerData data, ScoreboardClassItemTimer timer, int cooldown, ItemStack is) {
        doBardEffect(bardEffect, p, data);
        handleScoreboardTimer(timer, cooldown, data, data.uuid, data.sqliteId);
        p.setCooldown(is.getType(), cooldown / 3 * 20);
        is.setAmount(is.getAmount() - 1);
    }
    private static void doClassActive(Runnable runnable, Player p, ScoreboardClassItemTimer timer, int cooldown, PlayerData data, ItemStack is) {
        runnable.run();
        Timer.handleScoreboardTimer(timer, cooldown, data, data.uuid, data.sqliteId);
        p.setCooldown(is.getType(), cooldown / 3 * 20);
        is.setAmount(is.getAmount() - 1);
    }
}

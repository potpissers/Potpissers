package com.memeasaur.potpissersdefault.Util.CubecoreClasses;

import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.entity.LivingEntity;
import org.bukkit.potion.PotionEffect;
import java.util.function.BiConsumer;
import static com.memeasaur.potpissersdefault.Util.Constants.Cubecore.PotionEffects.*;
import static com.memeasaur.potpissersdefault.Util.CubecoreClasses.Constants.*;
import static com.memeasaur.potpissersdefault.Util.CubecoreClasses.Utils.*;
import static com.memeasaur.potpissersdefault.world.CubecoreState.*;
import com.memeasaur.potpissersdefault.player.ScoreboardData;



public enum BardEffect {
    ACTIVE_FEATHER(bardActiveJump, Material.FEATHER, ScoreboardData.BARD_FEATHER),
    ACTIVE_MEMBRANE(bardActiveMembrane, Material.PHANTOM_MEMBRANE, ScoreboardData.BARD_MEMBRANE),

    PASSIVE_FEATHER(bardHoldJump, Material.FEATHER, ScoreboardData.BARD_FEATHER, false),
    PASSIVE_MEMBRANE(bardHoldMembrane, Material.PHANTOM_MEMBRANE, ScoreboardData.BARD_MEMBRANE, false),

    PASSIVE_SUGAR(bardHoldSpeed, Material.SUGAR, ScoreboardData.BARD_SUGAR, false),
    ACTIVE_SUGAR(bardActiveSpeed, Material.SUGAR, ScoreboardData.BARD_SUGAR, true),
    PASSIVE_FRES(bardHoldFres, Material.MAGMA_CREAM, ScoreboardData.BARD_FRES, false),
    ACTIVE_FRES(bardActiveFres, Material.MAGMA_CREAM, ScoreboardData.BARD_FRES, true),
    PASSIVE_INVIS(bardHoldInvis, Material.ENDER_EYE, ScoreboardData.BARD_INVIS, false),
    ACTIVE_INVIS(bardActiveInvis, Material.ENDER_EYE, ScoreboardData.BARD_INVIS, true),
    PASSIVE_PUFFERFISH(bardHoldWater, Material.PUFFERFISH, ScoreboardData.BARD_WATER_BREATHING, false),
    ACTIVE_PUFFERFISH(bardActiveWater, Material.PUFFERFISH, ScoreboardData.BARD_WATER_BREATHING, true),
    PASSIVE_HASTE(bardHoldHaste, Material.GOLD_INGOT, ScoreboardData.BARD_HASTE, false),
    ACTIVE_HASTE(bardActiveHaste, Material.GOLD_INGOT, ScoreboardData.BARD_HASTE, true),

    PASSIVE_MELON(bardHoldHealth, Material.GLISTERING_MELON_SLICE, ScoreboardData.BARD_MELON, false),
    ACTIVE_MELON(BARD_ACTIVE_MELON, BARD_ACTIVE_MELON, getActiveEffectDefaultEnemyConsumer(Material.GLISTERING_MELON_SLICE.name()), Material.GLISTERING_MELON_SLICE, ScoreboardData.BARD_MELON, bardRadius, true),

    PASSIVE_WHEAT(BARD_PASSIVE_WHEAT, BARD_PASSIVE_WHEAT, null, Material.WHEAT, ScoreboardData.BARD_WHEAT, bardRadius, false),
    ACTIVE_WHEAT(bardActiveWheat, Material.WHEAT, ScoreboardData.BARD_WHEAT, true),

    ACTIVE_STRENGTH0(bardActiveStrength0, Material.BLAZE_POWDER, ScoreboardData.BARD_STRENGTH, true),
    ACTIVE_STRENGTH1(bardActiveStrength1, Material.BLAZE_POWDER, ScoreboardData.BARD_STRENGTH, true),
    ACTIVE_STRENGTH2(bardActiveStrength2, Material.BLAZE_POWDER, ScoreboardData.BARD_STRENGTH, true),
    PASSIVE_STRENGTH1(bardHoldStrength1, Material.BLAZE_POWDER, ScoreboardData.BARD_STRENGTH, false),
    PASSIVE_STRENGTH2(bardHoldStrength2, Material.BLAZE_POWDER, ScoreboardData.BARD_STRENGTH, false),

    ACTIVE_REGEN0(bardActiveRegen0, Material.GHAST_TEAR, ScoreboardData.BARD_REGEN, true),
    ACTIVE_REGEN1(bardActiveRegen1, Material.GHAST_TEAR, ScoreboardData.BARD_REGEN, true),
    ACTIVE_REGEN2(bardActiveRegen2, Material.GHAST_TEAR, ScoreboardData.BARD_REGEN, true),
    PASSIVE_REGEN1(bardHoldRegen1, Material.GHAST_TEAR, ScoreboardData.BARD_REGEN, false),
    PASSIVE_REGEN2(bardHoldRegen2, Material.GHAST_TEAR, ScoreboardData.BARD_REGEN, false),

    ACTIVE_RESISTANCE(bardActiveResistance, Material.IRON_INGOT, ScoreboardData.BARD_RESISTANCE, true),

    ACTIVE_BARD_HUNGER(bardActiveHunger, Material.BOWL, ScoreboardData.BARD_HUNGER, true),
    ACTIVE_BARD_FATIGUE(bardActiveFatigue, Material.CHARCOAL, ScoreboardData.BARD_FATIGUE, true),
    ACTIVE_ROGUE_HUNGER(rogueActiveHunger, Material.BOWL, ScoreboardData.BARD_HUNGER, true),
    ACTIVE_ROGUE_FATIGUE(rogueActiveFatigue, Material.CHARCOAL, ScoreboardData.BARD_FATIGUE, true),

    ACTIVE_BARD_SLOWNESS(bardActiveSlowness, Material.FERMENTED_SPIDER_EYE, ScoreboardData.BARD_SLOWNESS, bardRadius, true),
    PASSIVE_BARD_ENABLED_SLOWNESS(bardPassiveEnabledSlowness, Material.FERMENTED_SPIDER_EYE, ScoreboardData.BARD_SLOWNESS, bardRadius, false),
    ACTIVE_ARCHER_SLOWNESS(rogueActiveSlowness, Material.FERMENTED_SPIDER_EYE, ScoreboardData.BARD_SLOWNESS, bardRadius, true),
    PASSIVE_ARCHER_DISABLED_SLOWNESS(bardPassiveEnabledSlowness, Material.FERMENTED_SPIDER_EYE, ScoreboardData.BARD_SLOWNESS, rogueRadius, false),
    PASSIVE_ARCHER_ENABLED_SLOWNESS(archerPassiveEnabledSlowness, Material.FERMENTED_SPIDER_EYE, ScoreboardData.BARD_SLOWNESS, rogueRadius, false),

    ACTIVE_BARD_WEAKNESS0(bardActiveWeakness0, Material.INK_SAC, ScoreboardData.BARD_WEAKNESS, bardRadius, true),
    ACTIVE_BARD_WEAKNESS1(bardActiveWeakness1, Material.INK_SAC, ScoreboardData.BARD_WEAKNESS, bardRadius, true),
    PASSIVE_BARD_ENABLED_WEAKNESS(bardPassiveEnabledWeakness, Material.INK_SAC, ScoreboardData.BARD_WEAKNESS, bardRadius, false),
    PASSIVE_ARCHER_DISABLED_WEAKNESS(bardPassiveEnabledWeakness, Material.INK_SAC, ScoreboardData.BARD_WEAKNESS, rogueRadius, false),
    PASSIVE_ARCHER_ENABLED_WEAKNESS(archerPassiveEnabledWeakness, Material.INK_SAC, ScoreboardData.BARD_WEAKNESS, rogueRadius, false),

    PASSIVE_WARRIOR_ENABLED_POISON(warriorPassiveEnabledPoison, Material.SPIDER_EYE, ScoreboardData.BARD_POISON, bardRadius, false),
    ACTIVE_WARRIOR_POISON(bardActivePoison, Material.SPIDER_EYE, ScoreboardData.BARD_POISON, bardRadius, true),

    ACTIVE_WARRIOR_WITHER(warriorActiveWither, Material.COAL, ScoreboardData.BARD_WITHER, bardRadius, true),
    ACTIVE_WARRIOR_SLOW_FALLING(warriorActiveSlowFall, Material.RABBIT_FOOT, ScoreboardData.BARD_SLOW_FALLING, bardRadius, true),
    ACTIVE_ROGUE_WITHER(rogueActiveWither, Material.COAL, ScoreboardData.BARD_WITHER, rogueRadius, true),
    ACTIVE_ROGUE_SLOW_FALLING(ROGUE_ACTIVE_SLOWFALL, Material.RABBIT_FOOT, ScoreboardData.BARD_SLOW_FALLING, rogueRadius, true),

    PASSIVE_ROGUE_DISABLED_POISON(warriorPassiveEnabledPoison, Material.SPIDER_EYE, ScoreboardData.BARD_POISON, rogueRadius, false),
    PASSIVE_ROGUE_ENABLED_POISON(roguePassiveEnabledPoison, Material.SPIDER_EYE, ScoreboardData.BARD_POISON, rogueRadius, false),
    ACTIVE_ROGUE_POISON(rogueActivePoison, Material.SPIDER_EYE, ScoreboardData.BARD_POISON, rogueRadius, true);

    public final BiConsumer<LivingEntity, LivingEntity> classEffect;
    public final BiConsumer<LivingEntity, LivingEntity> bardEffect;
    public final BiConsumer<LivingEntity, LivingEntity> enemyEffect;
    public final Material material;
    public final ScoreboardData scoreboardData;
    public final int radius;
    public final boolean isActive;
    BardEffect(BiConsumer<LivingEntity, LivingEntity> classEffect, BiConsumer<LivingEntity, LivingEntity> bardEffect, BiConsumer<LivingEntity, LivingEntity> enemyEffect, Material material, ScoreboardData scoreboardData, int radius, boolean isActive) {
        this.classEffect = classEffect;
        this.bardEffect = bardEffect;
        this.enemyEffect = enemyEffect;
        this.material = material;
        this.scoreboardData = scoreboardData;
        this.radius = radius;
        this.isActive = isActive;
    }
    BardEffect(PotionEffect bardEffect, Material material, ScoreboardData scoreboardData, boolean isActive) {
        this.classEffect = getPotionEffectConsumer(isActive, bardEffect, material.name());
        this.bardEffect = getPotionEffectConsumer(isActive, bardEffect, material.name());
        this.enemyEffect = isActive ? getActiveEffectDefaultEnemyConsumer(material.name()) : null;
        this.material = material;
        this.scoreboardData = scoreboardData;
        this.radius = bardRadius;
        this.isActive = isActive;
    }
    BardEffect(PotionEffect enemyEffect, Material material, ScoreboardData scoreboardData, int radius, boolean isActive) {
        this.classEffect = getDebuffTeammateConsumer(material.name());
        this.bardEffect = getDebuffTeammateConsumer(material.name());
        this.enemyEffect = getPotionEffectConsumer(isActive, enemyEffect, material.name());
        this.material = material;
        this.scoreboardData = scoreboardData;
        this.radius = radius;
        this.isActive = isActive;
    }
    BardEffect(PotionEffect stackingClassEffect, Material material, ScoreboardData scoreboardData) {
        this.classEffect = getStackingPotionEffectConsumer(stackingClassEffect, material.name());
        this.bardEffect = getStackingPotionEffectConsumer(stackingClassEffect, material.name());
        this.enemyEffect = getActiveEffectDefaultEnemyConsumer(material.name());
        this.material = material;
        this.scoreboardData = scoreboardData;
        this.radius = bardRadius;
        this.isActive = true;
    }
    private static BiConsumer<LivingEntity, LivingEntity> getActiveEffectDefaultEnemyConsumer(String isTypeName) {
        return (livingEntity, source) ->
                livingEntity.sendActionBar(Component.text(source.getName() + "'s " + isTypeName + " detected"));
    }
    private static BiConsumer<LivingEntity, LivingEntity> getDebuffTeammateConsumer(String isType) {
        return ((livingEntity, source) ->
                livingEntity.sendActionBar(Component.text(getBardActiveMaterialMessage(source.getName(), isType))));
    }
    private static BiConsumer<LivingEntity, LivingEntity> getStackingPotionEffectConsumer(PotionEffect potionEffect, String isType) {
        return (livingEntity, source) ->
                handleBardActivePotionEffect(livingEntity, getStackingPotionEffect(livingEntity, potionEffect), source, isType);
    }
}

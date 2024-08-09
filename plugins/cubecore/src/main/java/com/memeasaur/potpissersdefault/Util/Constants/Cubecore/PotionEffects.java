package com.memeasaur.potpissersdefault.Util.Constants.Cubecore;

import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.List;

import static com.memeasaur.potpissersdefault.Util.Constants.Cubecore.Cooldowns.*;

public class PotionEffects {
    public static PotionEffect cubecoreRogueSlow = new PotionEffect(PotionEffectType.SLOWNESS, 10, 3);
    public static PotionEffect cubecoreRogueSlowfalling = new PotionEffect(PotionEffectType.SLOW_FALLING, 10, 0);

    public static PotionEffect MINER_HOLD_HASTE = new PotionEffect(PotionEffectType.HASTE, CLASS_HOLD_EFFECT_DURATION, 1);
    public static PotionEffect MINER_ACTIVE_HASTE = new PotionEffect(PotionEffectType.HASTE, CLASS_ACTIVE_EFFECT_DURATION, 2);

    public static PotionEffect MINER_HOLD_HASTE_UPGRADED = new PotionEffect(PotionEffectType.HASTE, CLASS_HOLD_EFFECT_DURATION, 2);
    public static PotionEffect MINER_ACTIVE_HASTE_UPGRADED = new PotionEffect(PotionEffectType.HASTE, CLASS_ACTIVE_EFFECT_DURATION, 3);

    public static PotionEffect classHoldSpeed = new PotionEffect(PotionEffectType.SPEED, CLASS_HOLD_EFFECT_DURATION, 1);
    public static PotionEffect bardHoldSpeed = new PotionEffect(PotionEffectType.SPEED, BARD_HOLD_EFFECT_DURATION, 1);
    public static PotionEffect classActiveSpeed = new PotionEffect(PotionEffectType.SPEED, CLASS_ACTIVE_EFFECT_DURATION, 2);
    public static PotionEffect bardActiveSpeed = new PotionEffect(PotionEffectType.SPEED, BARD_ACTIVE_EFFECT_DURATION, 2);

    public static PotionEffect classHoldJump = new PotionEffect(PotionEffectType.JUMP_BOOST, BARD_HOLD_EFFECT_DURATION, 1);
    public static PotionEffect bardHoldJump = new PotionEffect(PotionEffectType.JUMP_BOOST, BARD_HOLD_EFFECT_DURATION, 1);
    public static PotionEffect classActiveJump = new PotionEffect(PotionEffectType.JUMP_BOOST, CLASS_ACTIVE_EFFECT_DURATION, 2);
    public static PotionEffect bardActiveJump = new PotionEffect(PotionEffectType.JUMP_BOOST, BARD_ACTIVE_EFFECT_DURATION, 2);

    public static PotionEffect classHoldRegen1 = new PotionEffect(PotionEffectType.REGENERATION, CLASS_HOLD_EFFECT_DURATION, 0);
    public static PotionEffect bardHoldRegen1 = new PotionEffect(PotionEffectType.REGENERATION, BARD_HOLD_EFFECT_DURATION, 0);
    public static PotionEffect classHoldRegen2 = new PotionEffect(PotionEffectType.REGENERATION, CLASS_HOLD_EFFECT_DURATION, 1);
    public static PotionEffect bardHoldRegen2 = new PotionEffect(PotionEffectType.REGENERATION, BARD_HOLD_EFFECT_DURATION, 1);

    public static PotionEffect classActiveRegen0 = new PotionEffect(PotionEffectType.REGENERATION, CLASS_ACTIVE_EFFECT_DURATION, 0);
    public static PotionEffect bardActiveRegen0 = new PotionEffect(PotionEffectType.REGENERATION, BARD_ACTIVE_EFFECT_DURATION, 0);
    public static PotionEffect classActiveRegen1 = new PotionEffect(PotionEffectType.REGENERATION, CLASS_ACTIVE_EFFECT_DURATION, 1);
    public static PotionEffect bardActiveRegen1 = new PotionEffect(PotionEffectType.REGENERATION, BARD_ACTIVE_EFFECT_DURATION, 1);
    public static PotionEffect classActiveRegen2 = new PotionEffect(PotionEffectType.REGENERATION, CLASS_ACTIVE_EFFECT_DURATION, 2);
    public static PotionEffect bardActiveRegen2 = new PotionEffect(PotionEffectType.REGENERATION, BARD_ACTIVE_EFFECT_DURATION, 2);

    public static PotionEffect classHoldMembrane = new PotionEffect(PotionEffectType.SLOW_FALLING, BARD_HOLD_EFFECT_DURATION, 0);// shorter duration more useful probably
    public static PotionEffect bardHoldMembrane = new PotionEffect(PotionEffectType.SLOW_FALLING, BARD_HOLD_EFFECT_DURATION, 0);
    public static PotionEffect classActiveMembrane = new PotionEffect(PotionEffectType.LEVITATION, CLASS_ACTIVE_EFFECT_DURATION, 0);
    public static PotionEffect bardActiveMembrane = new PotionEffect(PotionEffectType.LEVITATION, BARD_ACTIVE_EFFECT_DURATION, 0);

    public static PotionEffect classHoldInvis = new PotionEffect(PotionEffectType.INVISIBILITY, CLASS_HOLD_EFFECT_DURATION, 0);
    public static PotionEffect bardHoldInvis = new PotionEffect(PotionEffectType.INVISIBILITY, BARD_HOLD_EFFECT_DURATION, 0);
    public static PotionEffect classActiveInvis = new PotionEffect(PotionEffectType.INVISIBILITY, CLASS_EXTENDED_ACTIVE_DURATION, 0);
    public static PotionEffect bardActiveInvis = new PotionEffect(PotionEffectType.INVISIBILITY, BARD_EXTENDED_ACTIVE_DURATION, 0);

    public static PotionEffect classHoldFres = new PotionEffect(PotionEffectType.FIRE_RESISTANCE, CLASS_HOLD_EFFECT_DURATION, 0);
    public static PotionEffect bardHoldFres = new PotionEffect(PotionEffectType.FIRE_RESISTANCE, BARD_HOLD_EFFECT_DURATION, 0);
    public static PotionEffect classActiveFres = new PotionEffect(PotionEffectType.FIRE_RESISTANCE, CLASS_EXTENDED_ACTIVE_DURATION, 0);
    public static PotionEffect bardActiveFres = new PotionEffect(PotionEffectType.FIRE_RESISTANCE, BARD_EXTENDED_ACTIVE_DURATION, 0);

    public static PotionEffect classHoldWater = new PotionEffect(PotionEffectType.WATER_BREATHING, CLASS_HOLD_EFFECT_DURATION, 0);
    public static PotionEffect bardHoldWater = new PotionEffect(PotionEffectType.WATER_BREATHING, BARD_HOLD_EFFECT_DURATION, 0);
    public static PotionEffect classActiveWater = new PotionEffect(PotionEffectType.WATER_BREATHING, CLASS_EXTENDED_ACTIVE_DURATION, 0);
    public static PotionEffect bardActiveWater = new PotionEffect(PotionEffectType.WATER_BREATHING, BARD_EXTENDED_ACTIVE_DURATION, 0);

    public static PotionEffect classHoldHaste = new PotionEffect(PotionEffectType.HASTE, CLASS_HOLD_EFFECT_DURATION, 0);
    public static PotionEffect bardHoldHaste = new PotionEffect(PotionEffectType.HASTE, BARD_HOLD_EFFECT_DURATION, 0);
    public static PotionEffect classActiveHaste = new PotionEffect(PotionEffectType.HASTE, CLASS_ACTIVE_EFFECT_DURATION, 1);
    public static PotionEffect bardActiveHaste = new PotionEffect(PotionEffectType.HASTE, BARD_ACTIVE_EFFECT_DURATION, 1);

    public static PotionEffect classActiveWheat = new PotionEffect(PotionEffectType.SATURATION, 5, 0);
    public static PotionEffect bardActiveWheat = new PotionEffect(PotionEffectType.SATURATION, 2, 0);

    public static PotionEffect classHoldStrength1 = new PotionEffect(PotionEffectType.STRENGTH, CLASS_HOLD_EFFECT_DURATION, 0);
    public static PotionEffect bardHoldStrength1 = new PotionEffect(PotionEffectType.STRENGTH, BARD_HOLD_EFFECT_DURATION, 0);
    public static PotionEffect classHoldStrength2 = new PotionEffect(PotionEffectType.STRENGTH, CLASS_HOLD_EFFECT_DURATION, 1);
    public static PotionEffect bardHoldStrength2 = new PotionEffect(PotionEffectType.STRENGTH, BARD_HOLD_EFFECT_DURATION, 1);
    public static PotionEffect classActiveStrength0 = new PotionEffect(PotionEffectType.STRENGTH, CLASS_ACTIVE_EFFECT_DURATION, 0);
    public static PotionEffect bardActiveStrength0 = new PotionEffect(PotionEffectType.STRENGTH, BARD_ACTIVE_EFFECT_DURATION, 0);
    public static PotionEffect classActiveStrength1 = new PotionEffect(PotionEffectType.STRENGTH, CLASS_ACTIVE_EFFECT_DURATION, 1);
    public static PotionEffect bardActiveStrength1 = new PotionEffect(PotionEffectType.STRENGTH, BARD_ACTIVE_EFFECT_DURATION, 1);
    public static PotionEffect classActiveStrength2 = new PotionEffect(PotionEffectType.STRENGTH, CLASS_ACTIVE_EFFECT_DURATION, 2);
    public static PotionEffect bardActiveStrength2 = new PotionEffect(PotionEffectType.STRENGTH, BARD_ACTIVE_EFFECT_DURATION, 2);

    public static PotionEffect classActiveResistance = new PotionEffect(PotionEffectType.RESISTANCE, CLASS_ACTIVE_EFFECT_DURATION, 0);
    public static PotionEffect bardActiveResistance = new PotionEffect(PotionEffectType.RESISTANCE, BARD_ACTIVE_EFFECT_DURATION, 0);

    public static PotionEffect classHoldHealth = new PotionEffect(PotionEffectType.HEALTH_BOOST, CLASS_ACTIVE_EFFECT_DURATION, 1);
    public static PotionEffect bardHoldHealth = new PotionEffect(PotionEffectType.HEALTH_BOOST, BARD_ACTIVE_EFFECT_DURATION, 0);

    public static PotionEffect bardPassiveEnabledWeakness = new PotionEffect(PotionEffectType.WEAKNESS, BARD_ACTIVE_EFFECT_DURATION, 0);
    public static PotionEffect bardActiveWeakness0 = new PotionEffect(PotionEffectType.WEAKNESS, BARD_ACTIVE_EFFECT_DURATION, 0);
    public static PotionEffect bardActiveWeakness1 = new PotionEffect(PotionEffectType.WEAKNESS, BARD_ACTIVE_EFFECT_DURATION, 1);
    public static PotionEffect bardPassiveEnabledSlowness = new PotionEffect(PotionEffectType.SLOWNESS, BARD_ACTIVE_EFFECT_DURATION, 0);
    public static PotionEffect bardActiveSlowness = new PotionEffect(PotionEffectType.SLOWNESS, BARD_ACTIVE_EFFECT_DURATION, 3);
    public static PotionEffect bardActiveHunger = new PotionEffect(PotionEffectType.HUNGER, BARD_ACTIVE_EFFECT_DURATION, 0);
    public static PotionEffect bardActiveFatigue = new PotionEffect(PotionEffectType.MINING_FATIGUE, BARD_ACTIVE_EFFECT_DURATION, 0);

    public static PotionEffect rogueActiveFatigue = new PotionEffect(PotionEffectType.MINING_FATIGUE, BARD_ACTIVE_EFFECT_DURATION, 1);

    public static PotionEffect archerPassiveEnabledWeakness = new PotionEffect(PotionEffectType.WEAKNESS, BARD_ACTIVE_EFFECT_DURATION, 1);
    public static PotionEffect archerPassiveEnabledSlowness = new PotionEffect(PotionEffectType.SLOWNESS, BARD_ACTIVE_EFFECT_DURATION, 1);

    public static PotionEffect bardActivePoison = new PotionEffect(PotionEffectType.POISON, BARD_ACTIVE_EFFECT_DURATION, 1);
    public static PotionEffect warriorActiveWither = new PotionEffect(PotionEffectType.WITHER, BARD_ACTIVE_EFFECT_DURATION, 0);
    public static PotionEffect warriorActiveSlowFall = new PotionEffect(PotionEffectType.SLOW_FALLING, BARD_ACTIVE_EFFECT_DURATION, 0);

    public static PotionEffect rogueActivePoison = new PotionEffect(PotionEffectType.POISON, BARD_ACTIVE_EFFECT_DURATION, 2);
    public static PotionEffect warriorPassiveEnabledPoison = new PotionEffect(PotionEffectType.POISON, BARD_ACTIVE_EFFECT_DURATION, 0);
    public static PotionEffect roguePassiveEnabledPoison = new PotionEffect(PotionEffectType.POISON, BARD_ACTIVE_EFFECT_DURATION, 1);

    public static PotionEffect rogueActiveSlowness = new PotionEffect(PotionEffectType.SLOWNESS, BARD_ACTIVE_EFFECT_DURATION, 4);
    public static PotionEffect rogueActiveWither = new PotionEffect(PotionEffectType.WITHER, BARD_ACTIVE_EFFECT_DURATION, 1);
    public static PotionEffect rogueActiveHunger = new PotionEffect(PotionEffectType.HUNGER, BARD_ACTIVE_EFFECT_DURATION, 1);
    public static PotionEffect ROGUE_ACTIVE_SLOWFALL = new PotionEffect(PotionEffectType.SLOW_FALLING, BARD_ACTIVE_EFFECT_DURATION, 1);
// TODO -> final + ALL_CAPS
    public static final List<PotionEffect> CUBECORE_TOTEM_EFFECTS = List.of(new PotionEffect(PotionEffectType.ABSORPTION, 900, 1), new PotionEffect(PotionEffectType.REGENERATION, 900, 1), new PotionEffect(PotionEffectType.FIRE_RESISTANCE, 900, 0));
    public static PotionEffect chaseClassSpeed = new PotionEffect(PotionEffectType.SPEED, BARD_ACTIVE_EFFECT_DURATION, 2);
    public static PotionEffect CLASS_PASSIVE_SPEED = new PotionEffect(PotionEffectType.SPEED, PotionEffect.INFINITE_DURATION, 0);

    public static PotionEffect MINER_PASSIVE_HASTE = new PotionEffect(PotionEffectType.HASTE, PotionEffect.INFINITE_DURATION, 0);
    public static PotionEffect MINER_PASSIVE_HASTE_UPGRADED = new PotionEffect(PotionEffectType.HASTE, PotionEffect.INFINITE_DURATION, 1);

    public static PotionEffect MINER_PASSIVE_INVIS = new PotionEffect(PotionEffectType.INVISIBILITY, 20, 0);
    public static PotionEffect MINER_PASSIVE_FRES = new PotionEffect(PotionEffectType.FIRE_RESISTANCE, 20, 0);
    public static PotionEffect MINER_PASSIVE_SATURATION = new PotionEffect(PotionEffectType.SATURATION, 20, 0);
    public static PotionEffect MINER_PASSIVE_NIGHT_VISION = new PotionEffect(PotionEffectType.NIGHT_VISION, PotionEffect.INFINITE_DURATION, 0);
}

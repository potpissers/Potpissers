package com.memeasaur.potpissersdefault.Util.Constants.Cubecore;

import com.memeasaur.potpissersdefault.Classes.CubecoreClass;
import org.bukkit.Material;
import org.bukkit.event.entity.EntityPotionEffectEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.potion.PotionType;

import java.util.*;

import static com.memeasaur.potpissersdefault.Classes.CubecoreClass.*;
import static com.memeasaur.potpissersdefault.Util.Constants.Cubecore.PotionEffects.*;
import static org.bukkit.Material.*;
import static org.bukkit.Material.TRIDENT;
import static org.bukkit.event.entity.EntityPotionEffectEvent.Cause.*;
import static org.bukkit.event.entity.EntityPotionEffectEvent.Cause.AREA_EFFECT_CLOUD;
import static org.bukkit.event.entity.EntityPotionEffectEvent.Cause.ARROW;
import static org.bukkit.potion.PotionEffectType.*;
import static org.bukkit.potion.PotionType.*;
import static org.bukkit.potion.PotionType.FIRE_RESISTANCE;
import static org.bukkit.potion.PotionType.INVISIBILITY;
import static org.bukkit.potion.PotionType.POISON;
import static org.bukkit.potion.PotionType.REGENERATION;
import static org.bukkit.potion.PotionType.SLOWNESS;
import static org.bukkit.potion.PotionType.SLOW_FALLING;
import static org.bukkit.potion.PotionType.STRENGTH;
import static org.bukkit.potion.PotionType.WATER_BREATHING;
import static org.bukkit.potion.PotionType.WEAKNESS;

public class Collections {
    public static final EnumSet<PotionType> ARROW_BUFF_EFFECTS = EnumSet.of(STRONG_HEALING, LONG_SWIFTNESS, LONG_FIRE_RESISTANCE, LONG_INVISIBILITY, LONG_STRENGTH, HEALING, INVISIBILITY, FIRE_RESISTANCE, STRONG_SWIFTNESS, STRONG_STRENGTH, STRONG_REGENERATION, LONG_REGENERATION, SWIFTNESS, REGENERATION, STRENGTH, STRONG_LEAPING, LONG_TURTLE_MASTER, STRONG_TURTLE_MASTER, TURTLE_MASTER);
    public static final EnumSet<PotionType> BARD_LINGERING_DEBUFF_EFFECTS = EnumSet.of(SLOWNESS, WEAKNESS, LONG_WEAKNESS, LONG_SLOWNESS, STRONG_SLOWNESS);
    public static final EnumSet<PotionType> BARD_LINGERING_BUFF_EFFECTS = EnumSet.of(HEALING, STRONG_HEALING, REGENERATION, STRONG_REGENERATION, LONG_REGENERATION, FIRE_RESISTANCE, LONG_FIRE_RESISTANCE, SWIFTNESS, LONG_SWIFTNESS, STRONG_SWIFTNESS);
    public static final Set<PotionEffectType> POTION_EFFECT_LISTENER_EFFECTS = Set.of(PotionEffectType.STRENGTH, PotionEffectType.FIRE_RESISTANCE, PotionEffectType.SLOW_FALLING, PotionEffectType.INVISIBILITY, PotionEffectType.REGENERATION);
    public static final Set<PotionEffectType> DEBUFF_EFFECT_TYPES = Set.of(PotionEffectType.POISON, PotionEffectType.SLOWNESS, PotionEffectType.WEAKNESS, PotionEffectType.SLOW_FALLING);
    public final static Set<PotionType> STRONG_ARROW_BUFFS = Set.of(STRONG_HEALING, LONG_INVISIBILITY, LONG_FIRE_RESISTANCE, LONG_WATER_BREATHING, LONG_TURTLE_MASTER, STRONG_TURTLE_MASTER);
    public final static Set<PotionType> STRONG_ARROW_DEBUFFS = Set.of(STRONG_HARMING, LONG_POISON, LONG_SLOWNESS, LONG_WEAKNESS, LONG_TURTLE_MASTER, STRONG_TURTLE_MASTER);
    public final static Set<PotionType> WEAK_ARROW_BUFFS = Set.of(HEALING, LONG_REGENERATION, FIRE_RESISTANCE, INVISIBILITY, WATER_BREATHING, TURTLE_MASTER);
    public final static Set<PotionType> WEAK_ARROW_DEBUFFS = Set.of(HARMING, POISON, SLOWNESS, WEAKNESS, STRONG_POISON, STRONG_SLOWNESS, TURTLE_MASTER);
    public final static Set<PotionType> TRASH_ARROWS = Set.of(LEAPING, SWIFTNESS, REGENERATION, SLOW_FALLING, STRONG_REGENERATION, STRONG_SWIFTNESS, STRONG_LEAPING);
    public static final EnumSet<CubecoreClass> CHASE_CLASSES = EnumSet.of(ARCHER, ROGUE, CUBECORE_ROGUE, CUBECORE_ARCHER);
    public static final EnumSet<CubecoreClass> OFFENSIVE_CHASE_CLASSES = EnumSet.of(ROGUE, CUBECORE_ROGUE, CUBECORE_ARCHER);
    public static final EnumSet<CubecoreClass> DEBUFF_ARROW_CLASSES = EnumSet.of(ROGUE, CUBECORE_ROGUE, CUBECORE_ARCHER, WARRIOR);
    public static final EnumSet<CubecoreClass> BUFF_ARROW_CLASSES = EnumSet.of(ARCHER, BARD);
    public static final EnumSet<Material> WEAPONS = EnumSet.of(WOODEN_SWORD, GOLDEN_SWORD, STONE_SWORD, IRON_SWORD, DIAMOND_SWORD, NETHERITE_SWORD, GOLDEN_AXE, WOODEN_AXE, STONE_AXE, IRON_AXE, DIAMOND_AXE, NETHERITE_AXE, TRIDENT, MACE);
    public static final List<PotionEffect> REVERTED_OPPLE_EFFECTS = List.of(new PotionEffect(ABSORPTION, 2400, 3), new PotionEffect(PotionEffectType.REGENERATION, 600, 4), new PotionEffect(PotionEffectType.FIRE_RESISTANCE, 6000, 0), new PotionEffect(RESISTANCE, 6000, 0));
    public static final List<PotionEffect> REVERTED_TOTEM_EFFECTS = List.of(new PotionEffect(PotionEffectType.RESISTANCE, 0, 1000));

    public static final EnumSet<Material> NETHERITE_ITEMS = EnumSet.of(NETHERITE_HELMET, NETHERITE_CHESTPLATE, NETHERITE_LEGGINGS, NETHERITE_BOOTS, NETHERITE_SWORD, NETHERITE_PICKAXE, NETHERITE_AXE, NETHERITE_SHOVEL, NETHERITE_HOE);

    public static final Set<PotionEffect> COMPOUNDING_CLASS_EFFECTS = Set.of(classActiveJump, classActiveMembrane, bardActiveMembrane, bardActiveJump);
}

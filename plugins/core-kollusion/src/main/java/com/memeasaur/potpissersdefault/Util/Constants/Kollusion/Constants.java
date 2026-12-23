package com.memeasaur.potpissersdefault.Util.Constants.Kollusion;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.data.BlockData;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.EntityType;
import org.bukkit.event.entity.EntityExhaustionEvent;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.potion.PotionType;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import static com.memeasaur.potpissersdefault.Util.CubecoreSwords.Constants.LEGENDARY_SWORD_AGNIS_RAGE;
import static com.memeasaur.potpissersdefault.Util.Item.Methods.*;
import static com.memeasaur.potpissersdefault.mode.ModeConstants.KNOCKBACK_CD;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Constants1.RANDOM;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.persistence.PersistentDataType;
import static com.memeasaur.potpissersdefault.Util.Claim.Constants.SHULKER_BOXES;
import static org.bukkit.potion.PotionEffectType.*;
import static com.memeasaur.potpissersdefault.Util.Kollusion.Methods.*;



public class Constants {
    public static final NamespacedKey KEY_KOLLUSION_SMALL_BAG = new NamespacedKey("smallbag", "smallbag");
    public static final NamespacedKey KEY_PLAYER_ZOMBIE_DAMAGE = new NamespacedKey("playerzombiedamage", "playerzombiedamage");
    public static final NamespacedKey KEY_KOLLUSION_BOTTLE = new NamespacedKey("kollusionbottle", "kollusionbottle");
    public static final NamespacedKey KEY_KOLLUSION_GIANT = new NamespacedKey("kollusiongiant", "kollusiongiant");
    public static final NamespacedKey KEY_KOLLUSION_ANIMAL = new NamespacedKey("kollusionanimal", "kollusionanimal");
    public static final String KOLLUSION_BOTTLE_MEDIUM = "Bottle (medium)";
    public static final String KOLLUSION_BOTTLE_LARGE = "Bottle (large)";

    public static final BlockData REDSTONE_BLOCK_DATA = Bukkit.createBlockData(Material.REDSTONE_BLOCK);
    public static final BlockData END_STONE_BLOCK_DATA = Bukkit.createBlockData(Material.END_STONE);

    public static final int SPEED_POT_CD = 1800;
    public static final int GRENADE_CD = KNOCKBACK_CD; // TODO make harming Cd meme
    public static final int GRENADE_CD_TICKS = GRENADE_CD * 20;
    public static final int KNOCKBACK_BUFFER = 4;

    public static double DEFAULT_ZOMBIE_MOVEMENT_ATTRIBUTE = 0;

    public static final EnumSet<PotionType> HYDRATING_POTION_TYPES = EnumSet.of(PotionType.WATER, PotionType.AWKWARD, PotionType.MUNDANE, PotionType.THICK);
    public static final EnumSet<PotionType> KOLLUSION_DRINKABLE_COOLDOWN_POTION_TYPES = EnumSet.of(PotionType.SWIFTNESS, PotionType.LONG_SWIFTNESS, PotionType.STRONG_SWIFTNESS, PotionType.STRENGTH, PotionType.LONG_STRENGTH, PotionType.STRONG_STRENGTH, PotionType.REGENERATION, PotionType.STRONG_REGENERATION, PotionType.LONG_FIRE_RESISTANCE, PotionType.LONG_REGENERATION, PotionType.LONG_WATER_BREATHING, PotionType.TURTLE_MASTER, PotionType.LONG_TURTLE_MASTER, PotionType.STRONG_TURTLE_MASTER, PotionType.SLOW_FALLING, PotionType.LONG_SLOW_FALLING, PotionType.INVISIBILITY, PotionType.LONG_INVISIBILITY);

    public static final EnumSet<EntityType> KOLLUSION_PASSIVE_MOBS = EnumSet.of(EntityType.COW, EntityType.CHICKEN, EntityType.PIG, EntityType.HORSE, EntityType.DONKEY, EntityType.ARMADILLO, EntityType.BAT, EntityType.COD, EntityType.SALMON, EntityType.RABBIT, EntityType.PUFFERFISH, EntityType.PARROT, EntityType.MOOSHROOM, EntityType.SHEEP, EntityType.SKELETON_HORSE, EntityType.STRIDER, EntityType.TROPICAL_FISH, EntityType.ZOMBIE_HORSE, EntityType.WOLF, EntityType.DOLPHIN);
    public static final EnumSet<EntityType> KOLLUSION_ALLOWED_MOBS = EnumSet.of(EntityType.ZOMBIE, EntityType.ZOMBIE_VILLAGER, EntityType.ZOMBIFIED_PIGLIN, EntityType.SPIDER, EntityType.SKELETON, EntityType.PHANTOM, EntityType.HUSK, EntityType.DROWNED);

    public static final List<Supplier<ItemStack>> KOLLUSION_SPAWN_KIT = List.of(
            () -> RANDOM.nextBoolean()
                    ? getEnchantedDamageableItemStack(Material.GOLDEN_SWORD, Map.of(Enchantment.VANISHING_CURSE, 1, Enchantment.SMITE, RANDOM.nextInt(2), Enchantment.UNBREAKING, RANDOM.nextInt(2)), 0)
                    : getEnchantedDamageableItemStack(Material.WOODEN_SWORD, Map.of(Enchantment.VANISHING_CURSE, 1, Enchantment.SMITE, RANDOM.nextInt(2)), 0),
            () -> getEnchantedDamageableItemStack(Material.PAPER, Map.of(Enchantment.VANISHING_CURSE, 1), 0),
            () -> new ItemStack(getPotion(Material.POTION, PotionType.WATER)) // :) not interested
    );

    public static final EnumSet<EntityExhaustionEvent.ExhaustionReason> KOLLUSION_EXHAUSTION_NOISE_EXEMPT_REASONS = EnumSet.of(EntityExhaustionEvent.ExhaustionReason.HUNGER_EFFECT, EntityExhaustionEvent.ExhaustionReason.REGEN);
    public static final EnumSet<Material> KOLLUSION_FREE_BREWING_MATERIALS = EnumSet.of(Material.GUNPOWDER, Material.GLOWSTONE_DUST);
    public static final EnumSet<InventoryAction> KOLLUSION_BREWING_REASONS = EnumSet.of(InventoryAction.PLACE_ALL, InventoryAction.PLACE_ONE, InventoryAction.PLACE_SOME, InventoryAction.SWAP_WITH_CURSOR);
    public static final EnumSet<Material> KOLLUSION_WATER_SOURCES = EnumSet.of(Material.WATER, Material.WATER_CAULDRON);
    public static final EnumSet<Material> KOLLUSION_HOE_GROWING_BLOCKS = EnumSet.of(Material.MELON, Material.PUMPKIN, Material.RED_MUSHROOM, Material.BROWN_MUSHROOM, Material.NETHER_WART);
    public static final EnumSet<Material> KOLLUSION_HOE_NON_GROWING_BLOCKS = EnumSet.of(Material.WHEAT, Material.POTATO, Material.CARROTS, Material.BEETROOTS);

    public static final List<Map.Entry<ItemStack, Double>> PALACE_LOOT_MAP = List.of(
            Map.entry(getEnchantedDamageableItemStack(Material.NETHERITE_SWORD, Map.of(Enchantment.KNOCKBACK, 1), 2 + RANDOM.nextInt(2)), 1.0),
            Map.entry(getEnchantedDamageableItemStack(Material.BOW, Map.of(Enchantment.POWER, 3, Enchantment.KNOCKBACK, 1, Enchantment.INFINITY, 1), 2 + RANDOM.nextInt(2)), 1.0),
            Map.entry(getEnchantedDamageableItemStack(Material.BOW, Map.of(Enchantment.FLAME, 1), 2 + RANDOM.nextInt(2)), 1.0),
            Map.entry(getEnchantedDamageableItemStack(Material.GOLDEN_SWORD, Map.of(Enchantment.FIRE_ASPECT, 1), 2 + RANDOM.nextInt(2)), 1.0),
            Map.entry(doEventSword(Material.DIAMOND_SWORD, Component.text("Agni's (autistic) Rage)").decoration(TextDecoration.ITALIC, false), null, LEGENDARY_SWORD_AGNIS_RAGE), 1.0)
//            Map.entry(doEventSword(Material.DIAMOND_SWORD, Component.text(SWORD_PHANTOM_BLADE).decoration(TextDecoration.ITALIC, false), null, SWORD_PHANTOM_BLADE), 1.0)
    );

    public static final List<Map.Entry<Supplier<ItemStack>, Double>> GIANT_LOOT_MAP = List.of(
            Map.entry(() -> getEnchantedDamageableItemStack(Material.DIAMOND_SWORD, Map.of(Enchantment.SMITE, RANDOM.nextInt(2), Enchantment.KNOCKBACK, RANDOM.nextInt(2)), 8 + RANDOM.nextInt(9))
                    , 1.0),
            // TODO -> shelmet
            Map.entry(() -> getEnchantedDamageableItemStack(Material.TURTLE_HELMET, Map.of(Enchantment.AQUA_AFFINITY, RANDOM.nextInt(2), Enchantment.RESPIRATION, RANDOM.nextInt(4)), 2 + RANDOM.nextInt(2))
                    , 1.0 / 6), // this, mace, trident share likelihood
            Map.entry(() -> getEnchantedDamageableItemStack(Material.MACE, Map.of(Enchantment.WIND_BURST, RANDOM.nextInt(4)), 2 + RANDOM.nextInt(2))
                    , 1.0 / 6),
            Map.entry(() -> getEnchantedDamageableItemStack(Material.TRIDENT, Map.of(Enchantment.CHANNELING, 1, Enchantment.LOYALTY, RANDOM.nextInt(4)), 2 + RANDOM.nextInt(2))
                    , 1.0 / 12), // two tridents
            Map.entry(() -> getEnchantedDamageableItemStack(Material.TRIDENT, Map.of(Enchantment.RIPTIDE, RANDOM.nextInt(4)), 2 + RANDOM.nextInt(2))
                    , 1.0 / 12),
            Map.entry(() -> getEnchantedDamageableItemStack(Material.BOW, Map.of(Enchantment.POWER, 2, Enchantment.INFINITY, 1), 3 + RANDOM.nextInt(4))
                    , 1.0 / 3),
            Map.entry(() -> getEnchantedDamageableItemStack(Material.BOW, Map.of(Enchantment.POWER, 1, Enchantment.INFINITY, 1), 2 + RANDOM.nextInt(3))
                    , 1.0 / 3),
            Map.entry(() -> getEnchantedDamageableItemStack(Material.BOW, Map.of(Enchantment.INFINITY, 1), 1 + RANDOM.nextInt(2))
                    , 1.0 / 3),
            Map.entry(() -> new ItemStack(Material.GOLDEN_CARROT)
                    , 1.0),
            Map.entry(() -> new ItemStack(Material.GOLDEN_APPLE)
                    , 1.0),
            Map.entry(() -> new ItemStack(Material.BLAZE_POWDER)
                    , 1.0 / 10),
            Map.entry(() -> new ItemStack(Material.REDSTONE)
                    , 1.0 / 10),
            Map.entry(() -> new ItemStack(Material.YELLOW_DYE)
                    , 1.0 / 10),
            Map.entry(() -> getEnchantedDamageableItemStack(Material.ELYTRA, Map.of(Enchantment.PROTECTION, RANDOM.nextInt(2), Enchantment.FIRE_PROTECTION, RANDOM.nextInt(2)), 21 + RANDOM.nextInt(22)) // ?
                    , 1.0 / 10),
            Map.entry(() -> getEnchantedDamageableItemStack(Material.FLINT_AND_STEEL, null, 8 + RANDOM.nextInt(8))
                    , 1.0 / 10)

    );

    public static final List<Map.Entry<Supplier<ItemStack>, Double>> CIV_COMMON_MAP = List.of(
            Map.entry(() -> getEnchantedDamageableItemStack(Material.GOLDEN_SWORD, Map.of(Enchantment.SMITE, RANDOM.nextInt(2)), 2 + RANDOM.nextInt(2))
                    , 1.0 / 4),
            Map.entry(() -> new ItemStack(Material.PAPER)
                    , 1.0),
            Map.entry(() -> getKollusionGlassBottle(Material.GLASS_BOTTLE, KOLLUSION_BOTTLE_MEDIUM)
                    , 1.0 / 2),
            Map.entry(() -> getKollusionGlassBottle(Material.POTION, KOLLUSION_BOTTLE_MEDIUM)
                    , 1.0 / 2),
            Map.entry(() -> new ItemStack(Material.LIME_DYE)
                    , 1.0 / 2),
            Map.entry(() -> new ItemStack(Material.MILK_BUCKET)
                    , 1.0 / 2),
            Map.entry(() -> new ItemStack(Material.SHEARS)
                    , 1.0),
            Map.entry(() -> new ItemStack(Material.EGG)
                    , 1.0 / 2),
            Map.entry(() -> new ItemStack(Material.SNOWBALL)
                    , 1.0 / 2),
            Map.entry(() -> new ItemStack(Material.NETHER_WART)
                    , 1.0 / 4),
            Map.entry(Constants::getKollusionSmallBag
                    , 1.0 / 4)
    );

    public static final List<Map.Entry<ItemStack, Double>> CIV_UNCOMMON_MAP = List.of(
            Map.entry(new ItemStack(Material.PAPER)
                    , 1.0),
            Map.entry(getKollusionGlassBottle(Material.GLASS_BOTTLE, KOLLUSION_BOTTLE_LARGE), 1.0 / 2),
            Map.entry(getKollusionGlassBottle(Material.POTION, KOLLUSION_BOTTLE_LARGE), 1.0 / 2),
            Map.entry(new ItemStack(Material.LIME_DYE)
                    , 1.0 / 2),
            Map.entry(new ItemStack(Material.MILK_BUCKET)
                    , 1.0 / 2),
            Map.entry(new ItemStack(Material.SHEARS)
                    , 1.0),
            Map.entry(new ItemStack(Material.EGG, 2)
                    , 1.0 / 2),
            Map.entry(new ItemStack(Material.SNOWBALL, 2)
                    , 1.0 / 2),
            Map.entry(new ItemStack(Material.NETHER_WART , 2)
                    , 1.0 / 7),
            Map.entry(getKollusionSmallBag()
                    , 1.0 / 4),

            Map.entry(new ItemStack(Material.ORANGE_DYE)
                    , 1.0 / 2),
            Map.entry(new ItemStack(Material.PUFFERFISH)
                    , 1.0 / 7),
            Map.entry(new ItemStack(Material.BLAZE_POWDER)
                    , 1.0 / 7),
            Map.entry(new ItemStack(Material.PHANTOM_MEMBRANE)
                    , 1.0 / 7)
    );

    public static final List<Map.Entry<Supplier<ItemStack>, Double>> TOOL_COMMON_MAP = List.of(
            Map.entry(() -> getEnchantedDamageableItemStack(Material.WOODEN_AXE, Map.of(Enchantment.SMITE, RANDOM.nextInt(2)), 2 + RANDOM.nextInt(2))
                    , 1.0),
            Map.entry(() -> new ItemStack(Material.FISHING_ROD)
                    , 1.0),
            Map.entry(() -> new ItemStack(Material.WOODEN_SHOVEL)
                    , 1.0),
            Map.entry(() -> new ItemStack(Material.WOODEN_HOE)
                    , 1.0),
            Map.entry(() -> new ItemStack(Material.COBWEB)
                    , 1.0 / 2),
            Map.entry(() -> new ItemStack(Material.OAK_BUTTON)
                    , 1.0 / 4),
            Map.entry(() -> new ItemStack(Material.SHULKER_BOX)
                    , 1.0 / 4)
//            Map.entry(new ItemStack(Material.CRAFTING_TABLE), 1.0),
//            Map.entry(new ItemStack(Material.CAMPFIRE), 1.0),
//            Map.entry(new ItemStack(Material.FURNACE), 1.0),
//            Map.entry(new ItemStack(Material.BREWING_STAND), 1.0),
//            Map.entry(new ItemStack(Material.CHEST), 1.0),
//            Map.entry(new ItemStack(Material.OAK_DOOR), 1.0),
//            Map.entry(new ItemStack(Material.LEAD), 1.0),
//            Map.entry(new ItemStack(Material.SADDLE), 1.0)
    );

    public static final List<Map.Entry<Supplier<ItemStack>, Double>> POT_COMMON_MAP = List.of(
            Map.entry(() -> getPotion(Material.POTION, PotionType.HEALING)
                    , 1.0),
            Map.entry(() -> getPotion(Material.SPLASH_POTION, PotionType.HEALING)
                    , 1.0 / 2),
            Map.entry(() -> getPotion(Material.LINGERING_POTION, PotionType.HEALING)
                    , 1.0 / 2),
            Map.entry(() -> new ItemStack(Material.GUNPOWDER, 1)
                    , 1.0 / 6), // 1x potion * 3x potions per gp * 2 rare
//            Map.entry(() -> new ItemStack(Material.GLOWSTONE_DUST, 1), 1.0 / 36), // 18 == max * 2 rare
            Map.entry(() -> new ItemStack(Material.RAW_GOLD_BLOCK)
                    , 1.0 / 36), // 6x potions * 2x crapples == drink 2 * 2x rare OR 18 == max x2 rare
            Map.entry(() -> getTippedArrow(1 + RANDOM.nextInt(2), PotionType.HEALING)
                    , 1.0 / 108), // 6x potions * 3x arrows *2 rare
            Map.entry(() -> getTippedArrow(1 + RANDOM.nextInt(2), PotionType.REGENERATION)
                    , 1.0 / 108),
            Map.entry(() -> getTippedArrow(1 + RANDOM.nextInt(2), PotionType.STRONG_REGENERATION)
                    , 1.0 / 108)
    );

    public static final List<Map.Entry<Supplier<ItemStack>, Double>> POT_UNCOMMON_MAP = List.of(
            Map.entry(() -> getPotion(Material.POTION, PotionType.STRONG_HEALING), 1.0),
            Map.entry(() -> getPotion(Material.SPLASH_POTION, PotionType.HEALING), 1.0),
            Map.entry(() -> getPotion(Material.LINGERING_POTION, PotionType.STRONG_HEALING), 1.0),
            Map.entry(() -> new ItemStack(Material.GUNPOWDER, 1), 1.0 / 12), // 2 potion * 3x potions per gp * 2 rare
            Map.entry(() -> new ItemStack(Material.GLOWSTONE_DUST, 1), 1.0 / 3), // .5 potions * 3x potions per gp * 2 rare
            Map.entry(() -> new ItemStack(Material.RAW_GOLD_BLOCK), 1.0 / 15), // 5x potions * 2x rare
            Map.entry(() -> new ItemStack(Material.GOLDEN_APPLE), 1.0 / 25), // 5x potions * 2x rare
            Map.entry(() -> getTippedArrow(3 + RANDOM.nextInt(2), PotionType.HEALING), 1.0 / 75), // 3x potion * 3x arrows *2 rare
            Map.entry(() -> getTippedArrow(3 + RANDOM.nextInt(2), PotionType.REGENERATION), 1.0 / 75),
            Map.entry(() -> getTippedArrow(3 + RANDOM.nextInt(2), PotionType.STRONG_REGENERATION), 1.0 / 75)
    );

    public static final List<Map.Entry<Supplier<ItemStack>, Double>> POT_RARE_MAP = List.of(
            Map.entry(() -> getPotion(Material.POTION, PotionType.STRONG_HEALING), 1.0),
            Map.entry(() -> getPotion(Material.SPLASH_POTION, PotionType.STRONG_HEALING), 1.0),
            Map.entry(() -> getPotion(Material.LINGERING_POTION, PotionType.STRONG_HEALING), 1.0),
            Map.entry(() -> new ItemStack(Material.GUNPOWDER, 1), 1.0 / 3), // 1 potion * 3x potions per gp
            Map.entry(() -> new ItemStack(Material.GLOWSTONE_DUST, 1), 1.0 / 1.5), // .5 potion * 3x potions per gp
            Map.entry(() -> new ItemStack(Material.GOLDEN_APPLE), 1.0 / 6), // 3x potions * 2 gold block split
            Map.entry(() -> new ItemStack(Material.GOLD_BLOCK), 1.0 / 6), //
            Map.entry(() -> getTippedArrow(5 + RANDOM.nextInt(2), PotionType.STRONG_HEALING), 1.0 / 24), // 3x potions * 2x arrows
            Map.entry(() -> getTippedArrow(5 + RANDOM.nextInt(2), PotionType.LONG_REGENERATION), 1.0 / 24)
    );

    public static final List<Map.Entry<Supplier<ItemStack>, Double>> POT_EPIC_MAP = List.of(
            Map.entry(() -> getPotion(Material.POTION, PotionType.STRONG_HEALING), 1.0 / 2),
            Map.entry(() -> getPotion(Material.SPLASH_POTION, PotionType.STRONG_HEALING), 1.0),
            Map.entry(() -> getPotion(Material.LINGERING_POTION, PotionType.STRONG_HEALING), 1.0 / 2),
            Map.entry(() -> new ItemStack(Material.GUNPOWDER, 1), 1.0 / 6), // 2 potion * 3 per gp
            Map.entry(() -> new ItemStack(Material.GLOWSTONE, 1), 1.0 / 24), // mirrors common's glowstone
            Map.entry(() -> new ItemStack(Material.GOLDEN_APPLE), 1.0 / 12), // 6x potions * 2 gold block split
            Map.entry(() -> new ItemStack(Material.GOLD_BLOCK), 1.0 / 12),
            Map.entry(() -> getTippedArrow(7 + RANDOM.nextInt(2), PotionType.STRONG_HEALING), 1.0 / 48), // 6x potions * 2x arrows *2 rare
            Map.entry(() -> getTippedArrow(7 + RANDOM.nextInt(2), PotionType.LONG_REGENERATION), 1.0 / 48),
            Map.entry(() -> getPotion(Material.POTION, PotionType.REGENERATION), 1.0 / 48), // 12x == highest * 2 rare
            Map.entry(() -> getPotion(Material.POTION, PotionType.FIRE_RESISTANCE), 1.0 / 24),
            Map.entry(() -> new ItemStack(Material.PINK_DYE), 1.0 / 24),
            Map.entry(() -> new ItemStack(Material.RED_DYE), 1.0 / 24)
    );

    public static final List<Map.Entry<Supplier<ItemStack>, Double>> MIL_COMMON_MAP = List.of(
            Map.entry(() -> getEnchantedDamageableItemStack(Material.GOLDEN_SWORD, Map.of(Enchantment.SMITE, RANDOM.nextInt(3)), 2 + RANDOM.nextInt(2))
                    , 1.0),

            Map.entry(() -> getEnchantedDamageableItemStack(Material.WOODEN_SWORD, Map.of(Enchantment.SMITE, RANDOM.nextInt(2)), 2 + RANDOM.nextInt(4))
                    , 1.0), // 2 swords
            Map.entry(() -> getEnchantedDamageableItemStack(Material.LEATHER_HELMET, null, 2 + RANDOM.nextInt(4))
                    , 1.0),
            Map.entry(() -> getEnchantedDamageableItemStack(Material.LEATHER_CHESTPLATE, Map.of(Enchantment.FIRE_PROTECTION, RANDOM.nextInt(2)), 2 + RANDOM.nextInt(4))
                    , 1.0), // make these only spawn with highest dura and have chance reflect that
            Map.entry(() -> getEnchantedDamageableItemStack(Material.LEATHER_LEGGINGS, null, 2 + RANDOM.nextInt(4))
                    , 1.0),
            Map.entry(() -> getEnchantedDamageableItemStack(Material.LEATHER_BOOTS, Map.of(Enchantment.FEATHER_FALLING, RANDOM.nextInt(2)), 2 + RANDOM.nextInt(4))
                    , 1.0),

            Map.entry(() -> getEnchantedDamageableItemStack(Material.BOW, null, 2 + RANDOM.nextInt(4))
                    , 1.0 / 2),
            Map.entry(() -> getEnchantedDamageableItemStack(Material.CROSSBOW, Map.of(Enchantment.PIERCING, RANDOM.nextInt(2)), 2 + RANDOM.nextInt(4))
                    , 1.0 / 2),
            Map.entry(() -> new ItemStack(Material.ARROW, 1 + RANDOM.nextInt(4))
                    , 1.0 / 2),
            Map.entry(() -> new ItemStack(Material.SPECTRAL_ARROW,1 + RANDOM.nextInt(4))
                    , 1.0 / 2),

            Map.entry(() -> new ItemStack(Material.FIRE_CHARGE)
                    , 1.0 / 5),
            Map.entry(() -> getTippedArrow(1 + RANDOM.nextInt(2), PotionType.SWIFTNESS)
                    , 1.0 / 20),
            Map.entry(() -> getPotion(Material.POTION, PotionType.LEAPING)
                    , 1.0 / 40),
            Map.entry(() -> getPotion(Material.POTION, PotionType.LONG_LEAPING)
                    , 1.0 / 40),
            Map.entry(() -> new ItemStack(Material.LIGHT_BLUE_DYE)
                    , 1.0 / 10),

            Map.entry(() -> getGrapple(Material.FISHING_ROD.getMaxDurability() - (Material.FISHING_ROD.getMaxDurability() / (16 + RANDOM.nextInt(17))))
                    , 1.0 / 2),
            Map.entry(() -> new ItemStack(Material.SHIELD)
                    , 1.0 / 40)
    );

    public static final List<Map.Entry<Supplier<ItemStack>, Double>> MIL_UNCOMMON_MAP = List.of(
            Map.entry(() -> getEnchantedDamageableItemStack(Material.WOODEN_SWORD, Map.of(Enchantment.SMITE, RANDOM.nextInt(3)), 2 + RANDOM.nextInt(3)), 1.0),
            Map.entry(() -> getEnchantedDamageableItemStack(Material.LEATHER_HELMET, Map.of(Enchantment.RESPIRATION, RANDOM.nextInt(3)), 2 + RANDOM.nextInt(3)), 1.0 / 2),
            Map.entry(() -> getEnchantedDamageableItemStack(Material.LEATHER_CHESTPLATE, Map.of(Enchantment.FIRE_PROTECTION, RANDOM.nextInt(4)), 2 + RANDOM.nextInt(3)), 1.0 / 2), // make these only spawn with highest dura and have chance reflect that
            Map.entry(() -> getEnchantedDamageableItemStack(Material.LEATHER_LEGGINGS, Map.of(Enchantment.SWIFT_SNEAK, RANDOM.nextInt(3), Enchantment.DEPTH_STRIDER, RANDOM.nextInt(3)), 2 + RANDOM.nextInt(3)), 1.0 / 2),
            Map.entry(() -> getEnchantedDamageableItemStack(Material.LEATHER_BOOTS, Map.of(Enchantment.FEATHER_FALLING, RANDOM.nextInt(4)), 2 + RANDOM.nextInt(3)), 1.0 / 2),

            Map.entry(() -> getEnchantedDamageableItemStack(Material.STONE_SWORD, Map.of(Enchantment.SMITE, RANDOM.nextInt(2)), 2 + RANDOM.nextInt(4)), 1.0),
            Map.entry(() -> getEnchantedDamageableItemStack(Material.CHAINMAIL_HELMET, Map.of(Enchantment.RESPIRATION, RANDOM.nextInt(2)), 2 + RANDOM.nextInt(4)), 1.0 / 2),
            Map.entry(() -> getEnchantedDamageableItemStack(Material.CHAINMAIL_CHESTPLATE, Map.of(Enchantment.FIRE_PROTECTION, RANDOM.nextInt(3)), 2 + RANDOM.nextInt(4)), 1.0 / 2), // make these only spawn with highest dura and have chance reflect that
            Map.entry(() -> getEnchantedDamageableItemStack(Material.CHAINMAIL_LEGGINGS, Map.of(Enchantment.SWIFT_SNEAK, RANDOM.nextInt(2), Enchantment.DEPTH_STRIDER, RANDOM.nextInt(2)), 2 + RANDOM.nextInt(4)), 1.0 / 2),
            Map.entry(() -> getEnchantedDamageableItemStack(Material.CHAINMAIL_BOOTS, Map.of(Enchantment.FEATHER_FALLING, RANDOM.nextInt(3)), 2 + RANDOM.nextInt(4)), 1.0 / 2),

            Map.entry(() -> getEnchantedDamageableItemStack(Material.BOW, null, 2 + RANDOM.nextInt(4)), 1.0 / 2),
            Map.entry(() -> getEnchantedDamageableItemStack(Material.CROSSBOW, Map.of(Enchantment.PIERCING, RANDOM.nextInt(3), Enchantment.QUICK_CHARGE, RANDOM.nextInt(2)), 2 + RANDOM.nextInt(4)), 1.0 / 2),
            Map.entry(() -> new ItemStack(Material.ARROW, 5 + RANDOM.nextInt(4)), 1.0 / 2),
            Map.entry(() -> new ItemStack(Material.SPECTRAL_ARROW,5 + RANDOM.nextInt(4)), 1.0 / 2),

            Map.entry(() -> new ItemStack(Material.FIRE_CHARGE, 1 + RANDOM.nextInt(2)), 1.0 / 5),
            Map.entry(() -> getTippedArrow(3 + RANDOM.nextInt(2), PotionType.SWIFTNESS), 1.0 / 20),
            Map.entry(() -> getPotion(Material.POTION, PotionType.LEAPING), 1.0 / 40),
            Map.entry(() -> getPotion(Material.POTION, PotionType.LONG_LEAPING), 1.0 / 40),
            Map.entry(() -> new ItemStack(Material.LIGHT_BLUE_DYE), 1.0 / 10),

            Map.entry(() -> getGrapple(Material.FISHING_ROD.getMaxDurability() - (Material.FISHING_ROD.getMaxDurability() / (8 + RANDOM.nextInt(9)))), 1.0 / 2),
            Map.entry(() -> new ItemStack(Material.SHIELD), 1.0 / 4),
            Map.entry(() -> new ItemStack(Material.SUGAR), 1.0),
            Map.entry(() -> new ItemStack(Material.ENDER_PEARL), 1.0 / 4)
    );

    public static final List<Map.Entry<Supplier<ItemStack>, Double>> MIL_RARE_MAP = List.of(
            Map.entry(() -> getEnchantedDamageableItemStack(Material.STONE_SWORD, Map.of(Enchantment.SMITE, 1 + RANDOM.nextInt(2), Enchantment.KNOCKBACK, RANDOM.nextInt(2)), 2 + RANDOM.nextInt(4)), 1.0 / 2),
            Map.entry(() -> getEnchantedDamageableItemStack(Material.CHAINMAIL_HELMET, Map.of(Enchantment.RESPIRATION, RANDOM.nextInt(4)), 2 + RANDOM.nextInt(4)), 1.0 / 2),
            Map.entry(() -> getEnchantedDamageableItemStack(Material.CHAINMAIL_CHESTPLATE, Map.of(Enchantment.FIRE_PROTECTION, RANDOM.nextInt(5)), 2 + RANDOM.nextInt(4)), 1.0 / 2), // make these only spawn with highest dura and have chance reflect that
            Map.entry(() -> getEnchantedDamageableItemStack(Material.CHAINMAIL_LEGGINGS, Map.of(Enchantment.SWIFT_SNEAK, RANDOM.nextInt(4), Enchantment.DEPTH_STRIDER, RANDOM.nextInt(4)), 2 + RANDOM.nextInt(4)), 1.0 / 2),
            Map.entry(() -> getEnchantedDamageableItemStack(Material.CHAINMAIL_BOOTS, Map.of(Enchantment.FEATHER_FALLING, RANDOM.nextInt(5)), 2 + RANDOM.nextInt(4)), 1.0 / 2),

            Map.entry(() -> getEnchantedDamageableItemStack(Material.IRON_SWORD, Map.of(Enchantment.SMITE, RANDOM.nextInt(2)), 2 + RANDOM.nextInt(4)), 1.0),
            Map.entry(() -> getEnchantedDamageableItemStack(Material.IRON_HELMET, Map.of(Enchantment.RESPIRATION, RANDOM.nextInt(3)), 2 + RANDOM.nextInt(4)), 1.0 / 2),
            Map.entry(() -> getEnchantedDamageableItemStack(Material.IRON_CHESTPLATE, Map.of(Enchantment.FIRE_PROTECTION, RANDOM.nextInt(4)), 2 + RANDOM.nextInt(4)), 1.0 / 2), // make these only spawn with highest dura and have chance reflect that
            Map.entry(() -> getEnchantedDamageableItemStack(Material.IRON_LEGGINGS, Map.of(Enchantment.SWIFT_SNEAK, RANDOM.nextInt(3), Enchantment.DEPTH_STRIDER, RANDOM.nextInt(3)), 2 + RANDOM.nextInt(4)), 1.0 / 2),
            Map.entry(() -> getEnchantedDamageableItemStack(Material.IRON_BOOTS, Map.of(Enchantment.FEATHER_FALLING, RANDOM.nextInt(4)), 2 + RANDOM.nextInt(4)), 1.0 / 2),

            Map.entry(() -> getEnchantedDamageableItemStack(Material.BOW, Map.of(Enchantment.POWER, RANDOM.nextInt(2)), 2 + RANDOM.nextInt(4)), 1.0 / 2),
            Map.entry(() -> getEnchantedDamageableItemStack(Material.CROSSBOW, Map.of(Enchantment.PIERCING, RANDOM.nextInt(4), Enchantment.QUICK_CHARGE, RANDOM.nextInt(3)), 2 + RANDOM.nextInt(4)), 1.0 / 2),
            Map.entry(() -> new ItemStack(Material.ARROW, 11 + RANDOM.nextInt(4)), 1.0 / 2),
            Map.entry(() -> new ItemStack(Material.SPECTRAL_ARROW, 11 + RANDOM.nextInt(4)), 1.0 / 2),

            Map.entry(() -> new ItemStack(Material.FIRE_CHARGE, 2 + RANDOM.nextInt(2)), 1.0 / 5),
            Map.entry(() -> getTippedArrow(5 + RANDOM.nextInt(2), PotionType.STRONG_SWIFTNESS), 1.0 / 30),
            Map.entry(() -> getTippedArrow(5 + RANDOM.nextInt(2), PotionType.LONG_SWIFTNESS), 1.0 / 30),
            Map.entry(() -> new ItemStack(Material.LIGHT_BLUE_DYE), 1.0 / 15),
            Map.entry(() -> getPotion(Material.POTION, PotionType.STRONG_LEAPING), 1.0 / 15),

            Map.entry(() -> new ItemStack(Material.SUGAR), 1.0),
            Map.entry(() -> new ItemStack(Material.ENDER_PEARL), 1.0 / 4),
            Map.entry(() -> getGrapple(Material.FISHING_ROD.getMaxDurability() - (Material.FISHING_ROD.getMaxDurability() / (4 + RANDOM.nextInt(5)))), 1.0 / 2),
            Map.entry(() -> new ItemStack(Material.SHIELD), 1.0 / 15)
    );

    public static final List<Map.Entry<Supplier<ItemStack>, Double>> MIL_EPIC_MAP = List.of(
            Map.entry(() -> getEnchantedDamageableItemStack(Material.IRON_SWORD, Map.of(Enchantment.KNOCKBACK, RANDOM.nextInt(2), Enchantment.SMITE, RANDOM.nextInt(2)), 2 + RANDOM.nextInt(4)), 1.0),
            Map.entry(() -> getEnchantedDamageableItemStack(Material.IRON_HELMET, Map.of(Enchantment.RESPIRATION, RANDOM.nextInt(4), Enchantment.AQUA_AFFINITY, RANDOM.nextInt(2)), 2 + RANDOM.nextInt(4)), 1.0),
            Map.entry(() -> getEnchantedDamageableItemStack(Material.IRON_CHESTPLATE, Map.of(Enchantment.FIRE_PROTECTION, RANDOM.nextInt(5)), 2 + RANDOM.nextInt(4)), 1.0), // make these only spawn with highest dura and have chance reflect that
            Map.entry(() -> getEnchantedDamageableItemStack(Material.IRON_LEGGINGS, Map.of(Enchantment.SWIFT_SNEAK, RANDOM.nextInt(4), Enchantment.DEPTH_STRIDER, RANDOM.nextInt(4)), 2 + RANDOM.nextInt(4)), 1.0),
            Map.entry(() -> getEnchantedDamageableItemStack(Material.IRON_BOOTS, Map.of(Enchantment.FEATHER_FALLING, RANDOM.nextInt(5)), 2 + RANDOM.nextInt(4)), 1.0),

            Map.entry(() -> getEnchantedDamageableItemStack(Material.BOW, Map.of(Enchantment.POWER, 1 + RANDOM.nextInt(2), Enchantment.PUNCH, RANDOM.nextInt(2)), 2 + RANDOM.nextInt(4)), 1.0 / 3),
            Map.entry(() -> getEnchantedDamageableItemStack(Material.CROSSBOW, Map.of(Enchantment.PIERCING, RANDOM.nextInt(5), Enchantment.QUICK_CHARGE, RANDOM.nextInt(3)), 2 + RANDOM.nextInt(4)), 1.0 / 3),
            Map.entry(() -> getEnchantedDamageableItemStack(Material.CROSSBOW, Map.of(Enchantment.MULTISHOT, 1, Enchantment.QUICK_CHARGE, RANDOM.nextInt(3)), 2 + RANDOM.nextInt(4)), 1.0 / 3),
            Map.entry(() -> new ItemStack(Material.ARROW, 15 + RANDOM.nextInt(4)), 1.0 / 2),
            Map.entry(() -> new ItemStack(Material.SPECTRAL_ARROW, 15 + RANDOM.nextInt(4)), 1.0 / 2),

            Map.entry(() -> new ItemStack(Material.FIRE_CHARGE, 3 + RANDOM.nextInt(2)), 1.0 / 5),
            Map.entry(() -> getTippedArrow(7 + RANDOM.nextInt(2), PotionType.STRONG_SWIFTNESS), 1.0 / 28),
            Map.entry(() -> getTippedArrow(7 + RANDOM.nextInt(2), PotionType.LONG_SWIFTNESS), 1.0 / 28),
            Map.entry(() -> getPotion(Material.POTION, PotionType.STRONG_LEAPING), 1.0 / 14),
            Map.entry(() -> new ItemStack(Material.LIGHT_BLUE_DYE), 1.0 / 14),

            Map.entry(() -> new ItemStack(Material.SUGAR), 1.0 / 1.75),
            Map.entry(() -> new ItemStack(Material.ENDER_PEARL), 1.0 / 7),
            Map.entry(() -> getGrapple(Material.FISHING_ROD.getMaxDurability() - (Material.FISHING_ROD.getMaxDurability() / (2 + RANDOM.nextInt(3)))), 1.0 / 3.5),
            Map.entry(() -> new ItemStack(Material.SHIELD), 1.0 / 14),

            Map.entry(() -> new ItemStack(Material.WIND_CHARGE), 1.0 / 7),
            Map.entry(() -> getFireworkRocket(2), 1.0 / 7),
            Map.entry(() -> new ItemStack(Material.CHORUS_FRUIT), 1.0 / 7),

            Map.entry(() -> getPotion(Material.POTION, PotionType.STRONG_SWIFTNESS), 1.0 / 32), // 8 items + *2 rare + *2 speed pots
            Map.entry(() -> getPotion(Material.POTION, PotionType.SWIFTNESS), 1.0 / 32)
    );

    public static final List<Map.Entry<Supplier<ItemStack>, Double>> FOOD_COMMON_MAP = List.of(
            Map.entry(() -> new ItemStack(Material.MELON_SLICE), 1.0),
            Map.entry(() -> new ItemStack(Material.APPLE), 1.0 / 2),
            Map.entry(() -> new ItemStack(Material.CARROT), 1.0 / 2),
            Map.entry(() -> new ItemStack(Material.BOWL), 1.0 / 14), // 1 for every 2 mushrooms + 1 for every 6 beetroots
            Map.entry(() -> new ItemStack(Material.BEETROOT), 1.0 / 2),
            Map.entry(() -> new ItemStack(Material.POTATO), 1.0 / 2),
            Map.entry(() -> new ItemStack(Material.DRIED_KELP), 1.0),
            Map.entry(() -> new ItemStack(Material.SWEET_BERRIES), 1.0),
            Map.entry(() -> new ItemStack(Material.GLOW_BERRIES), 1.0),
            Map.entry(() -> new ItemStack(Material.TROPICAL_FISH), 1.0 / 2),
            Map.entry(() -> new ItemStack(Material.POISONOUS_POTATO), 1.0 / 2),
            Map.entry(() -> new ItemStack(Material.COOKIE), 1.0 / 2)
    );
    public static final List<Map.Entry<Supplier<ItemStack>, Double>> FOOD_UNCOMMON_MAP = List.of(
            Map.entry(() -> new ItemStack(Material.MELON_SLICE, 2), 1.0),
            Map.entry(() -> new ItemStack(Material.APPLE), 1.0),
            Map.entry(() -> new ItemStack(Material.CARROT), 1.0),
            Map.entry(() -> new ItemStack(Material.BOWL), 1.0 / 4), // 1 per 3 beetroot spawns, which is rare. + 1 per 2 mushroom spawns, which isn't
            Map.entry(() -> new ItemStack(Material.BEETROOT, 2), 1.0 / 2),
            Map.entry(() -> new ItemStack(Material.DRIED_KELP, 2), 1.0),
            Map.entry(() -> new ItemStack(Material.SWEET_BERRIES, 2), 1.0),
            Map.entry(() -> new ItemStack(Material.GLOW_BERRIES, 2), 1.0),
            Map.entry(() -> new ItemStack(Material.WHEAT), 1.0 / 2),
            Map.entry(() -> new ItemStack(Material.COCOA_BEANS), 1.0 / 4),
            Map.entry(() -> new ItemStack(Material.RED_MUSHROOM), 1.0),
            Map.entry(() -> new ItemStack(Material.BROWN_MUSHROOM), 1.0),
            Map.entry(() -> new ItemStack(Material.POTATO, 2), 1.0 / 8),
            Map.entry(() -> new ItemStack(Material.COD), 1.0 / 8),
            Map.entry(() -> new ItemStack(Material.CHICKEN), 1.0 / 8),
            Map.entry(() -> new ItemStack(Material.RABBIT), 1.0 / 8),
            Map.entry(() -> new ItemStack(Material.CAKE), 1.0 / 16)
    );
    public static final List<Map.Entry<Supplier<ItemStack>, Double>> FOOD_RARE_MAP = List.of(
            Map.entry(() -> new ItemStack(Material.MELON_SLICE, 3), 1.0),
            Map.entry(() -> new ItemStack(Material.APPLE, 2), 1.0),
            Map.entry(() -> new ItemStack(Material.CARROT, 2), 1.0),
            Map.entry(() -> new ItemStack(Material.BOWL, 2), 1.0 / 2.5), // beetroot 2 * 1.5 + 1 per 2 shrooms
            Map.entry(() -> new ItemStack(Material.BEETROOT, 4), 1.0 / 2),
            Map.entry(() -> new ItemStack(Material.DRIED_KELP, 3), 1.0),
            Map.entry(() -> new ItemStack(Material.SWEET_BERRIES, 3), 1.0),
            Map.entry(() -> new ItemStack(Material.GLOW_BERRIES, 3), 1.0),
            Map.entry(() -> new ItemStack(Material.WHEAT, 2), 1.0 / 2),
            Map.entry(() -> new ItemStack(Material.COCOA_BEANS), 1.0 / 2),
            Map.entry(() -> new ItemStack(Material.RED_MUSHROOM, 2), 1.0),
            Map.entry(() -> new ItemStack(Material.BROWN_MUSHROOM , 2), 1.0),
            Map.entry(() -> new ItemStack(Material.COD, 2), 1.0 / 14),
            Map.entry(() -> new ItemStack(Material.CHICKEN, 2), 1.0 / 14),
            Map.entry(() -> new ItemStack(Material.RABBIT, 2), 1.0 / 14),
            Map.entry(() -> new ItemStack(Material.CAKE), 1.0 / 28),
            Map.entry(() -> new ItemStack(Material.PUMPKIN_PIE), 1.0 / 28),
            Map.entry(() -> new ItemStack(Material.MUTTON), 1.0 / 14),
            Map.entry(() -> new ItemStack(Material.BEEF), 1.0 / 14),
            Map.entry(() -> new ItemStack(Material.PORKCHOP), 1.0 / 14),
            Map.entry(() -> new ItemStack(Material.SALMON), 1.0 / 14)
    );
    public static final List<Map.Entry<Supplier<ItemStack>, Double>> FOOD_EPIC_MAP = List.of(
            Map.entry(() -> new ItemStack(Material.MELON_SLICE, 4), 1.0),
            Map.entry(() -> new ItemStack(Material.APPLE, 2), 1.0 / 2),
            Map.entry(() -> new ItemStack(Material.CARROT, 2), 1.0 / 2),
            Map.entry(() -> new ItemStack(Material.DRIED_KELP, 4), 1.0),
            Map.entry(() -> new ItemStack(Material.SWEET_BERRIES, 4), 1.0),
            Map.entry(() -> new ItemStack(Material.GLOW_BERRIES, 4), 1.0),
            Map.entry(() -> new ItemStack(Material.BREAD, 1), 1.0 / 2),
            Map.entry(() -> new ItemStack(Material.COOKIE, 8), 1.0 / 2),
            Map.entry(() -> new ItemStack(Material.CAKE), 1.0 / 14),
            Map.entry(() -> new ItemStack(Material.PUMPKIN_PIE), 1.0 / 7),
            Map.entry(() -> new ItemStack(Material.BAKED_POTATO, 2), 1.0 / 7),
            Map.entry(() -> new ItemStack(Material.COOKED_COD), 1.0 / 7),
            Map.entry(() -> new ItemStack(Material.COOKED_CHICKEN), 1.0 / 7),
            Map.entry(() -> new ItemStack(Material.SUSPICIOUS_STEW), 1.0 / 7),
            Map.entry(() -> new ItemStack(Material.RABBIT_STEW), 1.0 / 7),
            Map.entry(() -> new ItemStack(Material.BEETROOT_SOUP), 1.0 / 7)
    );

    public static final Map<Long, PotionEffect> KOLLUSION_SHULKER_SLOWNESS_MAP = Map.of(
            2L, new PotionEffect(PotionEffectType.SLOWNESS, PotionEffect.INFINITE_DURATION, 1),
            3L, new PotionEffect(PotionEffectType.SLOWNESS, PotionEffect.INFINITE_DURATION, 2),
            4L, new PotionEffect(PotionEffectType.SLOWNESS, PotionEffect.INFINITE_DURATION, 3),
            5L, new PotionEffect(PotionEffectType.SLOWNESS, PotionEffect.INFINITE_DURATION, 4),
            6L, new PotionEffect(PotionEffectType.SLOWNESS, PotionEffect.INFINITE_DURATION, 5),
            7L, new PotionEffect(PotionEffectType.SLOWNESS, PotionEffect.INFINITE_DURATION, 6)
    );

    public static final PotionEffect ROTTEN_FLESH_POISON = new PotionEffect(PotionEffectType.POISON, 100, 1);
    public static final double KOLLUSION_SICKNESS_CHANCE = .995;

    public static ItemStack getKollusionSmallBag() {
        Material material = SHULKER_BOXES.stream().skip(RANDOM.nextInt(SHULKER_BOXES.size())).findAny().get();
        ItemStack is = new ItemStack(material);
        ItemMeta im = is.getItemMeta();
        StringBuilder nameBuilder = new StringBuilder();
        {
            String[] nameParts = material.name().replace("SHULKER_BOX", "SMALL_BAG").toLowerCase().split("_");
            boolean flag = false;
            for (String part : nameParts) {
                if (flag)
                    nameBuilder.append(" ");
                flag = true;
                nameBuilder.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
            }
        }
        im.displayName(Component.text(nameBuilder.toString()).decoration(TextDecoration.ITALIC, false));
        im.getPersistentDataContainer().set(KEY_KOLLUSION_SMALL_BAG, PersistentDataType.BOOLEAN, Boolean.TRUE);
        is.setItemMeta(im);
        return is;
    }
    public static ItemStack getKollusionGlassBottle(Material material, String bottleTier) {
        ItemStack is = new ItemStack(material);
        ItemMeta im = is.getItemMeta();
        im.displayName(Component.text((material == Material.GLASS_BOTTLE ? "Glass " : "Water ") + bottleTier).decoration(TextDecoration.ITALIC, false));
        im.lore(null);
        if (im instanceof PotionMeta potionMeta)
            potionMeta.setBasePotionType(PotionType.WATER);
        im.getPersistentDataContainer().set(KEY_KOLLUSION_BOTTLE, PersistentDataType.STRING, bottleTier);
        is.setItemMeta(im);
        return is;
    }
}

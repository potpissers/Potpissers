package com.memeasaur.potpissersdefault.loot;

import com.memeasaur.potpissersdefault.Util.Item.ItemUtils;
import com.memeasaur.potpissersdefault.Util.Item.Methods;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import static com.memeasaur.potpissersdefault.PotpissersDefault.*;
import static com.memeasaur.potpissersdefault.Util.Item.ItemUtils.getEventItem;
import static com.memeasaur.potpissersdefault.Util.Item.Methods.getEnchantedDamageableItemStack;
import static com.memeasaur.potpissersdefault.Util.Item.ItemUtils.*;
import static com.memeasaur.potpissersdefault.Util.Item.Methods.getEnchantedBook;
import static com.memeasaur.potpissersdefault.loot.LootTables.getLootTableLoot;
import static com.memeasaur.potpissersdefault.server.ServerState.sharpnessLimit;
import static com.memeasaur.potpissersdefault.server.ServerState.powerLimit;
import static com.memeasaur.potpissersdefault.server.ServerState.protectionLimit;



public enum LootTableType {

    // Hcf start
    ECON_KOTH_LOOT(List.of(
            Map.entry(() -> new ItemStack(Material.DIAMOND_ORE, 64), 1.0 / 2),
            Map.entry(() -> new ItemStack(Material.ANCIENT_DEBRIS, 16), 1.0),
            Map.entry(() -> new ItemStack(Material.ENCHANTED_GOLDEN_APPLE, 2), 1.0 / 5.5),
            Map.entry(() -> new ItemStack(Material.GOLDEN_APPLE, 18), 1.0 / 5.5),
            Map.entry(() -> new ItemStack(Material.RAW_GOLD_BLOCK, 16), 1.0 / 5.5),
            Map.entry(() -> new ItemStack(Material.TOTEM_OF_UNDYING, 2), 1.0 / 4),
            Map.entry(() -> new ItemStack(Material.EMERALD_ORE, 64), 1.0 / 4),
            Map.entry(ItemUtils::getRevertedOpple, 1.0 / 4.5),
            Map.entry(ItemUtils::getOppleTotem, 1.0 / 4.5),
            Map.entry(Methods::getOminousBottle, 1.0 / 4),
            Map.entry(() -> new ItemStack(Material.CAKE, 64), 1.0 / 5.5), // lowest chance
            Map.entry(() -> new ItemStack(Material.EXPERIENCE_BOTTLE, 64), 1.0 / 5.5), // lowest chance
            Map.entry(() -> getEnchantedBook(Enchantment.MENDING), 1.0 / 2.5),
            Map.entry(() -> new ItemStack(Material.END_PORTAL_FRAME, 3), 1.0 / 3),
            Map.entry(() -> getCrowbarItem(10), 1.0 / 3),
            Map.entry(() -> new ItemStack(Material.WITHER_SKELETON_SKULL, 2), 1.0 / 3),
            Map.entry(() -> getEventItem("Koth Looting", Material.NETHERITE_SWORD, Map.of(Enchantment.SHARPNESS, sharpnessLimit, Enchantment.SWEEPING_EDGE, 3, Enchantment.LOOTING, 4, Enchantment.EFFICIENCY, 10, Enchantment.SILK_TOUCH, 1), (int) (Material.NETHERITE_SWORD.getMaxDurability() * .5F), false), 1.0),
            Map.entry(() -> getEventItem("Koth Fortune", Material.NETHERITE_PICKAXE, Map.of(Enchantment.SHARPNESS, sharpnessLimit, Enchantment.SMITE, 5, Enchantment.BANE_OF_ARTHROPODS, 5, Enchantment.LOOTING, 3, Enchantment.EFFICIENCY, 5, Enchantment.FORTUNE, 4), (int) (Material.NETHERITE_PICKAXE.getMaxDurability() * .5F), false), 1.0)
    )),
    COMBAT_KOTH_LOOT(List.of(
            Map.entry(() -> new ItemStack(Material.ENDER_PEARL, 40), 1.0),
            Map.entry(() -> getEventItem("Koth Efficiency", Material.NETHERITE_PICKAXE, Map.of(Enchantment.SHARPNESS, sharpnessLimit, Enchantment.SMITE, 5, Enchantment.BANE_OF_ARTHROPODS, 5, Enchantment.LOOTING, 3, Enchantment.EFFICIENCY, 6), 0, false), 1.0 / 8),
            Map.entry(() -> getEventItem("Koth Sword", Material.NETHERITE_SWORD, Map.of(Enchantment.SHARPNESS, sharpnessLimit, Enchantment.SWEEPING_EDGE, 3, Enchantment.LOOTING, 3, Enchantment.EFFICIENCY, 10, Enchantment.SILK_TOUCH, 1), (int) (Material.NETHERITE_SWORD.getMaxDurability() * .5F), false), 1.0 / 8),
            Map.entry(() -> getEventItem("Koth Flame", Material.BOW, Map.of(Enchantment.SHARPNESS, sharpnessLimit, Enchantment.SMITE, 5, Enchantment.BANE_OF_ARTHROPODS, 5, Enchantment.LOOTING, 3, Enchantment.POWER, powerLimit, Enchantment.INFINITY, 1, Enchantment.FLAME, 2), 0, false), 1.0 / 8),
            Map.entry(() -> getEventItem("Koth Mace", Material.MACE, Map.of(Enchantment.BREACH, 4, Enchantment.SMITE, 5, Enchantment.BANE_OF_ARTHROPODS, 5, Enchantment.LOOTING, 3, Enchantment.WIND_BURST, 4), 0, false), 1.0 / 8),
            Map.entry(() -> getEventItem("Koth Riptide", Material.TRIDENT, Map.of(Enchantment.IMPALING, 5, Enchantment.SMITE, 5, Enchantment.BANE_OF_ARTHROPODS, 5, Enchantment.LOOTING, 3, Enchantment.RIPTIDE, 4), 0, false), 1.0 / 8),
            Map.entry(() -> getEventItem("Koth Loyalty", Material.TRIDENT, Map.of(Enchantment.IMPALING, 5, Enchantment.SMITE, 5, Enchantment.BANE_OF_ARTHROPODS, 5, Enchantment.LOOTING, 3, Enchantment.LOYALTY, 4, Enchantment.CHANNELING, 1), 0, false), 1.0 / 8),
            Map.entry(() -> getEventItem("Koth Flame-Piercing Crossbow", Material.CROSSBOW, Map.of(Enchantment.PIERCING, 4, Enchantment.SHARPNESS, sharpnessLimit, Enchantment.SMITE, 5, Enchantment.BANE_OF_ARTHROPODS, 5, Enchantment.LOOTING, 3, Enchantment.QUICK_CHARGE, 3, Enchantment.FLAME, 1), 0, false), 1.0 / 8),
            Map.entry(() -> getEventItem("Koth Flame-Multishot Crossbow", Material.CROSSBOW, Map.of(Enchantment.MULTISHOT, 1, Enchantment.SHARPNESS, sharpnessLimit, Enchantment.SMITE, 5, Enchantment.BANE_OF_ARTHROPODS, 5, Enchantment.LOOTING, 3, Enchantment.QUICK_CHARGE, 3, Enchantment.FLAME, 1), 0, false), 1.0 / 8),

            Map.entry(() -> getEventItem("Koth Helmet", Material.NETHERITE_HELMET, Map.of(Enchantment.PROTECTION, protectionLimit, Enchantment.BLAST_PROTECTION, 4, Enchantment.FIRE_PROTECTION, 4, Enchantment.UNBREAKING, 4, Enchantment.RESPIRATION, 4, Enchantment.AQUA_AFFINITY, 1), 0, true), 1.0 / 4),
            Map.entry(() -> getEventItem("Koth Chestplate", Material.NETHERITE_CHESTPLATE, Map.of(Enchantment.PROTECTION, protectionLimit, Enchantment.BLAST_PROTECTION, 4, Enchantment.FIRE_PROTECTION, 4, Enchantment.UNBREAKING, 4), 0, true), 1.0 / 4),
            Map.entry(() -> getEventItem("Koth Leggings", Material.NETHERITE_LEGGINGS, Map.of(Enchantment.PROTECTION, protectionLimit, Enchantment.BLAST_PROTECTION, 4, Enchantment.FIRE_PROTECTION, 4, Enchantment.UNBREAKING, 4, Enchantment.SWIFT_SNEAK, 4, Enchantment.SOUL_SPEED, 3), 0, false), 1.0 / 4),
            Map.entry(() -> getEventItem("Koth Boots", Material.NETHERITE_BOOTS, Map.of(Enchantment.PROTECTION, protectionLimit, Enchantment.BLAST_PROTECTION, 4, Enchantment.FIRE_PROTECTION, 4, Enchantment.UNBREAKING, 4, Enchantment.FEATHER_FALLING, 5, Enchantment.DEPTH_STRIDER, 3, Enchantment.FROST_WALKER, 2), 0, false), 1.0 / 4),

            Map.entry(() -> getEventItem("Koth Leather Helmet", Material.LEATHER_HELMET, Map.of(Enchantment.PROTECTION, protectionLimit, Enchantment.BLAST_PROTECTION, 4, Enchantment.FIRE_PROTECTION, 4, Enchantment.UNBREAKING, 4, Enchantment.RESPIRATION, 4, Enchantment.AQUA_AFFINITY, 1, Enchantment.MENDING, 1), 0, true), 1.0 / 16),
            Map.entry(() -> getEventItem("Koth Leather Chestplate", Material.LEATHER_CHESTPLATE, Map.of(Enchantment.PROTECTION, protectionLimit, Enchantment.BLAST_PROTECTION, 4, Enchantment.FIRE_PROTECTION, 4, Enchantment.UNBREAKING, 4, Enchantment.MENDING, 1), 0, true), 1.0 / 16),
            Map.entry(() -> getEventItem("Koth Leather Leggings", Material.LEATHER_LEGGINGS, Map.of(Enchantment.PROTECTION, protectionLimit, Enchantment.BLAST_PROTECTION, 4, Enchantment.FIRE_PROTECTION, 4, Enchantment.UNBREAKING, 4, Enchantment.SWIFT_SNEAK, 4, Enchantment.SOUL_SPEED, 3, Enchantment.MENDING, 1), 0, false), 1.0 / 16),
            Map.entry(() -> getEventItem("Koth Leather Boots", Material.LEATHER_BOOTS, Map.of(Enchantment.PROTECTION, protectionLimit, Enchantment.BLAST_PROTECTION, 4, Enchantment.FIRE_PROTECTION, 4, Enchantment.UNBREAKING, 4, Enchantment.FEATHER_FALLING, 5, Enchantment.DEPTH_STRIDER, 3, Enchantment.FROST_WALKER, 2, Enchantment.MENDING, 1), 0, false), 1.0 / 16),

            Map.entry(() -> getEventItem("Koth Gold Helmet", Material.GOLDEN_HELMET, Map.of(Enchantment.PROTECTION, protectionLimit, Enchantment.BLAST_PROTECTION, 4, Enchantment.FIRE_PROTECTION, 4, Enchantment.UNBREAKING, 4, Enchantment.RESPIRATION, 4, Enchantment.AQUA_AFFINITY, 1, Enchantment.MENDING, 1), 0, true), 1.0 / 16),
            Map.entry(() -> getEventItem("Koth Gold Chestplate", Material.GOLDEN_CHESTPLATE, Map.of(Enchantment.PROTECTION, protectionLimit, Enchantment.BLAST_PROTECTION, 4, Enchantment.FIRE_PROTECTION, 4, Enchantment.UNBREAKING, 4, Enchantment.MENDING, 1), 0, true), 1.0 / 16),
            Map.entry(() -> getEventItem("Koth Gold Leggings", Material.GOLDEN_LEGGINGS, Map.of(Enchantment.PROTECTION, protectionLimit, Enchantment.BLAST_PROTECTION, 4, Enchantment.FIRE_PROTECTION, 4, Enchantment.UNBREAKING, 4, Enchantment.SWIFT_SNEAK, 4, Enchantment.SOUL_SPEED, 3, Enchantment.MENDING, 1), 0, false), 1.0 / 16),
            Map.entry(() -> getEventItem("Koth Gold Boots", Material.GOLDEN_BOOTS, Map.of(Enchantment.PROTECTION, protectionLimit, Enchantment.BLAST_PROTECTION, 4, Enchantment.FIRE_PROTECTION, 4, Enchantment.UNBREAKING, 4, Enchantment.FEATHER_FALLING, 5, Enchantment.DEPTH_STRIDER, 3, Enchantment.FROST_WALKER, 2, Enchantment.MENDING, 1), 0, false), 1.0 / 16),

            Map.entry(() -> getEventItem("Koth Chain Helmet", Material.CHAINMAIL_HELMET, Map.of(Enchantment.PROTECTION, protectionLimit, Enchantment.BLAST_PROTECTION, 4, Enchantment.FIRE_PROTECTION, 4, Enchantment.UNBREAKING, 4, Enchantment.RESPIRATION, 4, Enchantment.AQUA_AFFINITY, 1, Enchantment.MENDING, 1), 0, true), 1.0 / 16),
            Map.entry(() -> getEventItem("Koth Chain Chestplate", Material.CHAINMAIL_CHESTPLATE, Map.of(Enchantment.PROTECTION, protectionLimit, Enchantment.BLAST_PROTECTION, 4, Enchantment.FIRE_PROTECTION, 4, Enchantment.UNBREAKING, 4, Enchantment.MENDING, 1), 0, true), 1.0 / 16),
            Map.entry(() -> getEventItem("Koth Chain Leggings", Material.CHAINMAIL_LEGGINGS, Map.of(Enchantment.PROTECTION, protectionLimit, Enchantment.BLAST_PROTECTION, 4, Enchantment.FIRE_PROTECTION, 4, Enchantment.UNBREAKING, 4, Enchantment.SWIFT_SNEAK, 4, Enchantment.SOUL_SPEED, 3, Enchantment.MENDING, 1), 0, false), 1.0 / 16),
            Map.entry(() -> getEventItem("Koth Chain Boots", Material.CHAINMAIL_BOOTS, Map.of(Enchantment.PROTECTION, protectionLimit, Enchantment.BLAST_PROTECTION, 4, Enchantment.FIRE_PROTECTION, 4, Enchantment.UNBREAKING, 4, Enchantment.FEATHER_FALLING, 5, Enchantment.DEPTH_STRIDER, 3, Enchantment.FROST_WALKER, 2, Enchantment.MENDING, 1), 0, false), 1.0 / 16),

            Map.entry(() -> getEventItem("Koth Iron Helmet", Material.IRON_HELMET, Map.of(Enchantment.PROTECTION, protectionLimit, Enchantment.BLAST_PROTECTION, 4, Enchantment.FIRE_PROTECTION, 4, Enchantment.UNBREAKING, 4, Enchantment.RESPIRATION, 4, Enchantment.AQUA_AFFINITY, 1, Enchantment.MENDING, 1), 0, true), 1.0 / 16),
            Map.entry(() -> getEventItem("Koth Iron Chestplate", Material.IRON_CHESTPLATE, Map.of(Enchantment.PROTECTION, protectionLimit, Enchantment.BLAST_PROTECTION, 4, Enchantment.FIRE_PROTECTION, 4, Enchantment.UNBREAKING, 4, Enchantment.MENDING, 1), 0, true), 1.0 / 16),
            Map.entry(() -> getEventItem("Koth Iron Leggings", Material.IRON_LEGGINGS, Map.of(Enchantment.PROTECTION, protectionLimit, Enchantment.BLAST_PROTECTION, 4, Enchantment.FIRE_PROTECTION, 4, Enchantment.UNBREAKING, 4, Enchantment.SWIFT_SNEAK, 4, Enchantment.SOUL_SPEED, 3, Enchantment.MENDING, 1), 0, false), 1.0 / 16),
            Map.entry(() -> getEventItem("Koth Iron Boots", Material.IRON_BOOTS, Map.of(Enchantment.PROTECTION, protectionLimit, Enchantment.BLAST_PROTECTION, 4, Enchantment.FIRE_PROTECTION, 4, Enchantment.UNBREAKING, 4, Enchantment.FEATHER_FALLING, 5, Enchantment.DEPTH_STRIDER, 3, Enchantment.FROST_WALKER, 2, Enchantment.MENDING, 1), 0, false), 1.0 / 16)
    )),
    // Hcf end
    KILL_STREAK_REWARDS(List.of(

            // Cubecore start
            //            Map.entry(new ItemStack(Material.GOLDEN_APPLE, 6), 1.0),
//            Map.entry(new ItemStack(Material.COBWEB, 6), 1.0),
            Map.entry(() -> getEnchantedDamageableItemStack(Material.NETHERITE_HELMET, Map.of(Enchantment.PROTECTION, protectionLimit, Enchantment.UNBREAKING, 3, Enchantment.RESPIRATION, 3, Enchantment.AQUA_AFFINITY, 1), 0), 1.0),
            Map.entry(() -> getEnchantedDamageableItemStack(Material.NETHERITE_CHESTPLATE, Map.of(Enchantment.PROTECTION, protectionLimit, Enchantment.UNBREAKING, 3), 0), 1.0),
            Map.entry(() -> getEnchantedDamageableItemStack(Material.NETHERITE_LEGGINGS, Map.of(Enchantment.PROTECTION, protectionLimit, Enchantment.UNBREAKING, 3, Enchantment.SWIFT_SNEAK, 3), 0), 1.0),
            Map.entry(() -> getEnchantedDamageableItemStack(Material.NETHERITE_BOOTS, Map.of(Enchantment.PROTECTION, protectionLimit, Enchantment.UNBREAKING, 3, Enchantment.FEATHER_FALLING, 4, Enchantment.DEPTH_STRIDER, 3), 0), 1.0)
            // Cubecore end
    )),
    SUPPLY_DROP(List.of(
            // Cubecore start
            Map.entry(() -> getEventItem("Koth Fire", Material.NETHERITE_SWORD, Map.of(Enchantment.SHARPNESS, sharpnessLimit, Enchantment.FIRE_ASPECT, 2, Enchantment.SWEEPING_EDGE, 3, Enchantment.LOOTING, 3, Enchantment.EFFICIENCY, 10, Enchantment.SILK_TOUCH, 1), (int) (Material.NETHERITE_SWORD.getMaxDurability() * .5F), false), 1.0),
            Map.entry(() -> getEventItem("Koth Fire Mace", Material.MACE, Map.of(Enchantment.BREACH, 4, Enchantment.FIRE_ASPECT, 2, Enchantment.LOOTING, 3, Enchantment.WIND_BURST, 3), 0, false), 1.0),
            Map.entry(() -> getEventItem("Koth Fire-Riptide Trident", Material.TRIDENT, Map.of(Enchantment.IMPALING, 5, Enchantment.FIRE_ASPECT, 2, Enchantment.LOOTING, 3, Enchantment.RIPTIDE, 4), 0, false), 1.0),
            Map.entry(() -> getEventItem("Koth Fire-Loyalty Trident", Material.TRIDENT, Map.of(Enchantment.IMPALING, 5, Enchantment.FIRE_ASPECT, 2, Enchantment.LOOTING, 3, Enchantment.LOYALTY, 4, Enchantment.CHANNELING, 1), 0, false), 1.0) // Hcf
            // Hcf start
//            Map.entry(() -> getEventItem("Palace Knockback", Material.NETHERITE_SWORD, Map.of(Enchantment.SHARPNESS, sharpnessLimit, Enchantment.KNOCKBACK, 1, Enchantment.SWEEPING_EDGE, 3, Enchantment.LOOTING, 3, Enchantment.EFFICIENCY, 10, Enchantment.SILK_TOUCH, 1), (int) (Material.NETHERITE_SWORD.getMaxDurability() * .25F), false), 1.0 / 2),
//            Map.entry(() -> getEventItem("Palace Punch", Material.BOW, Map.of(Enchantment.POWER, powerLimit, Enchantment.PUNCH, 1, Enchantment.INFINITY, 1), (int) (Material.BOW.getMaxDurability() * .25F), false), 1.0 / 2),
//            Map.entry(() -> getEventItem("Palace Quick-Charge", Material.CROSSBOW, Map.of(Enchantment.QUICK_CHARGE, 5), 0, false), 1.0 / 2),
//            Map.entry(() -> getEventItem("Palace Piercing-Multishot", Material.CROSSBOW, Map.of(Enchantment.QUICK_CHARGE, 3, Enchantment.PIERCING, 4, Enchantment.MULTISHOT, 1), 0, false), 1.0 / 2),
//            Map.entry(() -> getEventItem("Palace Boots", Material.NETHERITE_BOOTS, Map.of(Enchantment.PROTECTION, protectionLimit, Enchantment.BLAST_PROTECTION, 4, Enchantment.FIRE_PROTECTION, 4, Enchantment.UNBREAKING, 4, Enchantment.FEATHER_FALLING, 5, Enchantment.DEPTH_STRIDER, 3, Enchantment.FROST_WALKER, 3), 0, false), 1.0 / 2)
            // Hcf end
            // Cubecore end
    ));
    public final List<Map.Entry<Supplier<ItemStack>, Double>> lootTable;
    LootTableType(List<Map.Entry<Supplier<ItemStack>, Double>> lootTable) {
        this.lootTable = lootTable;
    }

    public static void addVariantKothLoot(List<ItemStack> kothLoot) {
        kothLoot.addAll(getLootTableLoot(1, 1, COMBAT_KOTH_LOOT));
        kothLoot.addAll(getLootTableLoot(1, 0, ECON_KOTH_LOOT));
    }
}

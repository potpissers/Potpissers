package com.memeasaur.potpissersdefault.loot;

import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import static com.memeasaur.potpissersdefault.PotpissersDefault.*;
import static com.memeasaur.potpissersdefault.Util.Item.ItemUtils.getEventItem;
import static com.memeasaur.potpissersdefault.Util.Item.Methods.getEnchantedDamageableItemStack;
import static com.memeasaur.potpissersdefault.server.ServerState.sharpnessLimit;
import static com.memeasaur.potpissersdefault.server.ServerState.powerLimit;
import static com.memeasaur.potpissersdefault.server.ServerState.protectionLimit;



public enum LootTableType {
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
            Map.entry(() -> getEventItem("Koth Fire-Loyalty Trident", Material.TRIDENT, Map.of(Enchantment.IMPALING, 5, Enchantment.FIRE_ASPECT, 2, Enchantment.LOOTING, 3, Enchantment.LOYALTY, 4, Enchantment.CHANNELING, 1), 0, false), 1.0),
            Map.entry(() -> getEventItem("Palace Knockback", Material.NETHERITE_SWORD, Map.of(Enchantment.SHARPNESS, sharpnessLimit, Enchantment.KNOCKBACK, 1, Enchantment.SWEEPING_EDGE, 3, Enchantment.LOOTING, 3, Enchantment.EFFICIENCY, 10, Enchantment.SILK_TOUCH, 1), (int) (Material.NETHERITE_SWORD.getMaxDurability() * .25F), false), 1.0 / 2),
            Map.entry(() -> getEventItem("Palace Punch", Material.BOW, Map.of(Enchantment.POWER, powerLimit, Enchantment.PUNCH, 1, Enchantment.INFINITY, 1), (int) (Material.BOW.getMaxDurability() * .25F), false), 1.0 / 2),
            Map.entry(() -> getEventItem("Palace Quick-Charge", Material.CROSSBOW, Map.of(Enchantment.QUICK_CHARGE, 5), 0, false), 1.0 / 2),
            Map.entry(() -> getEventItem("Palace Piercing-Multishot", Material.CROSSBOW, Map.of(Enchantment.QUICK_CHARGE, 3, Enchantment.PIERCING, 4, Enchantment.MULTISHOT, 1), 0, false), 1.0 / 2),
            Map.entry(() -> getEventItem("Palace Boots", Material.NETHERITE_BOOTS, Map.of(Enchantment.PROTECTION, protectionLimit, Enchantment.BLAST_PROTECTION, 4, Enchantment.FIRE_PROTECTION, 4, Enchantment.UNBREAKING, 4, Enchantment.FEATHER_FALLING, 5, Enchantment.DEPTH_STRIDER, 3, Enchantment.FROST_WALKER, 3), 0, false), 1.0 / 2)
            // Cubecore end
    ));
    public final List<Map.Entry<Supplier<ItemStack>, Double>> lootTable;
    LootTableType(List<Map.Entry<Supplier<ItemStack>, Double>> lootTable) {
        this.lootTable = lootTable;
    }

    public static void addVariantKothLoot(List<ItemStack> kothLoot) {
    }
}

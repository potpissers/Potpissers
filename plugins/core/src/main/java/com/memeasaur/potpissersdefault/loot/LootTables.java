package com.memeasaur.potpissersdefault.loot;

import org.bukkit.inventory.ItemStack;
import java.util.*;
import java.util.function.Supplier;


public class LootTables {
    public static List<ItemStack> getLootTableLoot(int minLoot, int lootVariance, LootTableType lootTableType)  {
        var lootTable = lootTableType.lootTable;
        if (lootTable.isEmpty())
            return List.of();
        else {
            List<ItemStack> loot = new ArrayList<>();
            while (loot.size() < minLoot + lootVariance) {
                Map.Entry<Supplier<ItemStack>, Double> entry = lootTable.get(new Random().nextInt(lootTable.size()));
                if (entry.getValue() > Math.random())
                    loot.add(entry.getKey().get());
            }
            return loot;
        }
    }
}

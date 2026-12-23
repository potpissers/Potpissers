package com.memeasaur.potpissersdefault.loot;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import static com.memeasaur.potpissersdefault.Util.CubecoreSwords.Constants.*;
import static com.memeasaur.potpissersdefault.Util.Item.Methods.doEventSword;
import static com.memeasaur.potpissersdefault.Util.Constants.Kollusion.Constants.*;
import static com.memeasaur.potpissersdefault.Util.Constants.Kollusion.Constants.MIL_EPIC_MAP;



public enum LootTableType {

    // Kollusion start
    CIV_COMMON(CIV_COMMON_MAP),
    TOOL_COMMON(TOOL_COMMON_MAP),

    FOOD_COMMON(FOOD_COMMON_MAP),
    FOOD_UNCOMMON(FOOD_UNCOMMON_MAP),
    FOOD_RARE(FOOD_RARE_MAP),
    FOOD_EPIC(FOOD_EPIC_MAP),

    POT_COMMON(POT_COMMON_MAP),
    POT_UNCOMMON(POT_UNCOMMON_MAP),
    POT_RARE(POT_RARE_MAP),
    POT_EPIC(POT_EPIC_MAP),

    MIL_COMMON(MIL_COMMON_MAP),
    MIL_UNCOMMON(MIL_UNCOMMON_MAP),
    MIL_RARE(MIL_RARE_MAP),
    MIL_EPIC(MIL_EPIC_MAP),

    GIANT(GIANT_LOOT_MAP),
    // Kollusion end
    KILL_STREAK_REWARDS(List.of(
    )),
    SUPPLY_DROP(List.of(
            // Kollusion start
            Map.entry(() -> doEventSword(Material.IRON_SWORD, Component.text(LEGENDARY_SWORD_AGNIS_RAGE).decoration(TextDecoration.ITALIC, false), null, LEGENDARY_SWORD_AGNIS_RAGE)
                    , 1.0),
            Map.entry(() -> doEventSword(Material.IRON_SWORD, Component.text(LEGENDARY_SWORD_VAMPYR).decoration(TextDecoration.ITALIC, false), null, LEGENDARY_SWORD_VAMPYR)
                    , 1.0),
            Map.entry(() -> doEventSword(Material.IRON_SWORD, Component.text(LEGENDARY_SWORD_LAST_STAND).decoration(TextDecoration.ITALIC, false), null, LEGENDARY_SWORD_LAST_STAND)
                    , 1.0),
            Map.entry(() -> doEventSword(Material.IRON_SWORD, Component.text(LEGENDARY_SWORD_PHANTOM_BLADE).decoration(TextDecoration.ITALIC, false), null, LEGENDARY_SWORD_PHANTOM_BLADE)
                    , 1.0)
            // Kollusion end
    ));
    public final List<Map.Entry<Supplier<ItemStack>, Double>> lootTable;
    LootTableType(List<Map.Entry<Supplier<ItemStack>, Double>> lootTable) {
        this.lootTable = lootTable;
    }
}

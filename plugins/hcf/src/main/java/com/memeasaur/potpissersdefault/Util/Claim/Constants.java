package com.memeasaur.potpissersdefault.Util.Claim;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.data.BlockData;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;

import static org.bukkit.Material.*;
import static org.bukkit.Material.COBWEB;

public class Constants {
    public static final String WILDERNESS_CLAIM = "wilderness";
    public static final String SPAWN_CLAIM = "spawn";
    public static final NamespacedKey KEY_CUBECORE_CHEST = new NamespacedKey("cubecorechest", "cubecorechest");
    public static final NamespacedKey KEY_SUPPLY_DROP_CHEST = new NamespacedKey("supplychest", "supplychest");
    public static final NamespacedKey KEY_SUPPLY_DROP_LOCKED_CHEST = new NamespacedKey("supplylockedchest", "supplylockedchest");

    // Cubecore start
    public static final String WARZONE_CLAIM = "warzone";
    public static final String PROTECTED_WARZONE_CLAIM = "protectedWarzone";
    public static final String PROTECTED_ROAD_CLAIM = "protectedRoad";
    public static final String OVERWORLD_ROAD_CLAIM = "road";
    public static final int FREE_CLAIM_ITERATIONS = 256;
    public static final BlockData SPAWNER_BLOCK_DATA = Material.SPAWNER.createBlockData();
    public static final EnumSet<Material> CLAIM_UN_CLICKABLE_BLOCKS = EnumSet.of(CHEST, TRAPPED_CHEST, BARREL, BREWING_STAND, HOPPER, FURNACE, BLAST_FURNACE, DISPENSER, DROPPER,
            STONE_BUTTON, POLISHED_BLACKSTONE_BUTTON, LEVER, COMPARATOR, OBSERVER, REPEATER,
            ACACIA_DOOR, BAMBOO_DOOR, BIRCH_DOOR, CHERRY_DOOR, CRIMSON_DOOR, DARK_OAK_DOOR, JUNGLE_DOOR, OAK_DOOR, SPRUCE_DOOR, WARPED_DOOR, MANGROVE_DOOR,
            DARK_OAK_TRAPDOOR, ACACIA_TRAPDOOR, BAMBOO_TRAPDOOR, OAK_TRAPDOOR, CHERRY_TRAPDOOR, BIRCH_TRAPDOOR, MANGROVE_TRAPDOOR, JUNGLE_TRAPDOOR, SPRUCE_TRAPDOOR, CRIMSON_TRAPDOOR, WARPED_TRAPDOOR,
            DARK_OAK_BUTTON, ACACIA_BUTTON, BAMBOO_BUTTON, OAK_BUTTON, CHERRY_BUTTON, BIRCH_BUTTON, MANGROVE_BUTTON, JUNGLE_BUTTON, SPRUCE_BUTTON, CRIMSON_BUTTON, WARPED_BUTTON,
            DARK_OAK_FENCE_GATE, ACACIA_FENCE_GATE, BAMBOO_FENCE_GATE, OAK_FENCE_GATE, CHERRY_FENCE_GATE, BIRCH_FENCE_GATE, MANGROVE_FENCE_GATE, JUNGLE_FENCE_GATE, SPRUCE_FENCE_GATE, CRIMSON_FENCE_GATE, WARPED_FENCE_GATE, RED_SHULKER_BOX,
            SHULKER_BOX,
            BLUE_SHULKER_BOX,
            BLACK_SHULKER_BOX,
            YELLOW_SHULKER_BOX,
            BROWN_SHULKER_BOX,
            LIME_SHULKER_BOX,
            GRAY_SHULKER_BOX,
            LIGHT_GRAY_SHULKER_BOX,
            MAGENTA_SHULKER_BOX,
            GREEN_SHULKER_BOX,
            WHITE_SHULKER_BOX,
            ORANGE_SHULKER_BOX,
            PINK_SHULKER_BOX,
            PURPLE_SHULKER_BOX,
            CYAN_SHULKER_BOX,
            LIGHT_BLUE_SHULKER_BOX
    );
    // Cubecore end

    public static final HashSet<String> MOBLESS_CLAIMS = new HashSet<>(List.of(SPAWN_CLAIM, PROTECTED_WARZONE_CLAIM, OVERWORLD_ROAD_CLAIM, PROTECTED_ROAD_CLAIM)); // Cubecore
    // Cubecore start
    public static final HashSet<String> PLACELESS_CLAIMS = new HashSet<>(List.of(SPAWN_CLAIM, PROTECTED_WARZONE_CLAIM, OVERWORLD_ROAD_CLAIM));
    public static final HashSet<String> ROAD_CLAIMS = new HashSet<>(List.of(OVERWORLD_ROAD_CLAIM, PROTECTED_ROAD_CLAIM));
    public static final HashSet<String> PLACEABLE_CLAIMS = new HashSet<>(List.of(WILDERNESS_CLAIM, WARZONE_CLAIM));
    // Cubecore end

    public static final EnumSet<Material> EVENT_BREAKABLE_BLOCKS = EnumSet.of(LILY_PAD, COBWEB, SHORT_GRASS, TALL_GRASS, ROSE_BUSH, TRIPWIRE, FIRE, SOUL_FIRE, TWISTING_VINES, TWISTING_VINES_PLANT, Material.TNT, RAIL, POWERED_RAIL, DETECTOR_RAIL, ACTIVATOR_RAIL, LADDER, VINE, SCAFFOLDING, CAKE); // TODO BONE MEAL
    public static final EnumSet<Material> EVENT_PLACEABLE_BLOCKS = EnumSet.of(LILY_PAD, FIRE, SOUL_FIRE, TWISTING_VINES, TWISTING_VINES_PLANT, SCAFFOLDING, CAKE, SHULKER_BOX,
            BLUE_SHULKER_BOX,
            BLACK_SHULKER_BOX,
            YELLOW_SHULKER_BOX,
            BROWN_SHULKER_BOX,
            LIME_SHULKER_BOX,
            GRAY_SHULKER_BOX,
            LIGHT_GRAY_SHULKER_BOX,
            MAGENTA_SHULKER_BOX,
            GREEN_SHULKER_BOX,
            WHITE_SHULKER_BOX,
            ORANGE_SHULKER_BOX,
            PINK_SHULKER_BOX,
            PURPLE_SHULKER_BOX,
            CYAN_SHULKER_BOX,
            LIGHT_BLUE_SHULKER_BOX
    ); // TODO WATER, LAVA - add placing block removes water/lava
    public static final EnumSet<Material> EVENT_NON_COMBAT_PLACEABLE_BLOCKS = EnumSet.of(COBWEB, ROSE_BUSH, LADDER, VINE, RAIL, POWERED_RAIL, DETECTOR_RAIL, ACTIVATOR_RAIL, TRIPWIRE); // TODO  water and lava, maybe no spread

    public static final int FAST_ITEM_DESPAWN_TICKS_LIVED = 4800;
    public static final int CLAIM_BLOCK_TIMER = (6000 - FAST_ITEM_DESPAWN_TICKS_LIVED) / 20;

    public static final BlockData SPAWN_GLASS_BLOCK_DATA = Bukkit.createBlockData(Material.RED_STAINED_GLASS);

    public static final EnumSet<Material> SHULKER_BOXES = EnumSet.of(
            RED_SHULKER_BOX,
            SHULKER_BOX,
            BLUE_SHULKER_BOX,
            BLACK_SHULKER_BOX,
            YELLOW_SHULKER_BOX,
            BROWN_SHULKER_BOX,
            LIME_SHULKER_BOX,
            GRAY_SHULKER_BOX,
            LIGHT_GRAY_SHULKER_BOX,
            MAGENTA_SHULKER_BOX,
            GREEN_SHULKER_BOX,
            WHITE_SHULKER_BOX,
            ORANGE_SHULKER_BOX,
            PINK_SHULKER_BOX,
            PURPLE_SHULKER_BOX,
            CYAN_SHULKER_BOX,
            LIGHT_BLUE_SHULKER_BOX
    );
}

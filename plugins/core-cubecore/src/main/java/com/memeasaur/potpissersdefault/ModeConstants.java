package com.memeasaur.potpissersdefault;

import java.util.*;
import org.bukkit.NamespacedKey;
import org.bukkit.potion.PotionType;
import java.util.EnumSet;
import static org.bukkit.potion.PotionType.*;
import org.bukkit.Material;
import org.bukkit.block.data.BlockData;
import java.util.HashSet;
import java.util.List;
import static org.bukkit.Material.*;
import static com.memeasaur.potpissersdefault.Util.Claim.Constants.SPAWN_CLAIM;
import static com.memeasaur.potpissersdefault.Util.Claim.Constants.WILDERNESS_CLAIM;

public class ModeConstants {
    public static final boolean IS_EXCEPTION_SHUTDOWNABLE = false;
    public static final boolean IS_REVERTED_STRENGTH = true;
    public static final boolean IS_NETHERITE_SWORD_NERFED = true;
    public static final boolean IS_JOIN_SPAWN_TELEPORT = false;
    public static final int GRAPPLE_CD = 12;
    public static final int KNOCKBACK_CD = 4;
    public static final int OPPLE_CD = 1800; public static final int TICK_OPPLE_CD = OPPLE_CD * 20; // Cubecore
    public static final int TOTEM_CD = 1800; public static final int TICK_TOTEM_CD = TOTEM_CD * 20; // Cubecore
    public static final NamespacedKey KEY_CUBECORE_SPAWNER = new NamespacedKey("cubecorespawner", "cubecorespawner");
    public static final NamespacedKey KEY_SELL_SIGN_STRING = new NamespacedKey("sellsignstring", "sellsignstring");
    public static final NamespacedKey KEY_SELL_SIGN_VALUE = new NamespacedKey("sellsignvalue", "sellsignvalue");
    public static final NamespacedKey KEY_BUY_SIGN_ITEM_BYTE_ARRAY = new NamespacedKey("buysignstring", "buysignstring");
    public static final NamespacedKey KEY_BUY_SIGN_VALUE = new NamespacedKey("buysignvalue", "buysignvalue");
    public static final EnumSet<PotionType> NOT_NERFED_SPLASH_EFFECTS = EnumSet.of(PotionType.HEALING, PotionType.STRONG_HEALING, PotionType.HARMING, PotionType.STRONG_HARMING);
    public static final String STRING_F_HOME = "/f home in ";
    public static final String STRING_F_STUCK = "/f stuck in ";
    public static final String DATA_CAPZONES = "cubecore_capzones";
    public static final String DATA_CUBECORE_VILLAGER_UUIDS = "cubecore_villager_uuids";
    public static final String RETURN_CURRENT_BALANCE = """
            SELECT current_balance
            FROM player_data
            WHERE user_id = ?""";
    public static final String UPDATE_SUBTRACT_CURRENT_BALANCE_RETURNING_OPTIONAL_NEW_BALANCE = """
            UPDATE player_data
            SET current_balance = current_balance - ?
            WHERE user_id = ?
              AND current_balance >= ?
            RETURNING current_balance""";
    public static final String UPDATE_ADD_CURRENT_BALANCE_RETURNING_NEW_BALANCE = """
            UPDATE player_data
            SET current_balance = current_balance + ?
            WHERE user_id = ?
            RETURNING current_balance""";
    public static final String UPDATE_SET_CURRENT_BALANCE_RETURNING_NEW_BALANCE = """
            UPDATE player_data
            SET current_balance = ?
            WHERE user_id = (SELECT id FROM users WHERE user_uuid = ?)
            RETURNING current_balance""";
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
    public static final HashSet<String> MOBLESS_CLAIMS = new HashSet<>(List.of(SPAWN_CLAIM, PROTECTED_WARZONE_CLAIM, OVERWORLD_ROAD_CLAIM, PROTECTED_ROAD_CLAIM)); // Cubecore
    public static final HashSet<String> PLACELESS_CLAIMS = new HashSet<>(List.of(SPAWN_CLAIM, PROTECTED_WARZONE_CLAIM, OVERWORLD_ROAD_CLAIM));
    public static final HashSet<String> ROAD_CLAIMS = new HashSet<>(List.of(OVERWORLD_ROAD_CLAIM, PROTECTED_ROAD_CLAIM));
    public static final HashSet<String> PLACEABLE_CLAIMS = new HashSet<>(List.of(WILDERNESS_CLAIM, WARZONE_CLAIM));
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
}

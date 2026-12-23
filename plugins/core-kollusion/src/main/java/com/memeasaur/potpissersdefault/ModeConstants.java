package com.memeasaur.potpissersdefault;

import java.util.*;
import static com.memeasaur.potpissersdefault.Util.Kollusion.Constants.SPEED_POT_CD;
import org.bukkit.potion.PotionType;
import java.util.EnumSet;
import static org.bukkit.potion.PotionType.*;
import org.bukkit.Material;
import java.util.HashSet;
import java.util.List;
import static org.bukkit.Material.*;
import static com.memeasaur.potpissersdefault.Util.Claim.Constants.SPAWN_CLAIM;

public class ModeConstants {
    public static final boolean IS_EXCEPTION_SHUTDOWNABLE = true;
    public static final boolean IS_REVERTED_STRENGTH = false;
    public static final boolean IS_NETHERITE_SWORD_NERFED = false;
    public static final boolean IS_JOIN_SPAWN_TELEPORT = false;
    public static final int GRAPPLE_CD = 16; // Kollusion
    public static final int KNOCKBACK_CD = 6; // Kollusion
    public static final int OPPLE_CD = SPEED_POT_CD * 2; public static final int TICK_OPPLE_CD = OPPLE_CD * 20; // Kollusion
    public static final int TOTEM_CD = SPEED_POT_CD * 2; public static final int TICK_TOTEM_CD = TOTEM_CD * 20; // Kollusion
    public static final EnumSet<PotionType> NOT_NERFED_SPLASH_EFFECTS = EnumSet.of(PotionType.HEALING, PotionType.HARMING, PotionType.STRONG_HARMING); // Kollusion PotionType.STRONG_HEALING,
    public static final String RETURN_PLAYER_IS_POTENTIAL_BANDIT = """
            SELECT is_potential_bandit
            FROM player_data
            WHERE user_id = ?""";
    public static final HashSet<String> MOBLESS_CLAIMS = new HashSet<>(List.of(SPAWN_CLAIM));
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
            // Kollusion start
            OAK_BUTTON,
            // Kollusion end
            LIGHT_BLUE_SHULKER_BOX
    ); // TODO WATER, LAVA - add placing block removes water/lava
}

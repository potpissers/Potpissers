package com.memeasaur.potpissersdefault.mode;

import static com.memeasaur.potpissersdefault.Util.Claim.Constants.DEFAULT_EVENT_PLACEABLE_BLOCKS;
import java.util.*;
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
    public static final boolean IS_JOIN_SPAWN_TELEPORT = true;
    public static final int GRAPPLE_CD = 12;
    public static final int KNOCKBACK_CD = 4;
    public static final int OPPLE_CD = 0; public static final int TICK_OPPLE_CD = OPPLE_CD * 20;
    public static final int TOTEM_CD = 0; public static final int TICK_TOTEM_CD = TOTEM_CD * 20;
    public static final EnumSet<PotionType> NOT_NERFED_SPLASH_EFFECTS = EnumSet.of(PotionType.HEALING, PotionType.STRONG_HEALING, PotionType.HARMING, PotionType.STRONG_HARMING);
    public static final HashSet<String> MOBLESS_CLAIMS = new HashSet<>(List.of(SPAWN_CLAIM));
    public static final EnumSet<Material> EVENT_PLACEABLE_BLOCKS = DEFAULT_EVENT_PLACEABLE_BLOCKS;
}

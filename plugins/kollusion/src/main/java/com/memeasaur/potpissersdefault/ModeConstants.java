package com.memeasaur.potpissersdefault;

import java.util.*;
import static com.memeasaur.potpissersdefault.Util.Kollusion.Constants.SPEED_POT_CD;
import org.bukkit.potion.PotionType;
import java.util.EnumSet;
import static org.bukkit.potion.PotionType.*;

public class ModeConstants {
    public static final int GRAPPLE_CD = 16; // Kollusion
    public static final int KNOCKBACK_CD = 6; // Kollusion
    public static final int OPPLE_CD = SPEED_POT_CD * 2; public static final int TICK_OPPLE_CD = OPPLE_CD * 20; // Kollusion
    public static final int TOTEM_CD = SPEED_POT_CD * 2; public static final int TICK_TOTEM_CD = TOTEM_CD * 20; // Kollusion
    public static final EnumSet<PotionType> NOT_NERFED_SPLASH_EFFECTS = EnumSet.of(PotionType.HEALING, PotionType.HARMING, PotionType.STRONG_HARMING); // Kollusion PotionType.STRONG_HEALING,
    public static final String RETURN_PLAYER_IS_POTENTIAL_BANDIT = """
            SELECT is_potential_bandit
            FROM player_data
            WHERE user_id = ?""";
}

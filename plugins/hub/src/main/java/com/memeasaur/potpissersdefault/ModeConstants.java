package com.memeasaur.potpissersdefault;

import java.util.*;
import org.bukkit.potion.PotionType;
import java.util.EnumSet;
import static org.bukkit.potion.PotionType.*;

public class ModeConstants {
    public static final int GRAPPLE_CD = 12;
    public static final int KNOCKBACK_CD = 4;
    public static final int OPPLE_CD = 0; public static final int TICK_OPPLE_CD = OPPLE_CD * 20;
    public static final int TOTEM_CD = 0; public static final int TICK_TOTEM_CD = TOTEM_CD * 20;
    public static final EnumSet<PotionType> NOT_NERFED_SPLASH_EFFECTS = EnumSet.of(PotionType.HEALING, PotionType.STRONG_HEALING, PotionType.HARMING, PotionType.STRONG_HARMING);
}

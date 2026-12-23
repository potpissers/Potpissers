package com.memeasaur.potpissersdefault;

import java.util.*;
import org.bukkit.NamespacedKey;
import org.bukkit.potion.PotionType;
import java.util.EnumSet;
import static org.bukkit.potion.PotionType.*;

public class ModeConstants {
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
}

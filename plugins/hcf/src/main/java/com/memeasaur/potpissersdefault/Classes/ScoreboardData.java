package com.memeasaur.potpissersdefault.Classes;

import net.kyori.adventure.text.format.NamedTextColor;

import static com.memeasaur.potpissersdefault.PotpissersDefault.GAMEMODE_NAME;

public enum ScoreboardData {

    // Hcf start
    PVP_PROTECTION(0, "pvp protection: ", NamedTextColor.YELLOW, "pvp_protection_timer"),
    // Hcf end
    // Cubecore start
    GAPPLE(2, "§lgolden apple§r: ", NamedTextColor.LIGHT_PURPLE, "gapple_cd"),
    ANTIDOTE_MILK(19, "§lantidote milk§r: ", NamedTextColor.WHITE, "antidote_milk_cd"),
    BARD_SUGAR(6, "§lbard sugar§r: ", NamedTextColor.LIGHT_PURPLE, "sugar_cd"),
    BARD_FEATHER(6, "§lbard feather§r: ", NamedTextColor.LIGHT_PURPLE, "feather_cd"),
    BARD_MEMBRANE(6, "§lbard membrane§r: ", NamedTextColor.LIGHT_PURPLE, "membrane_cd"),
    BARD_REGEN(6, "§lbard regen§r: ", NamedTextColor.LIGHT_PURPLE, "regen_cd"),
    BARD_INVIS(6, "§lbard invis§r: ", NamedTextColor.LIGHT_PURPLE, "invis_cd"),
    BARD_FRES(6, "§lbard fres§r: ", NamedTextColor.LIGHT_PURPLE, "fres_cd"),
    BARD_WATER_BREATHING(6, "§lbard water-breathing§r: ", NamedTextColor.LIGHT_PURPLE, "water_cd"),
    BARD_WHEAT(6, "§lbard wheat§r: ", NamedTextColor.LIGHT_PURPLE, "wheat_cd"),
    BARD_HASTE(6, "§lbard haste§r: ", NamedTextColor.LIGHT_PURPLE, "haste_cd"),
    BARD_STRENGTH(6, "§lbard strength§r: ", NamedTextColor.LIGHT_PURPLE, "strength_cd"),
    BARD_RESISTANCE(6, "§lbard resistance§r: ", NamedTextColor.LIGHT_PURPLE, "resistance_cd"),
    BARD_MELON(6, "§lbard melon§r: ", NamedTextColor.LIGHT_PURPLE, "melon_cd"),
    BARD_WEAKNESS(6, "§lbard weakness§r: ", NamedTextColor.LIGHT_PURPLE, "weakness_cd"),
    BARD_POISON(6, "§lbard poison§r: ", NamedTextColor.LIGHT_PURPLE, "poison_cd"),
    BARD_SLOWNESS(6, "§lbard slowness§r: ", NamedTextColor.LIGHT_PURPLE, "slowness_cd"),
    BARD_WITHER(6, "§lbard wither§r: ", NamedTextColor.LIGHT_PURPLE, "wither_cd"),
    BARD_HUNGER(6, "§lbard hunger§r: ", NamedTextColor.LIGHT_PURPLE, "hunger_cd"),
    BARD_FATIGUE(6, "§lbard fatigue§r: ", NamedTextColor.LIGHT_PURPLE, "fatigue_cd"),
    BARD_SLOW_FALLING(6, "§lbard slow-falling§r: ", NamedTextColor.LIGHT_PURPLE, "fall_cd"),
    // Cubecore end
    COMBAT(0, "§lcombat§r: ", NamedTextColor.YELLOW, "combat_tag"),
    MOVEMENT(1, "§lmovement§r: ", NamedTextColor.LIGHT_PURPLE, "movement_cd"),
    OPPLE(20, "§lenchanted golden apple§r: ", NamedTextColor.WHITE, "opple_cd"),
    TOTEM(30, "§ltotem of undying§r: ", NamedTextColor.WHITE, "totem_cd");
    public final int score;
    public final String string;
    public final NamedTextColor color;
    public final String sqliteColumnName;
    ScoreboardData(int score, String string, NamedTextColor color, String sqliteColumnName) {
        this.score = score;
        this.string = string;
        this.color = color;
        this.sqliteColumnName = sqliteColumnName;
    }
    public static final String SCOREBOARD_STRING = GAMEMODE_NAME + ".potpissers.com";
}

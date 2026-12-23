package com.memeasaur.potpissersdefault.player;

import com.memeasaur.database.sqlite.tables.records.PlayerDataRecord;
import org.jooq.TableField;
import static com.memeasaur.database.sqlite.Tables.PLAYER_DATA;
import net.kyori.adventure.text.format.NamedTextColor;
import static com.memeasaur.potpissersdefault.server.ServerState.GAMEMODE_NAME;

public enum ScoreboardData {

    // Hcf start
    PVP_PROTECTION(0, "pvp protection: ", NamedTextColor.YELLOW, PLAYER_DATA.PVP_PROTECTION_TIMER),
    // Hcf end
    // Cubecore start
    GAPPLE(2, "§lgolden apple§r: ", NamedTextColor.LIGHT_PURPLE, PLAYER_DATA.GAPPLE_CD),
    ANTIDOTE_MILK(19, "§lantidote milk§r: ", NamedTextColor.WHITE, PLAYER_DATA.ANTIDOTE_MILK_CD),
    BARD_SUGAR(6, "§lbard sugar§r: ", NamedTextColor.LIGHT_PURPLE, PLAYER_DATA.SUGAR_CD),
    BARD_FEATHER(6, "§lbard feather§r: ", NamedTextColor.LIGHT_PURPLE, PLAYER_DATA.FEATHER_CD),
    BARD_MEMBRANE(6, "§lbard membrane§r: ", NamedTextColor.LIGHT_PURPLE, PLAYER_DATA.MEMBRANE_CD),
    BARD_REGEN(6, "§lbard regen§r: ", NamedTextColor.LIGHT_PURPLE, PLAYER_DATA.REGEN_CD),
    BARD_INVIS(6, "§lbard invis§r: ", NamedTextColor.LIGHT_PURPLE, PLAYER_DATA.INVIS_CD),
    BARD_FRES(6, "§lbard fres§r: ", NamedTextColor.LIGHT_PURPLE, PLAYER_DATA.FRES_CD),
    BARD_WATER_BREATHING(6, "§lbard water-breathing§r: ", NamedTextColor.LIGHT_PURPLE, PLAYER_DATA.WATER_CD),
    BARD_WHEAT(6, "§lbard wheat§r: ", NamedTextColor.LIGHT_PURPLE, PLAYER_DATA.WHEAT_CD),
    BARD_HASTE(6, "§lbard haste§r: ", NamedTextColor.LIGHT_PURPLE, PLAYER_DATA.HASTE_CD),
    BARD_STRENGTH(6, "§lbard strength§r: ", NamedTextColor.LIGHT_PURPLE, PLAYER_DATA.STRENGTH_CD),
    BARD_RESISTANCE(6, "§lbard resistance§r: ", NamedTextColor.LIGHT_PURPLE, PLAYER_DATA.RESISTANCE_CD),
    BARD_MELON(6, "§lbard melon§r: ", NamedTextColor.LIGHT_PURPLE, PLAYER_DATA.MELON_CD),
    BARD_WEAKNESS(6, "§lbard weakness§r: ", NamedTextColor.LIGHT_PURPLE, PLAYER_DATA.WEAKNESS_CD),
    BARD_POISON(6, "§lbard poison§r: ", NamedTextColor.LIGHT_PURPLE, PLAYER_DATA.POISON_CD),
    BARD_SLOWNESS(6, "§lbard slowness§r: ", NamedTextColor.LIGHT_PURPLE, PLAYER_DATA.SLOWNESS_CD),
    BARD_WITHER(6, "§lbard wither§r: ", NamedTextColor.LIGHT_PURPLE, PLAYER_DATA.WITHER_CD),
    BARD_HUNGER(6, "§lbard hunger§r: ", NamedTextColor.LIGHT_PURPLE, PLAYER_DATA.HUNGER_CD),
    BARD_FATIGUE(6, "§lbard fatigue§r: ", NamedTextColor.LIGHT_PURPLE, PLAYER_DATA.FATIGUE_CD),
    BARD_SLOW_FALLING(6, "§lbard slow-falling§r: ", NamedTextColor.LIGHT_PURPLE, PLAYER_DATA.FALL_CD),
    // Cubecore end
    COMBAT(0, "§lcombat§r: ", NamedTextColor.YELLOW, PLAYER_DATA.COMBAT_TAG),
    MOVEMENT(1, "§lmovement§r: ", NamedTextColor.LIGHT_PURPLE, PLAYER_DATA.MOVEMENT_CD),
    OPPLE(20, "§lenchanted golden apple§r: ", NamedTextColor.WHITE, PLAYER_DATA.OPPLE_CD),
    TOTEM(30, "§ltotem of undying§r: ", NamedTextColor.WHITE, PLAYER_DATA.TOTEM_CD);
    public final int score;
    public final String string;
    public final NamedTextColor color;
    public final TableField<PlayerDataRecord, Integer> sqliteColumn;
    ScoreboardData(int score, String string, NamedTextColor color, TableField<PlayerDataRecord, Integer> sqliteColumn) {
        this.score = score;
        this.string = string;
        this.color = color;
        this.sqliteColumn = sqliteColumn;
    }
    public static final String SCOREBOARD_STRING = GAMEMODE_NAME + ".potpissers.com";
}

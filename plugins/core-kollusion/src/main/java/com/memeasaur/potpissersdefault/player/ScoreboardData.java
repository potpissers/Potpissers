package com.memeasaur.potpissersdefault.player;

import com.memeasaur.database.sqlite.tables.records.PlayerDataRecord;
import org.jooq.TableField;
import static com.memeasaur.database.sqlite.Tables.PLAYER_DATA;
import net.kyori.adventure.text.format.NamedTextColor;
import static com.memeasaur.potpissersdefault.server.ServerState.GAMEMODE_NAME;

public enum ScoreboardData {

    // Kollusion start
    SPEED_POT(2, "§lspeed potion§r: ", NamedTextColor.YELLOW, PLAYER_DATA.SPEED_POT_CD),
    SHEARS(3, "§lshears§r: ", NamedTextColor.YELLOW, PLAYER_DATA.SHEAR_CD),
    // Kollusion end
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

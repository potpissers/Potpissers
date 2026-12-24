package com.memeasaur.potpissersdefault.player;

import org.jooq.exception.DataAccessException;
import static com.memeasaur.database.sqlite.Tables.PLAYER_DATA;
import static com.memeasaur.potpissersdefault.Util.Serialization.SQL.Methods.sqlite;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scoreboard.Scoreboard;
import static com.memeasaur.potpissersdefault.player.ScoreboardData.*;
import static com.memeasaur.potpissersdefault.Util.Constants.Claim.Constants.SPAWN_CLAIM;
import static com.memeasaur.potpissersdefault.player.CombatMethods.*;
import static com.memeasaur.potpissersdefault.Util.Serialization.IO.Methods.handlePotpissersExceptions;
import static com.memeasaur.potpissersdefault.server.ServerState.plugin;

public class PvpProtection {
    public static void handlePvpProtectionTimer(PlayerData data, int timer) {
        data.pvpProtectionTimer = Math.max(timer, data.pvpProtectionTimer);

        if (data.pvpProtectionTimerTask == null || data.pvpProtectionTimerTask.isCancelled())
            data.pvpProtectionTimerTask = new BukkitRunnable() {
                @Override
                public void run() {
                    Scoreboard scoreboard = getScoreboard(data.uuid);
                    if (data.pvpProtectionTimer == 0) {
                        if (scoreboard != null)
                            scoreboard.getObjective(SCOREBOARD_STRING).getScore(PVP_PROTECTION.name()).resetScore();
                        cancel();
                    } else if (!data.currentClaim.equals(SPAWN_CLAIM)) {
                        data.pvpProtectionTimer--;

                        if (scoreboard != null)
                            doScoreboardNumbers(scoreboard, PVP_PROTECTION, data.pvpProtectionTimer);
                    }
                    savePvpProtectionTimer(data);
                }
            }.runTaskTimer(plugin, 0L, 20L);
    }
    public static final PvpTimerSaves PVP_TIMER_SAVES = new PvpTimerSaves((sqliteId, timer) -> {
        try {
            sqlite().update(PLAYER_DATA)
                    .set(PLAYER_DATA.PVP_PROTECTION_TIMER, timer)
                    .where(PLAYER_DATA.USER_ID.eq(sqliteId))
                    .execute();
        } catch (DataAccessException e) {
            handlePotpissersExceptions(null, e);
        }
    });
    public static void savePvpProtectionTimer(PlayerData data) {
        PVP_TIMER_SAVES.save(data.uuid, data.sqliteId, data.pvpProtectionTimer);
    }
}

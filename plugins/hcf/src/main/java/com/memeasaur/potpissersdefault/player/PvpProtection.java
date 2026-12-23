package com.memeasaur.potpissersdefault.player;

import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scoreboard.Scoreboard;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import static com.memeasaur.potpissersdefault.player.ScoreboardData.*;
import static com.memeasaur.potpissersdefault.PotpissersDefault.*;
import static com.memeasaur.potpissersdefault.Util.Claim.Constants.SPAWN_CLAIM;
import static com.memeasaur.potpissersdefault.player.CombatMethods.*;
import static com.memeasaur.potpissersdefault.Util.Serialization.IO.Methods.handlePotpissersExceptions;
import static com.memeasaur.potpissersdefault.server.ServerState.plugin;
import static com.memeasaur.potpissersdefault.server.ServerState.SQLITE_POOL;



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
        try (Connection connection = SQLITE_POOL.getConnection(); PreparedStatement preparedStatement = connection.prepareStatement("UPDATE player_data SET pvp_protection_timer = ? WHERE user_id = ?")) {
            preparedStatement.setInt(1, timer);
            preparedStatement.setInt(2, sqliteId);
            preparedStatement.executeUpdate();
        } catch (SQLException e) {
            handlePotpissersExceptions(null, e);
        }
    });
    public static void savePvpProtectionTimer(PlayerData data) {
        PVP_TIMER_SAVES.save(data.uuid, data.sqliteId, data.pvpProtectionTimer);
    }
}

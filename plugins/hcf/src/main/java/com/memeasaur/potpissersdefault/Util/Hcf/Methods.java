package com.memeasaur.potpissersdefault.Util.Hcf;

import com.memeasaur.potpissersdefault.Classes.PlayerData;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scoreboard.Scoreboard;

import java.util.concurrent.CompletableFuture;

import static com.memeasaur.potpissersdefault.Classes.ScoreboardData.*;
import static com.memeasaur.potpissersdefault.PotpissersDefault.*;
import static com.memeasaur.potpissersdefault.Util.Claim.Constants.SPAWN_CLAIM;
import static com.memeasaur.potpissersdefault.Util.Combat.Methods.*;
import static com.memeasaur.potpissersdefault.Util.Serialization.SQL.Sqlite.Methods.fetchUpdatePlayerDataIntVoid;

public class Methods {
    public static void handlePvpProtectionTimer(PlayerData data, int timer) {
        data.pvpProtectionTimer = Math.max(timer, data.pvpProtectionTimer);

        if (data.pvpProtectionTimerTask == null || data.pvpProtectionTimerTask.isCancelled())
            data.pvpProtectionTimerTask = new BukkitRunnable() {
                CompletableFuture<Void> savePvpProtectionTimerQuery = fetchUpdatePlayerDataIntVoid("pvp_protection_timer", data.pvpProtectionTimer, data.sqliteId);

                @Override
                public void run() {
                    Scoreboard scoreboard = getScoreboard(data.uuid);
                    if (data.pvpProtectionTimer == 0) {
                        if (scoreboard != null)
                            scoreboard.getObjective(SCOREBOARD_STRING).getScore(PVP_PROTECTION.name()).resetScore();

                        savePvpProtectionTimerQuery.thenRun(() ->
                                fetchUpdatePlayerDataIntVoid("pvp_protection_timer", data.pvpProtectionTimer, data.sqliteId));
                        cancel();
                    } else {
                        if (!data.currentClaim.equals(SPAWN_CLAIM)) {
                            data.pvpProtectionTimer--;

                            if (scoreboard != null)
                                doScoreboardNumbers(scoreboard, PVP_PROTECTION, data.pvpProtectionTimer);
                        }
                        if (savePvpProtectionTimerQuery.isDone())
                            savePvpProtectionTimerQuery = fetchUpdatePlayerDataIntVoid("pvp_protection_timer", data.pvpProtectionTimer, data.sqliteId);
                    }
                }
            }.runTaskTimer(plugin, 0L, 20L);
    }
}

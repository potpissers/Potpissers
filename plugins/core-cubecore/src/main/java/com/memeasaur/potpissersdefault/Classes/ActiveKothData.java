package com.memeasaur.potpissersdefault.Classes;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

import java.sql.Types;
import java.util.UUID;

import static com.memeasaur.potpissersdefault.Classes.AbstractPartyData.executeNetworkPartyMessage;
import static com.memeasaur.potpissersdefault.Classes.AbstractPartyData.fetchNonnullPartyName;
import static com.memeasaur.potpissersdefault.Classes.ScoreboardData.SCOREBOARD_STRING;
import static com.memeasaur.potpissersdefault.PotpissersDefault.*;
import static com.memeasaur.potpissersdefault.PotpissersDefault.playerLoggerCache;
import static com.memeasaur.potpissersdefault.Util.Cubecore.Methods.CombatUtils.handleKothCapture;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Methods.Component.*;
import static com.memeasaur.potpissersdefault.Util.Serialization.IO.Methods.handlePotpissersExceptions;
import static com.memeasaur.potpissersdefault.Util.Serialization.SQL.Methods.fetchPgCallNonnullT;
import static com.memeasaur.potpissersdefault.Util.Serialization.SQL.Methods.fetchQueryVoid;

public class ActiveKothData {
    private final UUID playerUUID;
    private final String name;
    private final BukkitTask task;
    private final Integer postgresId;
    private int currentTimer;
    private int currentMaxTimer;
    public ActiveKothData(PlayerData data, Player p, String kothName, int initialMaxTimer, Integer postgresId) {
        if (data.getActiveMutableParty()[0] instanceof AbstractPartyData party)
            executeNetworkPartyMessage(party.uuid, fetchNonnullPartyName(party.uuid), getFocusComponent(p.getName() + " has started capping " + kothName));
        else
            p.sendMessage(getConsoleComponent("started capping " + kothName));
        Bukkit.broadcast(getConsoleComponent("? has started capping " + kothName));

        this.name = kothName;
        this.currentMaxTimer = initialMaxTimer;
        this.postgresId = postgresId;

        this.playerUUID = data.uuid;
        task = new BukkitRunnable() {
            @Override
            public void run() {
                // TODO -> continuously query data updates
                currentTimer++;
                doScoreboardUpdate();
                if (currentTimer >= currentMaxTimer) {
                    fetchPgCallNonnullT("{? = call update_successful_koth_capture_return_loot_factor(?, ?)}", Types.INTEGER, new Object[]{data.getNullableFaction() instanceof FactionData faction ? faction.uuid : null, postgresId}, Integer.class)
                            .thenAccept(lootFactor -> {
                                try {
                                    handleKothCapture(data, lootFactor, Bukkit.getPlayer(playerUUID) instanceof Player player ? player : playerLoggerCache.get(playerUUID), name);
                                    for (Player player : Bukkit.getOnlinePlayers()) {
                                        Scoreboard scoreboard = player.getScoreboard();
                                        String teamString = name + ": ";
                                        if (scoreboard.getTeam(teamString) instanceof Team team) {
                                            team.unregister();
                                            scoreboard.getObjective(SCOREBOARD_STRING).getScore(teamString).resetScore();
                                        }
                                    }
                                } catch (Exception e) {
                                    handlePotpissersExceptions(null, e);
                                }
                            });
                    cancel();
                }
            }
        }.runTaskTimer(plugin, 20L, 20L);

        data.activeKothData = this;
    }
    public void doKnock(PlayerData data, Player knocker) {
        task.cancel();
        currentTimer = 0;
        doScoreboardUpdate();
        data.activeKothData = null;
        Bukkit.broadcast(getNormalComponent(this.name + " has been knocked" + (knocker != null ? " by " + knocker.getName() : "")));
        fetchQueryVoid(POSTGRES_POOL, "call update_knocked_koth_user_uuid(?, ?)", new Object[]{playerUUID, postgresId});
    }
    private void doScoreboardUpdate() {
        int visibleTimer = currentMaxTimer - currentTimer;
        if (Bukkit.getPlayer(playerUUID) instanceof Player capper)
            capper.sendActionBar(Component.text(visibleTimer));
        for (Player player : Bukkit.getOnlinePlayers()) {
            Scoreboard scoreboard = player.getScoreboard();
            String teamString = name + ": ";
            if (scoreboard.getTeam(teamString) == null) {
                scoreboard.registerNewTeam(teamString).addEntry(teamString);
                scoreboard.getObjective(SCOREBOARD_STRING).getScore(teamString).setScore(50);
            }
            scoreboard.getTeam(teamString).suffix(Component.text(visibleTimer));
        }
    }
}

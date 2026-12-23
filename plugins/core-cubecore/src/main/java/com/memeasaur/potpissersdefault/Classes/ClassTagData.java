package com.memeasaur.potpissersdefault.Classes;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scoreboard.Scoreboard;

import java.util.UUID;

import static com.memeasaur.potpissersdefault.Classes.TeamType.*;
import static com.memeasaur.potpissersdefault.PotpissersDefault.plugin;
import static com.memeasaur.potpissersdefault.Util.Constants.Cubecore.Cooldowns.CLASS_HIT_TIMER;

public class ClassTagData {
    public int tagLevel;
    public int taskTimer;

    public ClassTagData(int tagLevel, PlayerData taggedData, PlayerData taggerData, Player taggedPlayer, Player taggerPlayer) {
        this.tagLevel = tagLevel;
        this.taskTimer = CLASS_HIT_TIMER;

        if (!taggedData.getIsArgTaggingMe(taggerData)) {
            if (taggerData.getNullableFaction() instanceof FactionData factionData)
                factionData.getOnlineRosterPlayerStream()
                        .forEach(player -> {
                            Scoreboard scoreboard = player.getScoreboard();
                            scoreboard.getTeam(TeamType.valueOf(scoreboard.getPlayerTeam(taggedPlayer).getName()).taggedTeamName).addPlayer(taggedPlayer);
                        });
            else {
                Scoreboard scoreboard = taggerPlayer.getScoreboard();
                scoreboard.getTeam(TeamType.valueOf(scoreboard.getPlayerTeam(taggedPlayer).getName()).taggedTeamName).addPlayer(taggedPlayer);
            }
        }

        new BukkitRunnable() {
            @Override
            public void run() {
                if (taskTimer > 0)
                    taskTimer--;
                if (taskTimer == 0) {
                    taggedData.removeIncomingClassTag(taggerData);

                    if (!taggedData.getIsArgTaggingMe(taggerData) && Bukkit.getPlayer(taggedData.uuid) instanceof Player taggedPlayer) {
                        FactionData nullableTaggedFactionData = taggedData.getNullableFaction();
                        UUID taggedActivePartyUUID = taggedData.getActiveMutableParty()[0] instanceof AbstractPartyData abstractPartyData ? abstractPartyData.uuid : null;

                        final String teamName;
                        if (taggerData.getNullableFaction() instanceof FactionData factionData) {
                            if (factionData == nullableTaggedFactionData)
                                teamName = TEAMMATE.name();
                            else if (factionData.allyCache.contains(taggedActivePartyUUID))
                                teamName = ALLY.name();
                            else if (factionData.enemyCache.contains(taggedActivePartyUUID))
                                teamName = ENEMY.name();
                            else if (nullableTaggedFactionData instanceof FactionData factionData1 && factionData1.getIsAbsolutelyRiskingRaidable())
                                teamName = NEUTRAL.name();
                            else
                                teamName = SOLO.name();

                            factionData.getOnlineRosterPlayerStream()
                                    .forEach(player -> {
                                        Scoreboard scoreboard = player.getScoreboard();
                                        String taggedPlayerTeamName = scoreboard.getPlayerTeam(taggedPlayer).getName();
                                        if (taggedPlayerTeamName.equals(FOCUS.taggedTeamName))
                                            scoreboard.getTeam(FOCUS.name()).addPlayer(taggedPlayer);
                                        else if (!taggedPlayerTeamName.equals(FOCUS.name()))
                                            player.getScoreboard().getTeam(teamName).addPlayer(taggedPlayer);
                                    });
                        }
                        else if (Bukkit.getPlayer(taggerData.uuid) instanceof Player player) {
                            Scoreboard scoreboard = player.getScoreboard();
                            String taggedPlayerTeamName = scoreboard.getPlayerTeam(taggedPlayer).getName();
                            if (taggedPlayerTeamName.equals(FOCUS.taggedTeamName))
                                scoreboard.getTeam(FOCUS.name()).addPlayer(taggedPlayer);
                            else if (!taggedPlayerTeamName.equals(FOCUS.name())) {
                                if (nullableTaggedFactionData instanceof FactionData factionData && factionData.getIsAbsolutelyRiskingRaidable())
                                    teamName = NEUTRAL.name();
                                else
                                    teamName = SOLO.name();
                                scoreboard.getTeam(teamName).addPlayer(taggedPlayer);
                            }
                        }
                    }

                    cancel();
                }
            }
        }.runTaskTimer(plugin, 20L, 20L);
    }
}

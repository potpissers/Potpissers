package com.memeasaur.potpissersdefault.Classes;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.*;

import org.bukkit.scoreboard.*;

import java.util.UUID;

import static com.memeasaur.potpissersdefault.PotpissersDefault.*;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Constants1.*;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Methods.Component.*;
import static com.memeasaur.potpissersdefault.Util.Serialization.IO.Methods.handlePotpissersExceptions;
import static com.memeasaur.potpissersdefault.Util.Serialization.SQL.Methods.*;
import static com.memeasaur.potpissersdefault.Util.Serialization.SQL.Postgres.Methods.fetchChatRankName;
import static com.memeasaur.potpissersdefault.Util.Serialization.SQL.Postgres.Methods.fetchNullableChatPrefix;
import static com.memeasaur.potpissersdefault.Util.Serialization.SQL.Sqlite.Constants.*;

public class PlayerData extends BasePlayerData {
    // Reverted opple start
    public final ScoreboardTimer oppleTimer;
    public final ScoreboardTimer totemTimer;
    // Reverted opple end

    PlayerData(UUID uuid, HashMap<String, Object> resultDict, Player p, String playerAddress) {
        super(uuid, resultDict, p, playerAddress);
        sendDiscordLink(p);
        resumeCombatTag();
        // Reverted opple start
        this.oppleTimer = new ScoreboardTimer(ScoreboardData.OPPLE, (int) resultDict.get("opple_cd"), 0, this, uuid, sqliteId);
        this.totemTimer = new ScoreboardTimer(ScoreboardData.TOTEM, (int) resultDict.get("totem_cd"), 0, this, uuid, sqliteId);
        // Reverted opple end
        // Nameplates start
        Scoreboard scoreboard = p.getScoreboard();
        for (Map.Entry<String, NamedTextColor> entry : CHAT_RANK_COLORS.entrySet()) {
            String chatRankName = entry.getKey();
            NamedTextColor chatRankColor = entry.getValue();

            scoreboard.registerNewTeam(chatRankName).color(chatRankColor);

            // Hub nameplates start
            for (ChatPrefix chatPrefix : ChatPrefix.values()) {
                Team team = scoreboard.registerNewTeam(chatPrefix.name() + chatRankName);
                team.color(chatRankColor);
                team.prefix(Component.text("<", NamedTextColor.WHITE).append(chatPrefix.component).append(Component.text("> ", NamedTextColor.WHITE)));
            }
            // Hub nameplates end
        }
        fetchChatRankName(uuid)
                .thenAccept(chatRankName -> {
                    try {

                        // Hub nameplates start
                        fetchNullableChatPrefix(uuid)
                                .thenAccept(nullableChatPrefix -> {
                                    String teamName = nullableChatPrefix != null
                                            ? nullableChatPrefix + chatRankName
                                            : chatRankName;
                                    for (Player playerIteration : Bukkit.getOnlinePlayers()) {
                                        playerIteration.getScoreboard().getTeam(teamName).addPlayer(p);
                                        scoreboard.getTeam(playerIteration.getScoreboard().getEntityTeam(playerIteration).getName()).addPlayer(playerIteration);
                                    }
                                });
                        // Hub nameplates end
                    } catch (Exception ex) {
                        handlePotpissersExceptions(null, ex);
                    }
                });
        // Nameplates end
        upsertOnlinePlayer(p);
    }
}

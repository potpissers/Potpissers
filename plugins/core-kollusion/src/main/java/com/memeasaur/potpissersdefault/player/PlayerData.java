package com.memeasaur.potpissersdefault.player;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import org.bukkit.Material;
import org.bukkit.potion.PotionEffect;
import org.bukkit.scoreboard.*;
import java.util.UUID;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Constants1.*;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Methods.Component.*;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Methods.Component.getDangerComponent;
import static com.memeasaur.potpissersdefault.Util.Serialization.IO.Methods.handlePotpissersExceptions;
import static com.memeasaur.potpissersdefault.Util.Serialization.SQL.Methods.*;
import static com.memeasaur.potpissersdefault.Util.Serialization.SQL.Postgres.Methods.fetchChatRankName;
import java.sql.*;
import static com.memeasaur.potpissersdefault.PotpissersDefault.*;
import static com.memeasaur.potpissersdefault.Util.Crypto.*;
import java.util.HashMap;
import java.util.Map;
import static org.bukkit.event.entity.EntityPotionEffectEvent.Cause.*;
import org.bukkit.event.entity.*;
import org.bukkit.*;
import static org.bukkit.potion.PotionEffectType.*;
import org.bukkit.entity.*;
import static com.memeasaur.potpissersdefault.player.CombatMethods.*;
import org.bukkit.scoreboard.Scoreboard;
import static com.memeasaur.potpissersdefault.Util.Kollusion.Methods.*;
import static com.memeasaur.potpissersdefault.hooks.ModeHooks.*;
import static com.memeasaur.potpissersdefault.server.ServerState.POSTGRESQL_SERVER_ID;





public class PlayerData extends BasePlayerData {
    // Reverted opple start
    public final ScoreboardTimer oppleTimer;
    public final ScoreboardTimer totemTimer;
    // Reverted opple end

    // Kollusion start
    public final ScoreboardTimer speedPotTimer;
    public final ScoreboardTimer shearTimer;
    public float hydrationExhaustion;
    public Integer zombieSicknessTimer;
    public Set<int[]> bleedingTimers = Collections.newSetFromMap(new WeakHashMap<>());
    public Set<int[]> sugarSlownessTimers = Collections.newSetFromMap(new WeakHashMap<>());

    public transient EnumSet<Material> currentHealKitBuffs = EnumSet.noneOf(Material.class);
    public transient Integer currentHealKitBuffsTimer = null;
    public transient PotionEffect shulkerSlowness = null;
    // Kollusion end

    PlayerData(UUID uuid, HashMap<String, Object> resultDict, Player p, String playerAddress) {
        super(uuid, resultDict, p, playerAddress);

        // Kollusion start
        this.speedPotTimer = new ScoreboardTimer(ScoreboardData.SPEED_POT, (int) resultDict.get("speed_pot_cd"), null, this, uuid, sqliteId);
        this.shearTimer = new ScoreboardTimer(ScoreboardData.SHEARS, (int) resultDict.get("shear_cd"), null, this, uuid, sqliteId);
        this.zombieSicknessTimer = (Integer) resultDict.getOrDefault("zombie_sickness_timer", null);
        this.hydrationExhaustion = ((Double) resultDict.get("hydration_exhaustion")).floatValue();

//        for (int timer : (int[]) resultDict.get("bleeding_timers"))
//            bleedingTimers.add(new int[]{timer});
//
//        for (int timer : (int[]) resultDict.get("sugar_slowness_timers"))
//            sugarSlownessTimers.add(new int[]{timer}); // TODO impl
        // Kollusion end

        sendDiscordLink(p);
        resumeCombatTag();
        // Reverted opple start
        this.oppleTimer = speedPotTimer; // Kollusion
        this.totemTimer = speedPotTimer; // Kollusion
        // Reverted opple end
        // Nameplates start
        Scoreboard scoreboard = p.getScoreboard();
        for (Map.Entry<String, NamedTextColor> entry : CHAT_RANK_COLORS.entrySet()) {
            String chatRankName = entry.getKey();
            NamedTextColor chatRankColor = entry.getValue();

            scoreboard.registerNewTeam(chatRankName).color(chatRankColor);

            // Kollusion start
//            // Hub nameplates start
//            for (ChatPrefix chatPrefix : ChatPrefix.values()) {
//                Team team = scoreboard.registerNewTeam(chatPrefix.name() + chatRankName);
//                team.color(chatRankColor);
//                team.prefix(Component.text("<", NamedTextColor.WHITE).append(chatPrefix.component).append(Component.text("> ", NamedTextColor.WHITE)));
//            }
//            // Hub nameplates end
            {
                Team team = scoreboard.registerNewTeam(chatRankName + "BANDIT");
                team.color(chatRankColor);
                team.suffix(getDangerComponent(" [").append(Component.text("bandit", NamedTextColor.WHITE).append(Component.text("]", NamedTextColor.RED))));
            }
            {
                Team team = scoreboard.registerNewTeam(chatRankName + "RED_BANDIT");
                team.color(chatRankColor);
                team.suffix(getDangerComponent(" [bandit]"));
            }
            // Kollusion end
        }

        // Kollusion start
        CompletableFuture<Integer> futureKillStreak = fetchCurrentKillStreak();
        CompletableFuture<Boolean> futureIsBandit = fetchUserIsBandit(uuid, p.getAddress().getAddress().getHostAddress());
        // Kollusion end
        fetchChatRankName(uuid)
                .thenAccept(chatRankName -> {
                    try {

                        // Hub nameplates start
                        // Kollusion start // TODO -> use donation badge prefix
//                        fetchNullableChatPrefix(uuid)
//                                .thenAccept(nullableChatPrefix -> {
//                                    String teamName = nullableChatPrefix != null
//                                            ? nullableChatPrefix + chatRankName
//                                            : chatRankName;
//                                    for (Player playerIteration : Bukkit.getOnlinePlayers()) {
//                                        playerIteration.getScoreboard().getTeam(teamName).addPlayer(p);
//                                        scoreboard.getTeam(playerIteration.getScoreboard().getEntityTeam(playerIteration).getName()).addPlayer(playerIteration);
//                                    }
//                                });
                        futureIsBandit
                                .thenAccept(isBandit -> (isBandit
                                        ? futureKillStreak
                                        .thenCompose(killStreak -> {
                                            if (killStreak < 5)
                                                return CompletableFuture.completedFuture(chatRankName + "BANDIT");
                                            else
                                                return CompletableFuture.completedFuture(chatRankName + "RED_BANDIT");
                                        })
                                        : CompletableFuture.completedFuture(chatRankName))
                                        .thenAccept(nameTagTeam -> {
                                            for (Player playerIteration : Bukkit.getOnlinePlayers()) {
                                                playerIteration.getScoreboard().getTeam(nameTagTeam).addPlayer(p);
                                                scoreboard.getTeam(playerIteration.getScoreboard().getEntityTeam(playerIteration).getName()).addPlayer(playerIteration);
                                            }
                                        }));
                        // Kollusion end
                        // Hub nameplates end
                    } catch (Exception ex) {
                        handlePotpissersExceptions(null, ex);
                    }
                });
        // Nameplates end
        upsertOnlinePlayer(p);
    }

    public static CompletableFuture<Boolean> fetchUserIsBandit(UUID uuid, String address) {
        return fetchPgCallNonnullT("{? = CALL get_user_is_bandit(?, ?, ?)}", Types.BOOLEAN, new Object[]{uuid, POSTGRESQL_SERVER_ID, getHmacBytes(CURRENT_BANDITS_IP_HMAC_KEY, address)}, Boolean.class);
    }
}

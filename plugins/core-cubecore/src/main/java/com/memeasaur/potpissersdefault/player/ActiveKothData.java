package com.memeasaur.potpissersdefault.player;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;
import java.sql.Types;
import java.util.UUID;
import static com.memeasaur.potpissersdefault.player.AbstractPartyData.executeNetworkPartyMessage;
import static com.memeasaur.potpissersdefault.player.AbstractPartyData.fetchNonnullPartyName;
import static com.memeasaur.potpissersdefault.player.ScoreboardData.SCOREBOARD_STRING;
import static com.memeasaur.potpissersdefault.PotpissersDefault.*;
import static com.memeasaur.potpissersdefault.player.PlayerCaches.playerLoggerCache;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Methods.Component.*;
import static com.memeasaur.potpissersdefault.Util.Serialization.IO.Methods.handlePotpissersExceptions;
import static com.memeasaur.potpissersdefault.Util.Serialization.SQL.Methods.fetchPgCallNonnullT;
import static com.memeasaur.potpissersdefault.Util.Serialization.SQL.Methods.fetchQueryVoid;
import org.bukkit.*;
import java.sql.*;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import static com.memeasaur.potpissersdefault.player.FactionData.*;
import static com.memeasaur.potpissersdefault.Util.Serialization.SQL.Methods.*;
import org.bukkit.entity.Item;
import org.bukkit.entity.Piglin;
import org.bukkit.inventory.ItemStack;
import static com.memeasaur.potpissersdefault.player.AbstractPartyData.*;
import static com.memeasaur.potpissersdefault.Util.Serialization.IO.Methods.*;
import java.util.List;
import java.util.ArrayList;
import org.bukkit.entity.*;
import org.bukkit.entity.LivingEntity;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import static org.bukkit.event.entity.EntityPotionEffectEvent.Cause.*;
import static org.bukkit.potion.PotionEffectType.*;
import static com.memeasaur.potpissersdefault.player.CombatMethods.handleGivePlayerItem;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Methods.Component.getNormalComponent;
import org.bukkit.event.entity.*;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Methods.Component.getConsoleComponent;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Methods.Component.getFocusComponent;
import static com.memeasaur.potpissersdefault.player.CombatMethods.*;
import org.bukkit.block.*;
import static com.memeasaur.potpissersdefault.Util.CubecoreClasses.Utils.*;
import static com.memeasaur.potpissersdefault.loot.LootTableType.SUPPLY_DROP;
import static com.memeasaur.potpissersdefault.hooks.ModeHooks.*;
import com.memeasaur.potpissersdefault.loot.LootTableType;
import static com.memeasaur.potpissersdefault.server.ServerState.plugin;
import static com.memeasaur.potpissersdefault.server.ServerState.POSTGRES_POOL;
import static com.memeasaur.potpissersdefault.player.PlayerCaches.loggerDataCache;
import static com.memeasaur.potpissersdefault.loot.LootTables.getLootTableLoot;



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

    public static void handleGivePiglinLoggerItem(LoggerData loggerData, ItemStack itemStack, Piglin piglin) {
        ItemStack[] playerInventory = loggerData.playerInventory;
        for (int i = 0; i < playerInventory.length; i++)
            if (playerInventory[i] == null || playerInventory[i].getType().isAir()) {
                playerInventory[i] = itemStack;
                return;
            }
        // else
        Item item = piglin.getWorld().dropItem(piglin.getEyeLocation(), itemStack);
        item.setVelocity(piglin.getLocation().getDirection().multiply(0.3));
    }
    public static void handleKothCapture(PlayerData data, int lootFactor, LivingEntity capper, String capName) {
        data.activeKothData = null;
        AbstractPartyData party = data.getActiveMutableParty()[0];
        CompletableFuture<String> futurePartyName = party != null
                ? fetchNonnullPartyName(party.uuid)
                : CompletableFuture.completedFuture(null);

        List<ItemStack> kothLoot = new ArrayList<>();
        for (int i = lootFactor; i > 0; i--) {
            kothLoot.addAll(getLootTableLoot(1, 1, SUPPLY_DROP));
            LootTableType.addVariantKothLoot(kothLoot);
        }

        Component kothLootComponent = getFocusComponent("loot: ");
        boolean isFirst = true;
        for (ItemStack is : kothLoot) {
            if (!isFirst)
                kothLootComponent = kothLootComponent.append(Component.text(", "));
            kothLootComponent = kothLootComponent.append(is.displayName());
            if (capper instanceof Player player)
                handleGivePlayerItem(player.getInventory(), player, is);
            else {
                Piglin piglin = (Piglin) capper;
                handleGivePiglinLoggerItem(loggerDataCache.get(piglin), is, piglin);
            }
            isFirst = false;
        }

        final Component finalKothLootComponent = kothLootComponent;
        futurePartyName
                .thenAccept(partyName ->
                        Bukkit.broadcast(getFocusComponent(capName + " has been captured by " + partyName + "'s " + capper.getName() + ". ").append(finalKothLootComponent)));
        for (Player player : capper.getLocation().getNearbyPlayers(15))
            player.sendActionBar(getFocusComponent(capper.getName() + " has captured " + capName));
        capper.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING, 600, 0));
    }
}

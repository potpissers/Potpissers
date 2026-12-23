package com.memeasaur.potpissersdefault.player;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scoreboard.Scoreboard;
import javax.annotation.Nullable;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import static com.memeasaur.potpissersdefault.player.ScoreboardData.*;
import static com.memeasaur.potpissersdefault.PotpissersDefault.*;
import static com.memeasaur.potpissersdefault.mode.ModeConstants.KNOCKBACK_CD;
import static com.memeasaur.potpissersdefault.player.Timer.handleScoreboardTimer;
import static com.memeasaur.potpissersdefault.Util.Serialization.SQL.Sqlite.Methods.fetchUpdatePlayerDataIntVoid;
import org.bukkit.*;
import org.bukkit.event.Cancellable;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import java.util.List;
import java.util.UUID;
import static com.memeasaur.potpissersdefault.player.PlayerCaches.playerDataCache;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Constants1.*;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Methods.Component.getDangerComponent;
import static org.bukkit.potion.PotionEffectType.*;
import static org.bukkit.potion.PotionEffectType.SLOW_FALLING;
import static com.memeasaur.potpissersdefault.mode.ModeConstants.OPPLE_CD;
import static com.memeasaur.potpissersdefault.mode.ModeConstants.TICK_OPPLE_CD;
import static com.memeasaur.potpissersdefault.mode.ModeConstants.TOTEM_CD;
import static com.memeasaur.potpissersdefault.mode.ModeConstants.TICK_TOTEM_CD;
import static com.memeasaur.potpissersdefault.Listeners.PlayerItemConsumeListener.*;
import static com.memeasaur.potpissersdefault.server.ServerState.plugin;





public class CombatMethods {
    // Combat tag start
    public static void handleCombatTag(PlayerData data, int tagLength) {
        if (data.combatTag > 0)
            data.combatTag = Math.max(data.combatTag, tagLength);
        else {
            data.combatTag = tagLength;

            Scoreboard scoreboard = getScoreboard(data.uuid);
            if (scoreboard != null)
                doScoreboardNumbers(scoreboard, COMBAT, data.combatTag);

            new BukkitRunnable() {
                CompletableFuture<Void> saveCombatTagQuery = fetchUpdatePlayerDataIntVoid("combat_tag", data.combatTag, data.sqliteId);
                final UUID uuid = data.uuid;
                @Override
                public void run() {
                    if (data.combatTag > 0)
                        data.combatTag--;

                    Scoreboard scoreboard = getScoreboard(uuid);
                    if (scoreboard != null)
                        doScoreboardNumbers(scoreboard, COMBAT, data.combatTag);

                    if (data.combatTag == 0) {
                        // timers check TODO ?
//                        currentlyTaggedPlayers.remove(data.uuid);
                        if (Bukkit.getPlayer(uuid) instanceof Player player)
                            data.spawnGlassLocations.forEach(location ->
                                    player.sendBlockChange(location, location.getBlock().getBlockData()));
                        data.spawnGlassLocations.clear();

                        saveCombatTagQuery
                                .thenRun(() -> fetchUpdatePlayerDataIntVoid("combat_tag", data.combatTag, data.sqliteId));

                        if (scoreboard != null)
                            scoreboard.getObjective(SCOREBOARD_STRING).getScore(COMBAT.string).resetScore();
                        cancel();
                    }
                    else if (saveCombatTagQuery.isDone())
                        saveCombatTagQuery = fetchUpdatePlayerDataIntVoid("combat_tag", data.combatTag, data.sqliteId);
                }
            }.runTaskTimer(plugin, 20L, 20L);
        }
    }
    @Nullable
    public static Scoreboard getScoreboard(UUID uuid) {
        Player player = Bukkit.getPlayer(uuid);
        return player != null ? player.getScoreboard() : null;
    }
    public static void doScoreboardNumbers(Scoreboard scoreboard, ScoreboardData scoreboardData, int number) {
        scoreboard.getObjective(SCOREBOARD_STRING).getScore(scoreboardData.string).setScore(scoreboardData.score);
        if (number >= 60)
            scoreboard.getTeam(scoreboardData.string).suffix(Component.text((number / 60) + "m" + number % 60 + "s"));
        else
            scoreboard.getTeam(scoreboardData.string).suffix(Component.text(number + "s"));
    }
    // Combat tag end

    // KillTracker start
    public static void handleGivePlayerItem(PlayerInventory pi, Player p, ItemStack is) {
        if (pi.getItemInMainHand().isEmpty())
            pi.setItemInMainHand(is);
        else if (pi.firstEmpty() != -1)
            pi.addItem(is);
        else {
            Item item = p.getWorld().dropItem(p.getEyeLocation(), is);
            item.setVelocity(p.getLocation().getDirection().multiply(0.3));
        }
    } // test magnitude TODO
    // KillTracker end

    // Movement cd start
    public static void handleAirborneSpammableMovementCd(Player p, PlayerData data, int cooldown) {
        ScoreboardTimer movement = data.movementTimer;
        movement.optionalSpamBuffer = Math.max(movement.optionalSpamBuffer, KNOCKBACK_CD);
        new BukkitRunnable() { // TODO could also try storing locations and calculating based on that
            @Override
            public void run() {
                if (p.getLocation().getBlock().getRelative(BlockFace.DOWN).isSolid() && p.getVelocity().getY() >= 0) {
                    movement.optionalSpamBuffer = 0;
                    cancel();
                    return;
                }
            }
        }.runTaskTimer(plugin, 1L, 1L);

        handleScoreboardTimer(movement, cooldown, data, data.uuid, data.sqliteId);
    }
    // Movement cd end
    // Parties start
    public static String getLocationString(Location location) {
        return location.getWorld().getEnvironment().name() + ", " + location.getBlockX() + ", " + location.getBlockY() + ", " + location.getBlockZ();
    }
    // Parties end

    public static boolean handleTotemCdReturnValid(Player p, Cancellable e, ItemStack is) {
        PlayerData data = playerDataCache.get(p);
        ScoreboardTimer totemTimer = data.totemTimer;
        if (totemTimer.timer != 0) {
            e.setCancelled(true);
            p.sendMessage(getDangerComponent("cancelled (totem cd)"));
            return false;
        }
        else if (is.getItemMeta().getPersistentDataContainer().has(KEY_OPPLE_TOTEM)) {
            e.setCancelled(true);
            if (data.oppleTimer.timer != 0)
                p.sendMessage(getDangerComponent("cancelled (opple cd)"));
            else {
                if (e instanceof PlayerItemConsumeEvent)
                    p.getWorld().playSound(p.getLocation(), Sound.ENTITY_PLAYER_BURP, 1f, 1f);

                doAbstractTotemConsume(p, 4, 9.6f, p.getWorld(), List.of(new PotionEffect(PotionEffectType.RESISTANCE, 0, 1000)));
                p.removePotionEffect(POISON);
                p.removePotionEffect(SLOWNESS);
                p.removePotionEffect(WEAKNESS);
                p.removePotionEffect(SLOW_FALLING);

                handleScoreboardTimer(data.oppleTimer, OPPLE_CD, data, data.uuid, data.sqliteId);
                p.setCooldown(Material.ENCHANTED_GOLDEN_APPLE, TICK_OPPLE_CD / 2);

                handleScoreboardTimer(totemTimer, TOTEM_CD, data, data.uuid, data.sqliteId);
                p.setCooldown(Material.TOTEM_OF_UNDYING, TICK_TOTEM_CD / 2);

                is.setAmount(is.getAmount() - 1);
            }
            return false;
        }
        else {
            handleScoreboardTimer(totemTimer, TOTEM_CD, data, data.uuid, data.sqliteId);
            p.setCooldown(Material.TOTEM_OF_UNDYING, TICK_TOTEM_CD / 2);
            return true;
        }
    }
    public static void doAbstractTotemConsume(Player p, int hungerGain, float saturationGain, World world, List<PotionEffect> potionEffects) {
        p.setHealth(p.getHealth() + 1);
        p.setFoodLevel(Math.min(p.getFoodLevel() + hungerGain, 20));
        p.setSaturation(Math.min(p.getSaturation() + saturationGain, 20));
        p.playEffect(EntityEffect.PROTECTED_FROM_DEATH);
        world.playSound(p, Sound.ITEM_TOTEM_USE, 1L, 1L);
        world.spawnParticle(Particle.TOTEM_OF_UNDYING, p.getLocation(), 1);
        p.addPotionEffects(potionEffects);
    }
}

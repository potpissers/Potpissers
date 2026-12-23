package com.memeasaur.potpissersdefault;

import org.bukkit.event.player.PlayerAttemptPickupItemEvent;
import com.memeasaur.potpissersdefault.Commands.Party.PartyCommands;
import com.memeasaur.potpissersdefault.Classes.*;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.block.Block;
import org.bukkit.*;
import org.bukkit.block.BlockFace;
import org.bukkit.command.Command;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Scoreboard;
import java.sql.Types;
import java.time.Duration;
import java.time.LocalDateTime;
import java.sql.*;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import static com.memeasaur.potpissersdefault.Classes.FactionData.*;
import static com.memeasaur.potpissersdefault.Classes.NetworkPartyData.*;
import static com.memeasaur.potpissersdefault.Classes.TeamType.*;
import static com.memeasaur.potpissersdefault.Commands.PotpissersCommands.handleLogoutTeleport;
import static com.memeasaur.potpissersdefault.PotpissersDefault.*;
import static com.memeasaur.potpissersdefault.Util.Claim.Methods.getClaim;
import static com.memeasaur.potpissersdefault.ModeConstants.STRING_F_HOME;
import static com.memeasaur.potpissersdefault.ModeConstants.STRING_F_STUCK;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Constants1.*;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Methods.Component.*;
import static com.memeasaur.potpissersdefault.Util.Serialization.SQL.Methods.*;
import static com.memeasaur.potpissersdefault.Util.Serialization.SQL.Sqlite.Constants.*;
import com.memeasaur.potpissersdefault.Commands.PotpissersOpCommands;
import org.bukkit.block.data.Directional;
import static com.memeasaur.potpissersdefault.ModeConstants.RETURN_CURRENT_BALANCE;
import static com.memeasaur.potpissersdefault.ModeConstants.UPDATE_SUBTRACT_CURRENT_BALANCE_RETURNING_OPTIONAL_NEW_BALANCE;
import com.memeasaur.potpissersdefault.Classes.ScoreboardTimer;
import com.memeasaur.potpissersdefault.Classes.ScoreboardClassItemTimer;
import com.memeasaur.potpissersdefault.Classes.PlayerData;
import javax.annotation.Nullable;
import java.util.UUID;
import static com.memeasaur.potpissersdefault.Util.Claim.Constants.*;
import static com.memeasaur.potpissersdefault.Util.Claim.Methods.*;
import com.memeasaur.potpissersdefault.Classes.LoggerData;
import org.bukkit.entity.Item;
import org.bukkit.entity.Piglin;
import org.bukkit.inventory.ItemStack;
import static com.memeasaur.potpissersdefault.Classes.ScoreboardData.*;
import com.memeasaur.potpissersdefault.Classes.FightTracker;
import java.util.Optional;
import static com.memeasaur.potpissersdefault.Classes.AbstractPartyData.*;
import java.util.function.Supplier;
import static com.memeasaur.potpissersdefault.Util.Serialization.IO.Methods.*;
import java.util.List;
import com.memeasaur.potpissersdefault.Commands.Party.PartyTabCompleter;
import java.util.ArrayList;
import com.memeasaur.potpissersdefault.Classes.AbstractPartyData;
import com.memeasaur.potpissersdefault.Classes.FactionData;
import com.memeasaur.potpissersdefault.Classes.TeamType;
import static com.memeasaur.potpissersdefault.Classes.FactionData.getOnlineFactions;
import org.bukkit.event.player.PlayerRespawnEvent;
import com.memeasaur.potpissersdefault.Classes.ClaimCoordinate;
import org.bukkit.entity.FishHook;
import org.bukkit.event.player.PlayerFishEvent;
import static com.memeasaur.potpissersdefault.Util.Cubecore.Methods.CombatUtils.handleIsRestrictedMovementKothCheck;
import org.bukkit.entity.Entity;
import org.bukkit.entity.*;
import org.bukkit.event.player.PlayerQuitEvent;
import static com.memeasaur.potpissersdefault.Classes.AbstractPartyData.executeNetworkPartyMessage;
import static com.memeasaur.potpissersdefault.Classes.AbstractPartyData.fetchNonnullPartyName;
import org.bukkit.Material;
import org.bukkit.event.block.BlockDamageEvent;
import static com.memeasaur.potpissersdefault.ModeHooks.isUnbreakableClaim;
import static com.memeasaur.potpissersdefault.Util.Constants.Cubecore.NamespacedKeys.KEY_CROWBAR_ITEM;
import org.bukkit.inventory.CraftingInventory;
import static com.memeasaur.potpissersdefault.ModeConstants.WARZONE_CLAIM;
import static com.memeasaur.potpissersdefault.ModeConstants.PROTECTED_WARZONE_CLAIM;
import static com.memeasaur.potpissersdefault.ModeConstants.PROTECTED_ROAD_CLAIM;
import static com.memeasaur.potpissersdefault.ModeConstants.OVERWORLD_ROAD_CLAIM;
import static com.memeasaur.potpissersdefault.ModeConstants.PLACEABLE_CLAIMS;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.event.entity.EntityExhaustionEvent;
import org.bukkit.event.entity.EntityPotionEffectEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import static org.bukkit.event.entity.EntityPotionEffectEvent.Cause.*;
import static com.memeasaur.potpissersdefault.PotpissersDefault.bardRegenLevel;
import static com.memeasaur.potpissersdefault.PotpissersDefault.bardStrengthLevel;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Methods.Component.getDangerComponent;
import static org.bukkit.potion.PotionEffectType.*;
import java.util.EnumSet;
import static org.bukkit.event.entity.EntityPotionEffectEvent.Cause.POTION_SPLASH;
import static com.memeasaur.potpissersdefault.Listeners.EntityPotionEffectListener.PLAYER_DEBUFF_EFFECT_CAUSES;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import static com.memeasaur.potpissersdefault.Commands.PotpissersCommands.getShulkerTimer;
import org.bukkit.entity.HumanEntity;
import io.papermc.paper.event.player.PlayerOpenSignEvent;
import org.bukkit.block.Sign;
import org.bukkit.persistence.PersistentDataType;
import static com.memeasaur.potpissersdefault.PotpissersDefault.playerDataCache;
import static com.memeasaur.potpissersdefault.Util.Combat.Methods.handleGivePlayerItem;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Methods.Component.getNormalComponent;
import static com.memeasaur.potpissersdefault.Util.Serialization.SQL.Methods.fetchSqliteNonnullT;
import static com.memeasaur.potpissersdefault.Util.Serialization.SQL.Methods.fetchSqliteOptionalT;
import static com.memeasaur.potpissersdefault.ModeConstants.UPDATE_ADD_CURRENT_BALANCE_RETURNING_NEW_BALANCE;
import static com.memeasaur.potpissersdefault.ModeConstants.KEY_SELL_SIGN_STRING;
import static com.memeasaur.potpissersdefault.ModeConstants.KEY_SELL_SIGN_VALUE;
import static com.memeasaur.potpissersdefault.ModeConstants.KEY_BUY_SIGN_ITEM_BYTE_ARRAY;
import static com.memeasaur.potpissersdefault.ModeConstants.KEY_BUY_SIGN_VALUE;
import org.bukkit.event.entity.*;
import org.bukkit.event.player.PlayerDropItemEvent;
import com.memeasaur.potpissersdefault.Classes.CubecoreClass;
import org.bukkit.event.entity.AreaEffectCloudApplyEvent;
import org.bukkit.potion.PotionType;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Constants.Potion.DEBUFF_EFFECTS;
import static com.memeasaur.potpissersdefault.Util.Constants.Cubecore.Collections.*;
import org.bukkit.event.block.BlockPlaceEvent;
import static com.memeasaur.potpissersdefault.ModeConstants.PLACELESS_CLAIMS;
import com.memeasaur.potpissersdefault.ModeHooks;
import org.bukkit.event.block.BlockBreakEvent;
import static com.memeasaur.potpissersdefault.ModeConstants.ROAD_CLAIMS;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.block.CreatureSpawner;
import org.bukkit.block.sign.Side;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.ExperienceOrb;
import static com.memeasaur.potpissersdefault.Util.Constants.Cubecore.NamespacedKeys.KEY_SUBCLAIM;
import static com.memeasaur.potpissersdefault.Util.Cubecore.Methods.CombatUtils.getCubecoreLootingModifier;
import static com.memeasaur.potpissersdefault.ModeConstants.KEY_CUBECORE_SPAWNER;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Methods.Component.getConsoleComponent;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Methods.Component.getFocusComponent;
import static com.memeasaur.potpissersdefault.Util.Serialization.SQL.Methods.fetchNonnullDict;
import org.bukkit.event.entity.EntityDamageEvent;
import static com.memeasaur.potpissersdefault.Util.Constants.Cubecore.Cooldowns.*;
import static com.memeasaur.potpissersdefault.Util.Cubecore.Methods.CombatUtils.doTotemDisable;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Methods.Timer.handleScoreboardTimer;
import static com.memeasaur.potpissersdefault.ModeConstants.OPPLE_CD;
import net.kyori.adventure.text.format.NamedTextColor;
import static com.memeasaur.potpissersdefault.Util.Serialization.SQL.Postgres.Methods.*;
import io.papermc.paper.event.player.AsyncChatEvent;
import com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent;
import static com.memeasaur.potpissersdefault.Util.Combat.Methods.handleCombatTag;
import static com.memeasaur.potpissersdefault.Util.Cubecore.Methods.CombatUtils.doClientMovementTimers;
import static com.memeasaur.potpissersdefault.ModeConstants.GRAPPLE_CD;
import org.bukkit.event.entity.PotionSplashEvent;
import static com.memeasaur.potpissersdefault.Util.Claim.Constants.SPAWN_CLAIM;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import static com.memeasaur.potpissersdefault.Util.Constants.Cubecore.NamespacedKeys.KEY_ANTIDOTE;
import org.bukkit.event.Cancellable;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Constants1.getCombatGlow;
import org.bukkit.event.entity.EntityDeathEvent;
import static com.memeasaur.potpissersdefault.Util.Cubecore.Methods.CombatUtils.*;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.attribute.Attribute;
import static com.memeasaur.potpissersdefault.Util.Combat.Methods.*;
import static com.memeasaur.potpissersdefault.Util.Cubecore.Methods.ClassUtils.doClassRemove;
import org.bukkit.entity.EnderPearl;
import org.bukkit.event.entity.ProjectileHitEvent;
import java.util.Objects;
import static com.memeasaur.potpissersdefault.Classes.CubecoreClass.WARRIOR;
import org.bukkit.block.*;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.InventoryHolder;
import static com.memeasaur.potpissersdefault.Classes.BardEffect.*;
import static com.memeasaur.potpissersdefault.Classes.CubecoreClass.*;
import static com.memeasaur.potpissersdefault.Util.CubecoreClasses.Utils.*;
import static com.memeasaur.potpissersdefault.Util.CubecoreSwords.Constants.*;
import static com.memeasaur.potpissersdefault.Util.Constants.Cubecore.NamespacedKeys.*;
import static com.memeasaur.potpissersdefault.Util.Constants.Cubecore.PotionEffects.*;
import static com.memeasaur.potpissersdefault.ModeConstants.CLAIM_UN_CLICKABLE_BLOCKS;
import org.bukkit.block.data.Attachable;
import java.util.stream.Stream;
import static com.memeasaur.potpissersdefault.Util.Constants.Cubecore.Sounds.CLASS_ACTIVE_SOUND;
import org.bukkit.event.block.Action;
import java.util.Comparator;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import static com.memeasaur.potpissersdefault.Util.CubecoreSwords.Methods.*;
import static com.memeasaur.potpissersdefault.Util.Constants.Cubecore.NamespacedKeys.KEY_EVENT_ITEM;
import static com.memeasaur.potpissersdefault.ModeConstants.KNOCKBACK_CD;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import static org.bukkit.potion.PotionEffectType.STRENGTH;
import static org.bukkit.potion.PotionEffectType.WEAKNESS;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import static com.memeasaur.potpissersdefault.Util.Cubecore.Methods.ClassUtils.handleBardEffectHold;
import static org.bukkit.enchantments.Enchantment.FIRE_ASPECT;
import org.bukkit.GameMode;
import static com.memeasaur.potpissersdefault.Classes.LoggerData.KEY_PIGLIN_LOGGER;
import static com.memeasaur.potpissersdefault.Util.Constants.Cubecore.NamespacedKeys.KEY_CUBECORE_VILLAGER;
import com.memeasaur.potpissersdefault.Commands.*;
import com.memeasaur.potpissersdefault.Commands.Claims.ClaimsOpCommands;
import com.memeasaur.potpissersdefault.Commands.Cubecore.CubecoreCommands;
import com.memeasaur.potpissersdefault.Commands.Cubecore.CubecoreOpCommands;
import com.memeasaur.potpissersdefault.Commands.Cubecore.Koths.KothsOpCommands;
import com.memeasaur.potpissersdefault.Listeners.*;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;
import static com.memeasaur.potpissersdefault.Util.Cubecore.Methods.RecipeUtils.doCubecoreRecipes;
import static com.memeasaur.potpissersdefault.Util.Serialization.IO.Constants.*;

public class ModeHooks {
    public static void handleModeCommand(String commandName, Player p, PlayerData data) {
        if (commandName.equals("stuck"))
            handleStuckCommand(p, data);
    }
    public static AbstractPartyData[] getModePartyData(String commandName, PlayerData data) {
        if (commandName.equals("faction"))
            return data.getFaction();
        return null;
    }
    public static boolean handleModeCreateCommand(Command command, String[] args, AbstractPartyData[] mutableAbstractPartyData, PlayerData data, Player p) {
        if (command.getName().equalsIgnoreCase("faction")) {
            if (args.length > 2)
                p.sendMessage("?");
            if (mutableAbstractPartyData[0] != null)
                p.sendMessage("invalid (faction'd)");
            else if (args.length == 1)
                p.sendMessage("invalid (faction name)");
            else
                fetchHandleNewFactionVoid(data, p, args[1]);
            return true;
        }
        return false;
    }
    public static CompletableFuture<? extends Optional<? extends AbstractPartyData>> fetchModeExistingParty(AbstractPartyData[] mutableAbstractPartyData, OfflinePlayer offlinePlayerArg) {
        return mutableAbstractPartyData instanceof FactionData[]
                ? fetchExistingFaction(offlinePlayerArg.getUniqueId())
                : null;
    }
    public static boolean handleModeJoinedParty(AbstractPartyData abstractPartyData, PlayerData data, Player p) {
        if (abstractPartyData instanceof FactionData factionData)
            data.handleSetFaction(factionData, p);
        else
            return false;
        return true;
    }
    public static void handleModeWhoCommand(PartyCommands commands, String[] args, PlayerData data, Player p) {
        if (args.length > 2)
            p.sendMessage("?"); // TODO multi f who at once
        OfflinePlayer oPArg = args.length < 2
                ? Bukkit.getOfflinePlayer(data.uuid)
                : Bukkit.getOfflinePlayer(args[1]);
        commands.executeOfflinePlayerCommand(oPArg, p, () ->
                fetchExistingFactionUUID(oPArg.getUniqueId())
                        .thenAccept(optionalPartyUUID -> {
                            if (optionalPartyUUID.isEmpty())
                                p.sendMessage("invalid (faction)");
                            else {
                                UUID factionUUID = optionalPartyUUID.get();
                                CompletableFuture<ArrayList<HashMap<String, Object>>> futureFactionRelations = fetchDictList(POSTGRES_POOL, "SELECT * FROM get_party_relations(?)", new Object[]{factionUUID});
                                CompletableFuture<ArrayList<HashMap<String, Object>>> futureFactionMembers = fetchDictList(POSTGRES_POOL, "SELECT * FROM get_faction_members(?)", new Object[]{factionUUID});
                                CompletableFuture<Float> futureFactionMaxDtr = fetchPgCallNonnullT("{? = call get_faction_max_dtr(?, ?)}", Types.REAL, new Object[]{POSTGRESQL_SERVER_ID, factionUUID}, Float.class);

                                CompletableFuture<String> futureFactionName = fetchNonnullPartyName(factionUUID);
                                CompletableFuture<HashMap<String, Object>> futureFactionDtrData = fetchNonnullFactionCurrentDtr(factionUUID);
                                fetchNonnullDict(POSTGRES_POOL, "SELECT * FROM get_faction_data(?)", new Object[]{factionUUID})
                                        .thenAccept(factionData -> futureFactionName
                                                .thenAccept(name -> futureFactionDtrData
                                                        .thenAccept(dtrData -> futureFactionMaxDtr
                                                                .thenAccept(maxDtr ->
                                                                        commands.handleAbstractPartyWhoMessageSuffix(futureFactionRelations, futureFactionMembers, p,
                                                                                commands.getFWhoConsolePlainComponent("- faction: ").append(commands.getFWhoGreenPlainComponent(name))
                                                                                        .appendNewline()
                                                                                        .append(commands.getFWhoConsolePlainComponent("dtr: ")).append(commands.getFWhoGreenPlainComponent(String.format("%.2f", Math.round((float) dtrData.get("current_regen_adjusted_dtr") * 100) / 100F) + " / " + dtrData.get("current_max_dtr") + " -> " + maxDtr))
                                                                                        .appendNewline()
                                                                                        .append(commands.getFWhoConsolePlainComponent("freeze: ")).append(commands.getFWhoGreenPlainComponent(Math.max(Duration.between(LocalDateTime.now(), ((Timestamp) dtrData.get("frozen_until")).toLocalDateTime()).toSeconds(), 0) + "s"))
                                                                                        .appendNewline()
                                                                                        .append(commands.getFWhoConsolePlainComponent("balance: ")).append(commands.getFWhoGreenPlainComponent(String.valueOf(factionData.get("balance"))))
                                                                                        .appendNewline()
                                                                                        .append(commands.getFWhoConsolePlainComponent("home location: ")).append(commands.getFWhoGreenPlainComponent(factionData.get("home_world_name") instanceof String worldName ? worldName + ": " + factionData.get("home_x") + ", " + factionData.get("home_y") + ", " + factionData.get("home_z") : "null"))
                                                                                , factionUUID)))));
                            }
                        }));
    }
    public static boolean handleModeSubcommand(PartyCommands commands, Command command, String[] args, AbstractPartyData[] mutableAbstractPartyData, PlayerData data, Player p) {
        if (command.getName().equalsIgnoreCase("faction")) {
            switch (args[0]) {
                case "ff", "friendlyfire", "toggleff" -> {
                    if (args.length != 1)
                        p.sendMessage("?");
                    if (!(mutableAbstractPartyData[0] instanceof FactionData factionData))
                        p.sendMessage(getConsoleComponent("invalid (faction)"));
                    else
                        factionData.fetchIsPlayerOfficer(data.uuid)
                                .thenAccept(isOfficer -> {
                                    if (!isOfficer)
                                        factionData.getOnlineRosterPlayerStream()
                                                .forEach(
                                                        player -> player.sendMessage(p.getName() + " has tried to toggle friendly-fire"));
                                    else {
                                        factionData.friendlyFire = !factionData.friendlyFire;
                                        factionData.getOnlineRosterPlayerStream()
                                                .forEach(player ->
                                                        player.sendMessage(p.getName() + " has toggled friendly-fire: " + factionData.friendlyFire));
                                    }
                                });
                    return true;
                }
                case "list" -> {
                    if (args.length > 1)
                        p.sendMessage("?");

                    UUID[] onlineFactionUUIDS = getOnlineFactions().map(faction -> faction.uuid).toArray(UUID[]::new);
                    ArrayList<FactionData> sortedOnlineFactions = getOnlineFactions()
                            .sorted(Comparator
                                    .comparing(party -> party.getOnlineRosterPlayerStream().count()))
                            .collect(Collectors.toCollection(ArrayList::new));

                    fetchDictList(POSTGRES_POOL, "SELECT * FROM get_f_list_data(?, ?)", new Object[]{POSTGRESQL_SERVER_ID, onlineFactionUUIDS})
                            .thenAccept(dictList -> {
                                HashMap<UUID, String> names = new HashMap<>();
                                HashMap<UUID, Float> currentDtrs = new HashMap<>();

                                for (HashMap<String, Object> dict : dictList) {
                                    UUID uuid = (UUID) dict.get("party_uuid");
                                    names.put(uuid, (String) dict.get("name"));
                                    currentDtrs.put(uuid, (Float) dict.get("current_regen_adjusted_dtr"));
                                }

                                Component fListMessage = commands.getFWhoConsolePlainComponent("- end");
                                for (FactionData factionData : sortedOnlineFactions) {
                                    UUID uuid = factionData.uuid;
                                    fListMessage = fListMessage.appendNewline().append(commands.getFWhoGreenPlainComponent(names.get(uuid) + "(" + factionData.getOnlineRosterPlayerStream().count() + ") - dtr: " + currentDtrs.get(uuid)));
                                }
                                p.sendMessage(fListMessage.appendNewline().append(commands.getFWhoGreenPlainComponent("- factions")));
                            });
                }
                case "home", "hq" -> {
                    if (args.length != 1)
                        p.sendMessage(getConsoleComponent("?"));
                    if (!(mutableAbstractPartyData[0] instanceof FactionData factionData))
                        p.sendMessage("invalid (faction)");
                    else if (factionData.getHomeClone() == null)
                        p.sendMessage("invalid (home)");
                    else
                        handleLogoutTeleport(p, data, STRING_F_HOME, factionData.getHomeClone()); // TODO -> make logoutTeleport use the future and un-cache home
                }
                case "sethome", "sethq" -> {
                    if (args.length != 1)
                        p.sendMessage(getConsoleComponent("?"));
                    if (!(mutableAbstractPartyData[0] instanceof FactionData factionData)) {
                        p.sendMessage("invalid (faction)");
                    }
                    else if (!data.currentClaim.equals(factionData.uuid))
                        p.sendMessage("invalid (claim)");
                    else {
                        Location location = p.getLocation();
                        CompletableFuture<String> futurePartyName = fetchNonnullPartyName(factionData.uuid);
                        factionData.fetchIsPlayerOfficer(data.uuid)
                                .thenAccept(isOfficer -> {
                                    if (!isOfficer)
                                        executeNetworkPartyMessage(factionData.uuid, futurePartyName, getNormalComponent(p.getName() + " has tried to set your faction's home location"));
                                    else
                                        factionData.setHome(location, p.getName(), futurePartyName);
                                });
                    }
                    return true;
                }
                case "claim" -> {
                    p.sendMessage("use /f claimchunk");
                }
                case "claimchunk" -> { // TODO claim method needs to be changed if player has access to their claim locations
                    if (args.length != 1)
                        p.sendMessage(getConsoleComponent("?"));
                    if (!(mutableAbstractPartyData[0] instanceof FactionData factionData))
                        p.sendMessage("invalid (faction)");
                    else if (!p.getWorld().getName().equals("world"))
                        p.sendMessage("invalid (world)");
                    else {
                        CompletableFuture<String> futurePartyName = fetchNonnullPartyName(factionData.uuid);
                        factionData.fetchIsPlayerOfficer(data.uuid)
                                .thenAccept(isOfficer -> {
                                    if (!isOfficer)
                                        executeNetworkPartyMessage(factionData.uuid, futurePartyName, getNormalComponent(p.getName() + " has tried to use /f claimchunk"));
                                    else
                                        factionData.handleClaimAttempt(new ClaimCoordinate(p.getChunk().getBlock(0, 64, 0)), new ClaimCoordinate(p.getChunk().getBlock(15, 64, 15)), p, futurePartyName);
                                });
                    }
                }
                case "rename" -> {
                    if (args.length < 2)
                        p.sendMessage(getNormalComponent("usage: rename (name)"));
                    else if (!(mutableAbstractPartyData[0] instanceof FactionData factionData))
                        p.sendMessage("invalid (faction)");
                    else {
                        var futurePartyName = fetchNonnullPartyName(factionData.uuid);
                        factionData.fetchIsPlayerOfficer(data.uuid)
                                .thenAccept(isOfficer -> {
                                    if (!isOfficer)
                                        executeNetworkPartyMessage(factionData.uuid, futurePartyName, getNormalComponent(p.getName() + " has tried to /f rename the faction to " + args[1]));
                                    else {
                                        String name = args[1];
                                        String message = p.getName() + " has /f rename'd the faction to " + name;
                                        fetchPgCallNonnullT("{? = CALL handle_update_faction_name_return_result(?, ?, ?, ?, ?)}", Types.BOOLEAN, new Object[]{name, POSTGRESQL_SERVER_ID, factionData.uuid, message, data.uuid}, Boolean.class)
                                                .thenAccept(wasChanged -> {
                                                    if (!wasChanged) {
                                                        // TODO -> send f who
                                                        p.sendMessage("invalid (name)");
                                                    } else
                                                        executeNetworkPartyMessage(factionData.uuid, futurePartyName, getNormalComponent(message));
                                                });
                                    }
                                });
                    }
                }
                case "deposit", "d" -> {
                    if (args.length > 2)
                        p.sendMessage("?");
                    if (args.length < 2)
                        p.sendMessage("usage: /f d (amount)");
                    else if (!(mutableAbstractPartyData[0] instanceof FactionData factionData))
                        p.sendMessage("invalid (faction)");
                    else
                        fetchSqliteNonnullT(RETURN_CURRENT_BALANCE, new Object[]{data.sqliteId}, "current_balance", Integer.class)
                                .thenAccept(currentBalance -> {
                                    final int value;
                                    if (args[1].equalsIgnoreCase("all"))
                                        value = currentBalance;
                                    else if (!args[1].matches("\\d+")) {
                                        p.sendMessage("invalid (value)");
                                        return;
                                    } else {
                                        value = Integer.parseInt(args[1]);
                                        if (value > currentBalance) {
                                            p.sendMessage("invalid (balance)");
                                            return;
                                        }
                                    }
                                    fetchSqliteOptionalT(UPDATE_SUBTRACT_CURRENT_BALANCE_RETURNING_OPTIONAL_NEW_BALANCE, new Object[]{value, data.sqliteId, value}, "current_balance", Integer.class)
                                            .thenAccept(optionalNewBalance -> optionalNewBalance
                                                    .ifPresent(newBalance ->
                                                            factionData.executeUpdateBalanceAdd(p.getName() + " has deposited (" + value + ") into the faction's balance", data.uuid, value)));
                                });
                    return true;
                }
                case "withdraw", "w" -> {
                    if (args.length > 2)
                        p.sendMessage(getConsoleComponent("?"));
                    if (args.length < 2)
                        p.sendMessage(getNormalComponent("usage: /f w (amount)"));
                    else if (!(mutableAbstractPartyData[0] instanceof FactionData factionData))
                        p.sendMessage("invalid (faction)");
                    else if (!args[1].matches("\\d+"))
                        p.sendMessage("invalid (value)");
                    else {
                        var futurePartyName = fetchNonnullPartyName(factionData.uuid);
                        factionData.fetchIsPlayerOfficer(data.uuid)
                                .thenAccept(isOfficer -> {
                                    int value = Integer.parseInt(args[1]);
                                    if (!isOfficer)
                                        executeNetworkPartyMessage(factionData.uuid, futurePartyName, getNormalComponent(p.getName() + " has tried to /withdraw (" + value + ")"));
                                    else
                                        fetchNonnullDict(POSTGRES_POOL, "SELECT * FROM update_withdraw_faction_balance_return_results(?, ?)", new Object[]{factionData.uuid, value})
                                                .thenAccept(dict -> {
                                                    int withdrawAmount = (int) dict.get("withdraw_amount");
                                                    data.fetchAddBalanceReturningNewBalance(withdrawAmount)
                                                            .thenAccept(balance ->
                                                                    p.sendMessage("current balance: " + balance));
                                                    executeNetworkPartyMessage(factionData.uuid, futurePartyName, getNormalComponent(p.getName() + " has /withdraw'n " + withdrawAmount + ", remaining balance: " + dict.get("balance")));
                                                });
                                });
                    }
                }
                case "unclaim" -> {
                    p.sendMessage(getFocusComponent("/f unclaimall only for now, soz"));
                }
                case "unclaimchunk" -> {
                    p.sendMessage(getFocusComponent("/f unclaimall only for now, soz"));
//                                            if (args.length > 1) // TODO -> evaluate claims when unclaiming
//                                                p.sendMessage(getConsoleComponent("?"));
//                                            if (!(mutableAbstractPartyData[0] instanceof FactionData factionData))
//                                                p.sendMessage("invalid (faction)");
//                                            else if (!p.getWorld().getName().equals("world"))
//                                                p.sendMessage("invalid (world)");
//                                            else {
//                                                var futurePartyName = fetchNonnullPartyName(factionData.uuid);
//                                                factionData.fetchIsPlayerOfficer(data.uuid)
//                                                        .thenAccept(isOfficer -> {
//                                                            if (!isOfficer)
//                                                                executeNetworkPartyMessage(factionData.uuid, futurePartyName, getNormalComponent(p.getName() + " has tried to use /f unclaimchunk"));
//                                                            else
//                                                                factionData.handleUnclaimArea(new ClaimCoordinate(p.getChunk().getBlock(0, 64, 0)), new ClaimCoordinate(p.getChunk().getBlock(15, 64, 15)), p, futurePartyName, data.uuid);
//                                                        });
//                                            }
//                                            return true;
                }
                case "unclaimall" -> {
                    if (args.length != 1)
                        p.sendMessage(getConsoleComponent("?"));
                    if (!(mutableAbstractPartyData[0] instanceof FactionData factionData))
                        p.sendMessage("invalid (faction)");
                    else {
                        CompletableFuture<String> futurePartyName = fetchNonnullPartyName(factionData.uuid);
                        factionData.fetchIsPlayerOfficer(data.uuid)
                                .thenAccept(isOfficer -> {
                                    if (!isOfficer)
                                        executeNetworkPartyMessage(factionData.uuid, futurePartyName, getNormalComponent(p.getName() + " has tried to /f unclaimall"));
                                    else
                                        factionData.handleUnclaimAll(p, futurePartyName, data.uuid);
                                });
                    }
                }
                case "stuck" -> {
                    handleStuckCommand(p, data);
                    return true;
                }
                default -> {
                    return false;
                }
            }
            return true;
        }
        return false;
    }
    public static void handleSoloFocus(OfflinePlayer offlinePlayerArg, Player p, String commandName) {
        FocusConsumers consumers = getFocusConsumers(commandName);
        handleCubecoreAbstractFocusCommand(offlinePlayerArg, null, p, p.getName(), commandName,
                (factionDataArg) ->
                        consumers.factionConsumer1().accept(factionDataArg, p),
                (dataArg) ->
                        consumers.playerConsumer1().accept(p, offlinePlayerArg)
        );
    }
    public static void handlePartyFocus(AbstractPartyData abstractPartyData, OfflinePlayer offlinePlayerArg, Player p, String commandName) {
        FocusConsumers consumers = getFocusConsumers(commandName);
        UUID partyUUID = abstractPartyData.uuid;
        fetchNonnullPartyName(partyUUID)
                .thenAccept(partyName ->
                        abstractPartyData.getOnlineRosterPlayerStream()
                                .forEach(player ->
                                        handleCubecoreAbstractFocusCommand(offlinePlayerArg, partyUUID, p, partyName, commandName,
                                                (factionArg) ->
                                                        consumers.factionConsumer2().accept(factionArg, player),
                                                (dataArg) ->
                                                        consumers.playerConsumer2().accept(player, offlinePlayerArg))));
    }
    public static CompletableFuture<Boolean> fetchIsUserOnModeRoster(AbstractPartyData partyData, OfflinePlayer offlinePlayerArg, UUID partyUuid) {
        return partyData instanceof FactionData ? fetchIsUserInFaction(offlinePlayerArg.getUniqueId(), partyUuid) : null;
    }
    public static boolean createModePartyForInvite(AbstractPartyData[] mutableAbstractPartyData, PlayerData data, Player p, CompletableFuture<AbstractPartyData> futureParty) {
        if (mutableAbstractPartyData instanceof FactionData[])
            fetchHandleNewFactionVoid(data, p, UUID.randomUUID().toString())
                    .thenAccept(futureParty::complete);
        else
            return false;
        return true;
    }
    public static boolean handleModePlayerCommand(PotpissersOpCommands commands, String commandName, Player p, String[] args) {
        return false;
    }
    public static BlockFace getLootChestDirection(Block block) {
        return block.getBlockData() instanceof Directional directional ? directional.getFacing() : null;
    }
    private record FocusConsumers(BiConsumer<FactionData, Player> factionConsumer1, BiConsumer<Player, OfflinePlayer> playerConsumer1, BiConsumer<FactionData, Player> factionConsumer2, BiConsumer<Player, OfflinePlayer> playerConsumer2) {}

    private static FocusConsumers getFocusConsumers(String commandName) {
        if (commandName.equals("focus")) {
            BiConsumer<FactionData, Player> factionConsumer = (factionDataArg, player) ->
                    handleFocusPartyIteration(factionDataArg.uuid, player.getScoreboard(), playerDataCache.get(player));
            BiConsumer<Player, OfflinePlayer> playerConsumer = (player, offlinePlayerArg) ->
                    handleFocusPlayerIteration(player.getScoreboard(), playerDataCache.get(offlinePlayerArg), playerDataCache.get(player), offlinePlayerArg);
            return new FocusConsumers(factionConsumer, playerConsumer, factionConsumer, playerConsumer);
        }
        else {
            BiConsumer<FactionData, Player> factionConsumer1 = (factionDataArg, player) ->
                    playerDataCache.get(player).handleSoloNameplates(player.getScoreboard(), factionDataArg.getOnlineRosterPlayerStream().toList(), player);
            BiConsumer<Player, OfflinePlayer> playerConsumer1 = (player, offlinePlayerArg) ->
                    playerDataCache.get(player).handleSoloNameplates(player.getScoreboard(), List.of(offlinePlayerArg.getPlayer()), player); // handleCubecoreAbstractFocusCommand checks this oPArg is online
            BiConsumer<FactionData, Player> factionConsumer2 = (factionDataArg, player) -> {
                PlayerData data = playerDataCache.get(player);
                if (data.getNullableFaction() instanceof FactionData factionData)
                    factionData.handleNameplates(player.getScoreboard(), factionDataArg.getOnlineRosterPlayerStream().toList(), data, player);
                else
                    data.handleSoloNameplates(player.getScoreboard(), factionDataArg.getOnlineRosterPlayerStream().toList(), player);
            };
            BiConsumer<Player, OfflinePlayer> playerConsumer2 = (player, offlinePlayerArg) -> {
                PlayerData data = playerDataCache.get(player);
                if (data.getNullableFaction() instanceof FactionData factionData)
                    factionData.handleNameplates(player.getScoreboard(), List.of(offlinePlayerArg.getPlayer()), data, player);
                else
                    data.handleSoloNameplates(player.getScoreboard(), List.of(offlinePlayerArg.getPlayer()), player);
            };
            return new FocusConsumers(factionConsumer1, playerConsumer1, factionConsumer2, playerConsumer2);
        }
    }
    private static void handleCubecoreAbstractFocusCommand(OfflinePlayer offlinePlayerArg, UUID factionUUID, Player p, String senderName, String commandName, Consumer<FactionData> factionRunnable, Consumer<PlayerData> playerRunnable) {
        fetchExistingFaction(offlinePlayerArg.getUniqueId())
                .thenAccept(optionalFactionData ->
                        optionalFactionData
                                .ifPresentOrElse(factionDataArg -> {
                                    executeNetworkPartyMessage(factionUUID, CompletableFuture.completedFuture(senderName), getFocusComponent(p.getName() + " has /" + commandName + "'d " + offlinePlayerArg.getName()));
                                    executeNetworkPartyMessage(factionDataArg.uuid, fetchNonnullPartyName(factionDataArg.uuid), getFocusComponent(senderName + " has /" + commandName + "'d your faction"));
                                    factionRunnable.accept(factionDataArg);
                                }, () -> {
                                    if (offlinePlayerArg.getPlayer() instanceof Player pArg) {
                                        playerRunnable.accept(playerDataCache.get(pArg));
                                        p.sendMessage(getFocusComponent(p.getName() + " has /" + commandName + "'d " + offlinePlayerArg.getName()));
                                        pArg.sendMessage(senderName + " has /" + commandName + "'d you");
                                    }
                                }));
    }
    private static CompletableFuture<Boolean> fetchIsUserInFaction(UUID uuid, UUID partyUUID) {
        return fetchPgCallNonnullT("{? = call get_user_is_in_faction(?, ?)}", Types.BOOLEAN, new Object[]{uuid, partyUUID}, Boolean.class);
    }
    private static void handleFocusPlayerIteration(Scoreboard scoreboard, PlayerData dataArg, PlayerData data, OfflinePlayer offlinePlayerArg) {
        scoreboard.getTeam(dataArg.getIsArgTaggingMe(data) ? FOCUS.taggedTeamName : FOCUS.name()).addPlayer(offlinePlayerArg);
    }
    private static void handleFocusPartyIteration(UUID partyArgUUID, Scoreboard scoreboard, PlayerData data) {
        playerDataCache.values()
                .forEach(dataIteration -> {
                    if (dataIteration.getCurrentParties()
                            .anyMatch(party -> party.uuid.equals(partyArgUUID)))
                        handleFocusPlayerIteration(scoreboard, dataIteration, data, Bukkit.getOfflinePlayer(dataIteration.uuid));
                });
    }
    private static void handleStuckCommand(Player p, PlayerData data) {
        ClaimCoordinate currentLocation = new ClaimCoordinate(p.getLocation());
        if (!(data.currentClaim instanceof UUID factionUUID))
            p.sendMessage("invalid (" + data.currentClaim + ")");
        else {
            CompletableFuture<ClaimCoordinate> futureClaimCoordinate = new CompletableFuture<>();
            SCHEDULER.runTaskAsynchronously(plugin, () -> {
                String worldName = currentLocation.worldName();
                int i = 0;
                while (true) { // TODO manhattan spiral (?), this could be so much nicer
                    ClaimCoordinate iterationLocationXPos = new ClaimCoordinate(worldName, currentLocation.x() + i, currentLocation.z());
                    ClaimCoordinate iterationLocationXNeg = new ClaimCoordinate(worldName, currentLocation.x() - i, currentLocation.z());
                    ClaimCoordinate iterationLocationZPos = new ClaimCoordinate(worldName, currentLocation.x(), currentLocation.z() + i);
                    ClaimCoordinate iterationLocationZNeg = new ClaimCoordinate(worldName, currentLocation.x(), currentLocation.z() - i);
                    if (!getClaim(iterationLocationXPos).equals(factionUUID)) {
                        SCHEDULER.runTask(plugin, () -> futureClaimCoordinate.complete(iterationLocationXPos));
                        break;
                    }
                    else if (!getClaim(iterationLocationXNeg).equals(factionUUID)) {
                        SCHEDULER.runTask(plugin, () -> futureClaimCoordinate.complete(iterationLocationXNeg));
                        break;
                    }
                    else if (!getClaim(iterationLocationZPos).equals(factionUUID)) {
                        SCHEDULER.runTask(plugin, () -> futureClaimCoordinate.complete(iterationLocationZPos));
                        break;
                    }
                    else if (!getClaim(iterationLocationZNeg).equals(factionUUID)) {
                        SCHEDULER.runTask(plugin, () -> futureClaimCoordinate.complete(iterationLocationZNeg));
                        break;
                    }
                    else
                        i++;
                }
            });
            futureClaimCoordinate
                    .thenAccept(warpClaimCoordinate -> {
                        World world = p.getWorld();
                        for (int i = p.getLocation().getBlockY(); i < world.getMaxHeight(); i++) {
                            Block block = world.getBlockAt(warpClaimCoordinate.x(), i, warpClaimCoordinate.z());
                            if (block.getType().isAir() && block.getRelative(BlockFace.UP).getType().isAir()) {
                                handleLogoutTeleport(p, data, STRING_F_STUCK, block.getLocation());
                                return;
                            }
                        }
                        // else
                        handleLogoutTeleport(p, data, STRING_F_STUCK, world.getHighestBlockAt(warpClaimCoordinate.x(), warpClaimCoordinate.z()).getLocation());
                    });
        }
    }
    public static void handleModeScoreboardTimerTick(ScoreboardTimer scoreboardTimer) {
        // Cubecore start
        if (scoreboardTimer instanceof ScoreboardClassItemTimer classTimer && classTimer.booster > 0) {
            classTimer.booster--;
            if (scoreboardTimer.timer > 0)
                scoreboardTimer.timer--;
        }
        // Cubecore end
    }
    public static boolean isUnbreakableClaim(Object blockClaim, @Nullable PlayerData optionalData) { // Cubecore
        return (blockClaim instanceof String && !PLACEABLE_CLAIMS.contains(blockClaim))
                || (blockClaim instanceof UUID factionUUID && (raidableFactionsCacheContains(factionUUID) || optionalData != null && optionalData.uuid.equals(factionUUID)))
                || blockClaim instanceof Integer; // Cubecore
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
    public static boolean fightPartiesContains(FightTracker fightTracker, UUID uuid) {
        return fightTracker.players.keySet().stream().anyMatch(party -> party.uuid.equals(uuid));
    }
    public static CompletableFuture<Optional<UUID>> handleModeMainPartyUUID(UUID playerUUID, CompletableFuture<Optional<UUID>> futureOptionalNetworkPartyUUID) {
        // Cubecore start
        return fetchExistingFactionUUID(playerUUID).thenCompose(optional -> {
            if (optional.isPresent())
                return CompletableFuture.completedFuture(optional);
            else
        // Cubecore end
        return futureOptionalNetworkPartyUUID; // !
            // Cubecore start
        });
        // Cubecore end
    }
    public static CompletableFuture<String> handleModePartyName(UUID partyUuid, Supplier<CompletableFuture<String>> futureName) {
        // Cubecore start
        return fetchPgCallOptionalT("{? = call get_faction_name(?, ?)}", Types.VARCHAR, new Object[]{partyUuid, POSTGRESQL_SERVER_ID}, String.class)
                .thenCompose(optional -> {
                    if (optional.isPresent())
                        return CompletableFuture.completedFuture(optional.get());
                    else
        // Cubecore end
        return futureName.get();
                    // Cubecore start
                });
        // Cubecore end
    }
    public static String getModeKitName(Player p, String[] strings, String defaultKitName) {
        return strings.length > 0 ? strings[0] : defaultKitName;
    }
    public static boolean handleModeClaimCommand(String commandName, Player p) {
        switch (commandName) {
            // Cubecore start
            case "claimwarzone" -> {
                PlayerData data = playerDataCache.get(p);
                handleOpClaimArea(p, data.claimPos1, data.claimPos2, WARZONE_CLAIM);
                return true;
            }
            case "claimprotectedwarzone" -> {
                PlayerData data = playerDataCache.get(p);
                handleOpClaimArea(p, data.claimPos1, data.claimPos2, PROTECTED_WARZONE_CLAIM);
                return true;
            }
            case "claimprotectedroad" -> {
                PlayerData data = playerDataCache.get(p);
                handleOpClaimArea(p, data.claimPos1, data.claimPos2, PROTECTED_ROAD_CLAIM);
                return true;
            }
            case "claimoverworldroad" -> {
                PlayerData data = playerDataCache.get(p);
                handleOpClaimArea(p, data.claimPos1, data.claimPos2, OVERWORLD_ROAD_CLAIM);
                return true;
            }
            // Cubecore end
        }
        return false;
    }
    public static List<String> handleModeTabComplete(PartyTabCompleter commands, String commandName, String[] strings) {
        if (commandName.equals("faction")) {
            ArrayList<String> completes = new ArrayList<>(commands.handlePartyCompletes(strings));
            completes.addAll(handleFactionCompletes(strings));
            return completes;
        }
        return null;
    }
    private static List<String> handleFactionCompletes(String[] strings) {
        switch (strings.length) {
            case 1 -> {
                return List.of("claimchunk"
                        , "claim"
                        , "home"
                        , "sethome"
                        , "rename"
                        , "deposit"
                        , "withdraw"
                        , "unclaimall");
            }
        }
        return List.of();
    }
    public static void handleModeUnallied(AbstractPartyData party, UUID uuid) {
        // Cubecore start
        if (party instanceof FactionData factionData)
            factionData.handleNameplateUpdate(uuid, TeamType.NEUTRAL); // TODO -> this should be solo/neutrals but whatever
        // Cubecore end
    }
    public static void handleModeUnenemied(AbstractPartyData party, UUID uuid) {
        // Cubecore start
        if (party instanceof FactionData factionData && getOnlineFactions().anyMatch(facIter -> facIter.uuid.equals(uuid)))
            factionData.handleNameplateUpdate(uuid, TeamType.NEUTRAL);
        // Cubecore end
    }
    public static void handleModeAllied(AbstractPartyData party, UUID uuid) {
        // Cubecore start
        if (party instanceof FactionData factionData)
            factionData.handleNameplateUpdate(uuid, TeamType.ALLY);
        // Cubecore end
    }
    public static void handleModeEnemied(AbstractPartyData party, UUID uuid) {
        // Cubecore start
        if (party instanceof FactionData factionData && getOnlineFactions().anyMatch(facIteration -> facIteration.uuid.equals(uuid)))
            factionData.handleNameplateUpdate(uuid, TeamType.ENEMY);
        // Cubecore end
    }
    public static void handleModeRespawn(PlayerRespawnEvent e) {
        VariantHooks.handleVariantRespawn(e);
    }
    public static boolean handleModeReelIn(FishHook hook, PlayerFishEvent e, Player p) {
        // Cubecore start
        if (handleIsRestrictedMovementKothCheck(getClaim(new ClaimCoordinate(hook.getLocation())), e, p))
            return true;
        // Cubecore end
        return false;
    }
    public static void handleModeEntityLoad(Entity entity) {
    }
    public static void handleModeQuit(PlayerData data) {
        VariantHooks.handleVariantQuit(data);
    }
    public static void handleModeLoggerRejoin(PlayerData data) {
        VariantHooks.handleVariantLoggerRejoin(data);
    }
    public static void handleModeDisable() {
        VariantHooks.handleVariantDisable();
    }
    public static void handleModeQuitMessage(PlayerQuitEvent e, Player p, PlayerData data) {
        // Cubecore start // TODO -> upstream this?
        if (!p.isOp()) {
            data.getCurrentParties()
                    .forEach(party -> executeNetworkPartyMessage(party.uuid, fetchNonnullPartyName(party.uuid), e.quitMessage()));
            e.quitMessage(null);
        }
        // Cubecore end
    }
    public static void handleModeJoinArmor(Player p) {
    }
    public static void handleModeJoined(Player p) {
    }
    public static void handleModeBlockDamage(BlockDamageEvent e, Block block) {
        switch (block.getType()) {
            // Cubecore start
            case END_PORTAL_FRAME -> {
                ItemStack itemStack = e.getItemInHand();
                if (itemStack.getPersistentDataContainer().has(KEY_CROWBAR_ITEM)) {
                    Player p = e.getPlayer();
                    if (isUnbreakableClaim(getClaim(new ClaimCoordinate(block)), playerDataCache.get(p))) {
                        e.setCancelled(true);
                        return;
                    }
                    else {
                        block.breakNaturally();
                        itemStack.damage(1, p);
                        block.getWorld().dropItemNaturally(block.getLocation(), new ItemStack(Material.END_PORTAL_FRAME));
                    }
                }
            }
            // Cubecore end
        }
    }
    public static void handleModeRepair(CraftingInventory inventory, ItemStack result) {
    }
    public static CompletableFuture<Component> fetchModeClaimComponent(Object claim) {
        return claim instanceof UUID factionUUID // Cubecore
                // Cubecore start
                ? fetchFactionComponent(factionUUID)
                : null;
        // Cubecore end
    }
    public static void handleModeClaimMove(Player p, PlayerData data, Location location) {
        // Cubecore start
        if (!p.getGameMode().isInvulnerable() && capZones.get(new LocationCoordinate(location)) instanceof Integer postgresId)
            fetchOptionalDict(POSTGRES_POOL, "SELECT * FROM update_koths_capper_return_optional_data(?, ?)", new Object[]{postgresId, data.uuid})
                    .thenAccept(optionalDict -> optionalDict // TODO -> get starting max time (?)
                            .ifPresent(dict -> new ActiveKothData(data, p, (String) dict.get("name"), (Integer) dict.get("max_timer"), postgresId)));
        else if (data.activeKothData instanceof ActiveKothData activeKothData)
            activeKothData.doKnock(data, p.getKiller());
        // Cubecore end
    }
    public static void handleModeMoveEnd(Player p, PlayerData data) {
        // Cubecore start
        if (data.isPlayerAttackAirborne && ((LivingEntity) p).isOnGround())
            data.isPlayerAttackAirborne = false;
        // Cubecore end
    }
    private static CompletableFuture<Component> fetchFactionComponent(UUID postgresUUID) {
        return fetchPgCallNonnullT("{? = call get_faction_name(?, ?)}", Types.VARCHAR, new Object[]{postgresUUID, POSTGRESQL_SERVER_ID}, String.class)
                .thenCompose(factionName ->
                        CompletableFuture.completedFuture(getFocusComponent(factionName)));
    }
    public static void handleModeProjectile(EntityShootBowEvent e) {
    }
    public static void handleModeShootBow(EntityShootBowEvent e, Player p) {
        // Cubecore start
//            PlayerData data = playerDataMap.get(p);
//            if (data.cubecoreClass != null && data.cubecoreClass.equals(CLASS_CUBECORE_ARCHER))
//                archerDistanceArrows.put(aa, aa.getLocation());
        // Cubecore end
    }
    public static void handleModeExhaustion(EntityExhaustionEvent e, Player p, PlayerData data) {
    }
    public static boolean handleModePotionEffect(EntityPotionEffectEvent e, Player p, PotionEffect potionEffect, PotionEffectType potionEffectType, EntityPotionEffectEvent.Cause cause) {
        // Cubecore start
//            if (cause.equals(EntityPotionEffectEvent.Cause.ARROW)) {
//                if (DEBUFF_EFFECT_TYPES.contains(e.getNewEffect().getType())) {
//                    e.getModifiedType()
//                }
////                switch (e.getNewEffect().getType()) {
////                    case PotionEffectType.LONG_SLOWNESS, LONG_WEAKNESS, STRONG_HARMING, LONG_POISON, LONG_SLOW_FALLING ->
////                            handleDebuffArrow(data, p, e, GAPPLE_CD * 2);
////                    case SLOWNESS, STRONG_SLOWNESS, POISON, STRONG_POISON, WEAKNESS, SLOW_FALLING, HARMING ->
////                            handleDebuffArrow(data, p, e, GAPPLE_CD);
////                }
//            }
        if (PLAYER_DEBUFF_EFFECT_CAUSES.contains(cause)) {
            if (potionEffectType.equals(STRENGTH) && bardStrengthLevel < potionEffect.getAmplifier()) {
                e.setCancelled(true); // TODO just make strength not affect pvp damage?
                p.sendMessage(getDangerComponent("strength effect cancelled"));
                return true;
            }
            else if (potionEffectType.equals(REGENERATION) && bardRegenLevel < potionEffect.getAmplifier()) {
                e.setCancelled(true);
                p.sendMessage(getDangerComponent("regen effect cancelled"));
                return true;
            }
            else if (potionEffectType.equals(FIRE_RESISTANCE)) { // TODO config + invis
                e.setCancelled(true);
                p.addPotionEffect(new PotionEffect(FIRE_RESISTANCE, (int) Math.round((double) potionEffect.getDuration() * .625), 0));
                return true;
            } else if (potionEffectType.equals(INVISIBILITY)) {
                e.setCancelled(true);
                p.addPotionEffect(new PotionEffect(INVISIBILITY, (int) Math.round((double) potionEffect.getDuration() * .625), 0));
                return true;
            }
        }
        // Cubecore end
        return false;
    }
    // Cubecore start
    private static final EnumSet<EntityPotionEffectEvent.Cause> PLAYER_POTION_EFFECT_CAUSES = EnumSet.of(ARROW, AREA_EFFECT_CLOUD, POTION_DRINK, POTION_SPLASH);
    // Cubecore end
    public static void handleModePlayerInventoryClick(InventoryClickEvent e, ItemStack is) {
    }
    public static boolean isModeShulkerLocked(PlayerData data, Inventory clickInv) {
        return data.shulkerCd < getShulkerTimer(data);
    }
    public static void handleModeInventoryType(InventoryClickEvent e, Inventory clickInv, ItemStack is) {
    }
    public static void handleModeClickedItem(InventoryClickEvent e, HumanEntity p) {
    }
    public static void handleModeCursorItem(InventoryClickEvent e, Inventory clickInv, HumanEntity p) {
    }
    public static boolean handleModeSignInteract(PlayerOpenSignEvent e, Player p, Sign sign) {
        // Cubecore start
        if (sign.getPersistentDataContainer().get(KEY_SELL_SIGN_STRING, PersistentDataType.STRING) instanceof String string && sign.getPersistentDataContainer().get(KEY_SELL_SIGN_VALUE, PersistentDataType.INTEGER) instanceof Integer price) {
            e.setCancelled(true);
            Material sellMaterial = Material.matchMaterial(string);
            if (!p.getInventory().getItemInMainHand().getType().equals(sellMaterial)) {
                p.sendMessage("invalid (hand item)");
                return true;
            }
            else {
                int grossProfit = price * p.getInventory().getItemInMainHand().getAmount();
                p.getInventory().setItemInMainHand(null);
                fetchSqliteNonnullT(UPDATE_ADD_CURRENT_BALANCE_RETURNING_NEW_BALANCE, new Object[]{grossProfit, playerDataCache.get(p).sqliteId}, "current_balance", Integer.class)
                        .thenAccept(currentBalance ->
                                p.sendMessage(getNormalComponent("sold: " + grossProfit + ". new balance: " + currentBalance)));
                return true;
            }
        }
        else if (sign.getPersistentDataContainer().get(KEY_BUY_SIGN_VALUE, PersistentDataType.INTEGER) instanceof Integer price) {
            e.setCancelled(true);

            fetchSqliteOptionalT(UPDATE_SUBTRACT_CURRENT_BALANCE_RETURNING_OPTIONAL_NEW_BALANCE, new Object[]{price, playerDataCache.get(p).sqliteId, price}, "current_balance", Integer.class)
                    .thenAccept(optional -> {
                        if (optional.isEmpty())
                            p.sendMessage("invalid (balance)");
                        else {
                            p.sendMessage("done. new balance: " + optional.get());
                            handleGivePlayerItem(p.getInventory(), p, ItemStack.deserializeBytes(sign.getPersistentDataContainer().get(KEY_BUY_SIGN_ITEM_BYTE_ARRAY, PersistentDataType.BYTE_ARRAY)));
                        }
                    });
            return true;
        }
        // Cubecore end
        return false;
    }
    public static void handleModeEntityUnload(Entity entity) {
    }
    public static void handleModeDropItem(PlayerDropItemEvent e) {
    }
    public static void handleModeLingering(AreaEffectCloudApplyEvent e, Player p) {
        // Cubecore start
        if (playerDataCache.get(p).currentCubecoreClass instanceof CubecoreClass cubecoreClass)
            switch (cubecoreClass) {
                case BARD -> {
                    PotionType type = e.getEntity().getBasePotionType();
                    if (BARD_LINGERING_BUFF_EFFECTS.contains(type)) {
                        FactionData factionData = playerDataCache.get(p).getNullableFaction();
                        e.getAffectedEntities().removeIf(entity -> {
                            if (entity instanceof Player player &&
                                    (player != p && (factionData == null || !factionData.equals(playerDataCache.get(player).getNullableFaction())))) {
                                entity.sendActionBar(getNormalComponent("hostile bard effect cloud buff negated"));
                                return true;
                            }

                            return false;
                        });
                    } else if (BARD_LINGERING_DEBUFF_EFFECTS.contains(type)) {
                        FactionData factionData = playerDataCache.get(p).getNullableFaction();
                        e.getAffectedEntities().removeIf(entity -> {
                            if (entity instanceof Player player &&
                                    (player != p && (factionData == null || factionData.equals(playerDataCache.get(player).getNullableFaction())))) {
                                entity.sendActionBar(getNormalComponent("friendly bard effect cloud debuff negated"));
                                return true;
                            }

                            return false;
                        });
                    }
                }
                case WARRIOR -> {
                    if (DEBUFF_EFFECTS.contains(e.getEntity().getBasePotionType())) {
                        FactionData factionData = playerDataCache.get(p).getNullableFaction();
                        e.getAffectedEntities().removeIf(entity -> {
                            if (entity instanceof Player player &&
                                    (player != p && (factionData == null || factionData.equals(playerDataCache.get(player).getNullableFaction())))) {
                                entity.sendActionBar(getNormalComponent("friendly bard effect cloud debuff negated"));
                                return true;
                            }

                            return false;
                        });
                    }
                }
            }
        // Cubecore end
    }
    public static boolean handleModeBlockPlaceDenied(BlockPlaceEvent e, Block block, Object blockClaim) {
        // Cubecore start
        if (capZones.containsKey(new LocationCoordinate(block)) || blockClaim.equals(OVERWORLD_ROAD_CLAIM)) {
            e.setCancelled(true);
            return true;
        } // TODO ? zero blocks placed here, shulker blocks placed in placeless_claims, event_placable blocks placed in foreign claims
        // Cubecore end
        return false;
    }
    public static int getModeClaimTimer(Material blockType) {
        return CLAIM_BLOCK_TIMER;
    }
    public static boolean isModePlacelessClaim(Object blockClaim) {
        return blockClaim instanceof String && PLACELESS_CLAIMS.contains(blockClaim); // Cubecore
    }
    public static boolean handleModeForeignClaimPlace(BlockPlaceEvent e, Player p, Object blockClaim) {
        PlayerData data = playerDataCache.get(p);
        if (blockClaim instanceof UUID factionUUID &&
                (!(data.playerFightTracker instanceof PlayerFightTracker playerFightTracker) || !(playerFightTracker.statTracker instanceof FightTracker fightTracker) || !ModeHooks.fightPartiesContains(fightTracker, factionUUID))) {
            e.setCancelled(true);
            return true;
        }
        return false;
    }
    public static void handleModeSurvivalPlaced(Block block) {
        // Cubecore start
        if (block.getType().equals(Material.ANCIENT_DEBRIS))
            chatOres.add(block);
        // Cubecore end
    }
    public static void handleModeBlockPlaced(BlockPlaceEvent e) {
    }
    public static void handleModeRoadDrops(BlockBreakEvent e, Object blockClaim) {
        // Cubecore start
        if (blockClaim instanceof String string && ROAD_CLAIMS.contains(string))
            e.setDropItems(false);
        // Cubecore end
    }
    public static boolean handleModeClaimBreakDenied(BlockBreakEvent e, Player p, Block block, Material blockType) {
        e.setCancelled(true);
        return true;
    }
    public static void handleModeClaimRebreak(BlockBreakEvent e, Block block) {
    }
    public static void handleModeBlockBroken(BlockBreakEvent e, Player p, Block block, Object blockClaim) {
        // Cubecore start
        if (block instanceof Sign sign && sign.getPersistentDataContainer().get(KEY_SUBCLAIM, PersistentDataType.STRING) instanceof String factionUUIDString && UUID.fromString(factionUUIDString).equals(blockClaim)) {
            switch (PlainTextComponentSerializer.plainText().serialize(sign.getSide(Side.FRONT).line(0))) {
                case "[Subclaim]" -> {

                }
            }
            e.setCancelled(true);
            return; // TODO officer+
        }
        switch (block.getType()) {
            case DIAMOND_ORE, DEEPSLATE_DIAMOND_ORE -> {
                Integer broadCastedAmount = !chatOres.contains(block) && p.getInventory().getItemInMainHand().getEnchantmentLevel(Enchantment.SILK_TOUCH) == 0
                        ? handleOreBroadcastGetAmount(p, block)
                        : null;

                if (!p.getInventory().getItemInMainHand().getEnchantments().containsKey(Enchantment.SILK_TOUCH)) {
                    PlayerData data = playerDataCache.get(p);
                    UUID factionUUID = data.getNullableFaction() instanceof FactionData factionData ? factionData.uuid : null;
                    fetchNonnullDict(POSTGRES_POOL, "SELECT * FROM handle_diamond_ores_mined_upsert_return_results(?, ?, ?, ?)", new Object[]{data.uuid, POSTGRESQL_SERVER_ID, 1, factionUUID})
                            .thenAccept(dict -> {
                                data.diamondsMinedCache = (int) dict.get("user_diamonds_mined");
                                if (broadCastedAmount != null) {
                                    p.sendMessage(getConsoleComponent("current diamonds mined: ~" + (data.diamondsMinedCache - 1 + broadCastedAmount)));
                                    if (factionUUID != null)
                                        executeNetworkPartyMessage(factionUUID, fetchNonnullPartyName(factionUUID), getConsoleComponent("current diamonds mined: ~" + ((Integer) dict.get("faction_diamonds_mined") - 1 + broadCastedAmount)));
                                }
                            });
                }
//                    else //TODO hey

            }
            case EMERALD_ORE, DEEPSLATE_EMERALD_ORE -> {
                if (!chatOres.contains(block) && p.getInventory().getItemInMainHand().getEnchantmentLevel(Enchantment.SILK_TOUCH) == 0)
                    handleOreBroadcastGetAmount(p, block);
            }
            case ANCIENT_DEBRIS -> { // TODO -> track stats, has to be done by tracking furnace
                if (!chatOres.contains(block))
                    handleOreBroadcastGetAmount(p, block);
            }

            case SPAWNER -> {
                if (block.getWorld().getName().equals("world")) {

                    CreatureSpawner creatureSpawner = (CreatureSpawner) block.getState();

                    if (p.getInventory().getItemInMainHand().getPersistentDataContainer().has(KEY_CROWBAR_ITEM)) {

                        p.getInventory().getItemInMainHand().damage(1000, p);

                        ItemStack spawner = new ItemStack(Material.SPAWNER);

                        String spawnerEggName = creatureSpawner.getSpawnedType().name() + "_SPAWN_EGG";
                        ItemStack spawnerEgg = new ItemStack(Material.getMaterial(spawnerEggName));

                        block.getWorld().dropItemNaturally(block.getLocation(), spawner);
                        block.getWorld().dropItemNaturally(block.getLocation(), spawnerEgg);
                    }
                    else {
                        e.setCancelled(true);

                        if (creatureSpawner.getPersistentDataContainer().has(KEY_CUBECORE_SPAWNER))
                            p.sendMessage(getFocusComponent("spawner inactive. will not be functional or breakable unless claimed"));
                        else if (!blockClaim.equals(WARZONE_CLAIM)) {
                            ExperienceOrb experienceOrb = (ExperienceOrb) creatureSpawner.getWorld().spawnEntity(creatureSpawner.getLocation(), EntityType.EXPERIENCE_ORB);
                            experienceOrb.setExperience(e.getExpToDrop());
                            creatureSpawner.getPersistentDataContainer().set(KEY_CUBECORE_SPAWNER, PersistentDataType.BOOLEAN, Boolean.TRUE);
                            creatureSpawner.update();
                        }

                        return;
                    }
                }
            }
        }

        int fortuneLevel = p.getInventory().getItemInMainHand().getEnchantmentLevel(Enchantment.FORTUNE);
        if (fortuneLevel != 0)
            e.setExpToDrop(e.getExpToDrop() * getCubecoreLootingModifier(fortuneLevel));
        // Cubecore end
    }
    private static int floodFill(Block block, Material blockType) {
        if (block == null || !block.getType().equals(blockType) || chatOres.contains(block))
            return 0;

        chatOres.add(block);
        int count = 1;

        count += floodFill(block.getRelative(BlockFace.NORTH), blockType);
        count += floodFill(block.getRelative(BlockFace.SOUTH), blockType);
        count += floodFill(block.getRelative(BlockFace.EAST), blockType);
        count += floodFill(block.getRelative(BlockFace.WEST), blockType);
        count += floodFill(block.getRelative(BlockFace.UP), blockType);
        count += floodFill(block.getRelative(BlockFace.DOWN), blockType);
        count += floodFill(block.getRelative(BlockFace.NORTH_EAST), blockType);
        count += floodFill(block.getRelative(BlockFace.NORTH_WEST), blockType);
        count += floodFill(block.getRelative(BlockFace.SOUTH_EAST), blockType);
        count += floodFill(block.getRelative(BlockFace.SOUTH_WEST), blockType);
        // TODO this doesn't get up-north-east etc

        return count;
    }
    private static int handleOreBroadcastGetAmount(Player p, Block block) {
        Material blockType = block.getType();

        int oresFound = floodFill(block, blockType);
        Bukkit.broadcast(getConsoleComponent(p.getName() + " has found " + oresFound + " " + blockType));
        return oresFound;
    }
    public static void handleModeStomp(EntityDamageEvent e) {
    }
    public static void handleModePlayerDamaged(EntityDamageEvent e, Player p, PlayerData data) {
        // Cubecore start
        if (data.isPlayerAttackAirborne && e.getCause().equals(EntityDamageEvent.DamageCause.FALL))
            doTotemDisable(p, e.getFinalDamage());
        // Cubecore end
    }
    public static boolean isModeLoggerGappleReady(LoggerData piglinData) {
        return piglinData.playerData.gappleTimer.timer == 0; // Cubecore
    }
    public static void handleModeLoggerGapple(LoggerData piglinData) {
        PlayerData data = piglinData.playerData;
        // Cubecore start
        handleScoreboardTimer(data.gappleTimer, GAPPLE_CD, data, data.uuid, data.sqliteId);
        // Cubecore end
    }
    public static boolean isModeLoggerOppleReady(LoggerData piglinData) {
        return piglinData.playerData.oppleTimer.timer == 0; // Cubecore
    }
    public static void handleModeLoggerOpple(LoggerData piglinData) {
        PlayerData data = piglinData.playerData;
        // Cubecore start
        handleScoreboardTimer(data.oppleTimer, OPPLE_CD, data, data.uuid, data.sqliteId);
        // Cubecore end
    }
    public static void handleModeEntityDamage(EntityDamageEvent e) {
    }
    public static void sendModeServerChat(PlayerData data, Component prefixedColoredName, Component publicMessageBody) {
        // Cubecore start
//                                                                        Component message = prefixedColoredName.append(publicMessageBody);
//                                                                        for (Player player : Bukkit.getOnlinePlayers())
//                                                                            player.sendMessage(message);
        // Cubecore end

        // Cubecore start
        if (!(data.getNullableFaction() instanceof FactionData factionData)) {
            Component neutralMsg = Component.text("[-] ", NamedTextColor.WHITE)
                    .append(prefixedColoredName)
                    .append(publicMessageBody);
            for (Player player : Bukkit.getOnlinePlayers())
                player.sendMessage(neutralMsg);
        } else
            fetchNonnullPartyName(factionData.uuid)
                    .thenAccept(name -> {
                        String preparedFactionName = "[" + name + "] ";
                        Component neutralMsg = Component.text(preparedFactionName, factionData.getIsAbsolutelyRiskingRaidable() ? NamedTextColor.YELLOW : NamedTextColor.WHITE)
                                .append(prefixedColoredName)
                                .append(publicMessageBody);
                        Component teammateMsg = Component.text(preparedFactionName, NamedTextColor.GREEN)
                                .append(prefixedColoredName)
                                .append(publicMessageBody);
                        Component enemyMsg = Component.text(preparedFactionName, NamedTextColor.RED)
                                .append(prefixedColoredName)
                                .append(publicMessageBody);
                        Component allyMsg = Component.text(preparedFactionName, NamedTextColor.AQUA)
                                .append(prefixedColoredName)
                                .append(publicMessageBody);
                        for (Player player : Bukkit.getOnlinePlayers()) {
                            if (playerDataCache.get(player).getActiveMutableParty()[0] instanceof AbstractPartyData party) {
                                if (party == factionData)
                                    player.sendMessage(teammateMsg);
                                else if (party.allyCache.contains(factionData.uuid))
                                    player.sendMessage(allyMsg);
                                else if (party.enemyCache.contains(factionData.uuid))
                                    player.sendMessage(enemyMsg);
                                else
                                    player.sendMessage(neutralMsg);
                            } else
                                player.sendMessage(neutralMsg);
                        }
                    });
        // Cubecore end
    }
    public static void handleModeChatType(AsyncChatEvent e, Player p, PlayerData data, Component coloredName, String chatType) {
        // Cubecore start
        if (chatType.equals(CHAT_FACTION)) {
            Component partyMessageBody = e.originalMessage().color(NamedTextColor.GREEN);
            Component message = coloredName.append(partyMessageBody);
            if (data.getNullableFaction() instanceof FactionData factionData)
                executeNetworkPartyMessage(factionData.uuid, fetchNonnullPartyName(factionData.uuid), message);
            else
                p.sendMessage(message);
        }
        // Cubecore end
    }
    public static void handleModeLaunch(PlayerLaunchProjectileEvent e) {
        switch (e.getProjectile().getType()) {
            // Cubecore start
            case ENDER_PEARL -> {
                Player p = e.getPlayer();
                PlayerData data = playerDataCache.get(p);
                if (data.movementTimer.timer == 0) { // TODO || data.movementSpamBuffer[0] > 0
                    handleScoreboardTimer(data.movementTimer, PEARL_CD, data, data.uuid, data.sqliteId);
                    doClientMovementTimers(p, tickPEARL_CD); // TODO move to onsuccessfulteleport probably
                } else {
//                    e.setCancelled(true);
                    e.getProjectile().remove(); // TODO this is a temporary bug surely
                    p.sendMessage(getDangerComponent("cancelled (cooldown)"));
                }
            }
            case WIND_CHARGE -> {
                Player p = e.getPlayer();
                PlayerData data = playerDataCache.get(p);
                ScoreboardTimer scoreboardTimer = data.movementTimer;

//                if (handleIsRestrictedMovementKothCheck(data.currentClaim, e, p))
//                    return; // TODO ?
                if (scoreboardTimer.timer == 0) {
                    handleScoreboardTimer(scoreboardTimer, GRAPPLE_CD, data, data.uuid, data.sqliteId);
                    scoreboardTimer.optionalSpamBuffer = Math.max(scoreboardTimer.optionalSpamBuffer, CONSUMABLE_BUFFER);
                }
                else if (scoreboardTimer.optionalSpamBuffer > 0) {
                    p.addPotionEffect(getCombatGlow(CHORUS_CD * 20));
                    handleScoreboardTimer(scoreboardTimer, CHORUS_CD, data, data.uuid, data.sqliteId);
                    handleCombatTag(data, data.movementTimer.timer);
                }
                else {
                    e.setCancelled(true);
                    p.sendMessage(getDangerComponent("cancelled (cooldown)"));
                }
            }
            // Cubecore end
        }
    }
    public static void handleModeSplash(PotionSplashEvent e, Player p, PotionType potionType) {
        // Cubecore start
        if (!e.getPotion().getItem().getType().equals(Material.LINGERING_POTION)) {
            if (DEBUFF_EFFECTS.contains(potionType) && getClaim(new ClaimCoordinate(p.getLocation())).equals(SPAWN_CLAIM))
                for (LivingEntity entity : e.getAffectedEntities())
                    if (entity instanceof Player p1 && p != p1) e.setIntensity(entity, 0);

            PlayerData data = playerDataCache.get(p);
            if (data.currentCubecoreClass instanceof CubecoreClass cubecoreClass && data.getNullableFaction() instanceof FactionData factionData) {
                switch (cubecoreClass) {
                    case BARD -> {
                        if (BARD_LINGERING_DEBUFF_EFFECTS.contains(potionType))
                            for (LivingEntity entity : e.getAffectedEntities())
                                if (entity instanceof Player && factionData.equals(playerDataCache.get(entity).getNullableFaction())) {
                                    e.setIntensity(entity, 0);
                                    p.sendMessage("peel debuff negated on " + entity.getName());
                                    entity.sendMessage(p.getName() + " peel debuff negated");
                                } else
                                    e.setIntensity(p, 0);
                        else if (BARD_LINGERING_BUFF_EFFECTS.contains(potionType))
                            for (LivingEntity entity : e.getAffectedEntities())
                                if (entity instanceof Player && !factionData.equals(playerDataCache.get(entity).getNullableFaction())) {
                                    e.setIntensity(entity, 0);
                                    p.sendMessage("buff negated on " + entity.getName());
                                    entity.sendMessage(p.getName() + " buff negated");
                                }
                    }
                    case WARRIOR -> {
                        if (DEBUFF_EFFECTS.contains(potionType)) {
                            for (LivingEntity entity : e.getAffectedEntities())
                                if (entity instanceof Player && factionData.equals(playerDataCache.get(entity).getNullableFaction())) {
                                    e.setIntensity(entity, 0);
                                    p.sendMessage("debuff negated on " + entity.getName());
                                    entity.sendMessage(p.getName() + " debuff negated");
                                } else
                                    e.setIntensity(p, 0);
                        }
                    }
                }
            }
            if (potionType != null && !isBardPassiveDebuffingEnabled) {
                switch (potionType) {
                    case LONG_POISON -> {
                        for (Entity entity : e.getAffectedEntities())
                            if (entity instanceof Player p1) {
                                p1.addPotionEffect(new PotionEffect(PotionEffectType.POISON, (int) (e.getIntensity(p1) * 900), 0));
                                e.setIntensity(p1, 0);
                                p.sendMessage(getDangerComponent("effect nerfed (player)"));
                            }
                    }
                    case LONG_SLOWNESS -> {
                        for (Entity entity : e.getAffectedEntities())
                            if (entity instanceof Player p1) {
                                p1.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, (int) (e.getIntensity(p1) * 1800), 0));
                                e.setIntensity(p1, 0);
                                p.sendMessage(getDangerComponent("effect nerfed (player)"));
                            }
                    }
                    case LONG_WEAKNESS -> {
                        for (Entity entity : e.getAffectedEntities())
                            if (entity instanceof Player p1) {
                                p1.addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, (int) (e.getIntensity(p1) * 1800), 0));
                                e.setIntensity(p1, 0);
                                p.sendMessage(getDangerComponent("effect nerfed (player)"));
                            }
                    }
                }
            }
        }
        // Cubecore end
    }
    public static void handleModeConsume(PlayerItemConsumeEvent e, Player p) {
        switch (e.getItem().getType()) {
            // Cubecore start
            case GOLDEN_APPLE ->
                    handleGappleCd(p, playerDataCache.get(p), e);
            case FIREWORK_ROCKET -> {
                if (playerDataCache.get(p).movementTimer.timer != 0) { // TODO -> spam buffer
                    e.setCancelled(true);
                    p.sendMessage(getDangerComponent("cancelled (cooldown)"));
                }
            }
            case HONEY_BOTTLE -> {
                PlayerData data = playerDataCache.get(p);
                if (data.gappleTimer.timer != 0 && data.movementTimer.timer == 0) {
                    e.setCancelled(true);
                    return;
                }
                if (e.getItem().getItemMeta().getPersistentDataContainer().has(KEY_ANTIDOTE)) {
                    boolean hasPoison = p.getPotionEffect(PotionEffectType.POISON) != null;
                    boolean hasSlowness = p.getPotionEffect(SLOWNESS) != null;
                    boolean hasWeakness = p.getPotionEffect(PotionEffectType.WEAKNESS) != null;
                    int counter = (hasPoison ? 1 : 0) + (hasSlowness ? 1 : 0) + (hasWeakness ? 1 : 0);
                    if (data.movementTimer.timer == 0 || counter <= 1) {
                        if (hasPoison)
                            handleGappleCd(p, data, e);
                        if (hasSlowness) {
                            p.removePotionEffect(SLOWNESS);
                            handleGappleCd(p, data, e);
                        }
                        if (hasWeakness) {
                            p.removePotionEffect(PotionEffectType.WEAKNESS);
                            handleGappleCd(p, data, e);
                        }
                        return;
                    }
                    else {
                        e.setCancelled(true);
                        p.sendMessage(getDangerComponent("cancelled (cooldown)"));
                    }
                }
                else {
                    if (p.getPotionEffect(PotionEffectType.POISON) != null)
                        handleGappleCd(p, data, e);
                    else if (p.getPotionEffect(SLOWNESS) != null) {
                        p.removePotionEffect(SLOWNESS);
                        handleGappleCd(p, data, e);
                    }
                    else if (p.getPotionEffect(PotionEffectType.WEAKNESS) != null) {
                        p.removePotionEffect(PotionEffectType.WEAKNESS);
                        handleGappleCd(p, data, e);
                    }
                }
            }
            case MILK_BUCKET -> {
                if (e.getItem().getItemMeta().getPersistentDataContainer().has(KEY_ANTIDOTE)) {
                    e.setCancelled(true);
                    PlayerData data = playerDataCache.get(p);
                    if (data.antidoteMilkTimer.timer != 0) {
                        p.sendMessage(getDangerComponent("cancelled (antidoteMilk cd)"));
                        return;
                    }
                    p.getInventory().setItemInMainHand(new ItemStack(Material.BUCKET));
                    p.setFoodLevel(Math.min(p.getFoodLevel() + 4, 20));
                    p.setSaturation(Math.min(p.getSaturation() + 9.6F, 20));
                    p.removePotionEffect(POISON);
                    p.removePotionEffect(SLOWNESS);
                    p.removePotionEffect(WEAKNESS);
                    p.addPotionEffects(List.of(new PotionEffect(FIRE_RESISTANCE, 3600, 0), new PotionEffect(ABSORPTION, 2400, 0), new PotionEffect(REGENERATION, 100, 1)));
                    handleScoreboardTimer(data.antidoteMilkTimer, ANTIDOTE_MILK_CD, data, data.uuid, data.sqliteId);
                }
            }
            // Cubecore end
        }
    }
    private static void handleGappleCd(Player p, PlayerData data, Cancellable e) {
        if (data.gappleTimer.timer == 0) {
            handleScoreboardTimer(data.gappleTimer, GAPPLE_CD, data, data.uuid, data.sqliteId);
            data.gappleTimer.optionalSpamBuffer = CONSUMABLE_BUFFER;
        }
        else if (data.gappleTimer.optionalSpamBuffer > 0) {
            p.addPotionEffect(getCombatGlow(GAPPLE_CD));
            UUID uuid = data.uuid;
            int sqliteId = data.sqliteId;
            handleScoreboardTimer(data.gappleTimer, GAPPLE_CD, data, uuid, sqliteId);
            data.gappleTimer.optionalSpamBuffer = CONSUMABLE_BUFFER;
        }
        else {
            e.setCancelled(true);
            p.sendMessage(getDangerComponent("cancelled (cooldown)"));
        }
    }
    public static boolean handleModeEntityDeathStart(EntityDeathEvent e) {
        // Cubecore start
        EntityDamageEvent entityDamageEvent = e.getEntity().getLastDamageCause();
        if (entityDamageEvent != null && entityDamageEvent.getDamageSource().getCausingEntity() instanceof Player p) {
            LivingEntity entity = e.getEntity();
            Map<Enchantment, Integer> enchantments = p.getInventory().getItemInMainHand().getEnchantments();
            Object claim = getClaim(new ClaimCoordinate(entity.getLocation()));
            if (enchantments.containsKey(Enchantment.LOOTING)) {
                e.setDroppedExp(e.getDroppedExp() * getCubecoreLootingModifier(enchantments.get(Enchantment.LOOTING)));

                if (entity.getType().equals(EntityType.ENDERMAN) && entity.getWorld().getEnvironment().equals(World.Environment.THE_END) &&
                        (!claim.equals(PROTECTED_WARZONE_CLAIM))) {
                    e.getDrops().clear();
//                    e.getDrops().addAll(Bukkit.getLootTable(entityType.getKey()).populateLoot(new Random(), new LootContext.Builder(entity.getLocation()).build()));
                    p.sendMessage(getDangerComponent("enderman looting drops disabled in outer end"));
                }
            }
            if (VariantHooks.handleVariantDeathStart(e, p, claim))
                return true;
        }
        // Cubecore end
        return false;
    }
    public static boolean handleModeAttackProtected(EntityDamageByEntityEvent e, Player p, PlayerData data, PlayerData data1) {
        return VariantHooks.handleVariantAttackProtected(e, p, data, data1);
    }
    public static void handleModePickup(PlayerAttemptPickupItemEvent e) {
        VariantHooks.handleVariantPickup(e);
    }
    public static boolean isModeWarpsDisabled() {
        return false;
    }
    public static boolean isModeLoggerTotemReady(LoggerData loggerData) {
        return loggerData.playerData.totemTimer.timer == 0; // Cubecore
    }
    public static void handleModeEntityDeath(EntityDeathEvent e) {
    }
    public static void handleModeCreatureSpawn(CreatureSpawnEvent e) {
    }
    public static void handleModeDeathStart(PlayerData data, LivingEntity playerEntity) {
        // Cubecore start
        playerEntity.getAttribute(Attribute.ARMOR).setBaseValue(0);
        if (data.currentCubecoreClass != null)
            doClassRemove(playerEntity, data);
        if (data.activeKothData instanceof ActiveKothData activeKothData)
            activeKothData.doKnock(data, playerEntity.getKiller());
        data.movementTimer.timer = 0;
        // Cubecore end
    }
    public static void handleModeKillStreak(PlayerData data, LivingEntity playerEntity, Player p1, Integer killStreak, CompletableFuture<Integer> futureDeathId, Location deathLocation) {
    }
    public static void handleModeDtrDeath(PlayerData data, Player killer) {
        // Cubecore start
        if (data.getNullableFaction() instanceof FactionData faction) {
            CompletableFuture<String> futureFactionName = fetchNonnullPartyName(faction.uuid);
            fetchNonnullDict(POSTGRES_POOL, "SELECT * FROM handle_dtr_death_return_result(?, ?, ?, ?)", new Object[]{faction.uuid, POSTGRESQL_SERVER_ID, faction.getOnlineRosterPlayerDataStream().map(dataIteration -> dataIteration.uuid).distinct().toArray(UUID[]::new), 1})
                    .thenAccept(dict -> {
                        faction.handleExecuteRegenNotificationsTask();
                        float newDtr = (float) dict.get("current_minimum_dtr");
                        executeNetworkPartyMessage(faction.uuid, futureFactionName, getFocusComponent("current dtr: " + newDtr + ". current dtr freeze: " + dict.get("dtr_freeze_timer") + "s (" + dict.get("frozen_until") + ")"));
                        if (killer != null)
                            futureFactionName.thenAccept(factionName -> {
                                Component killerMsg = getFocusComponent(factionName + " dtr: " + newDtr);
                                List<? extends AbstractPartyData> parties = playerDataCache.get(killer).getCurrentParties().toList();
                                if (!parties.isEmpty())
                                    parties
                                            .forEach(party -> party.getOnlineRosterPlayerStream()
                                                    .forEach(playerIteration -> playerIteration.sendMessage(killerMsg)));
                                else
                                    killer.sendMessage(killerMsg);
                            });
                        if (!(newDtr > 0))
                            fetchNonnullPartyName(faction.uuid)
                                    .thenAccept(factionName ->
                                            Bukkit.broadcast(getFocusComponent(factionName + " is raidable. current dtr: " + newDtr))); // TODO -> home coords
                    });
        }
        // Cubecore end
    }
    public static void handleModeDeathEnd(EntityDeathEvent e, PlayerData data, LivingEntity playerEntity, ItemStack[] playerInventory) {
    }
    public static void handleModePearlHit(ProjectileHitEvent e, Player p, EnderPearl enderPearl) {
        if (enderPearl.getShooter() instanceof Piglin piglin && loggerDataCache.containsKey(piglin))
            piglin.damage(5);

        // Cubecore start
        if (getClaim(new ClaimCoordinate(enderPearl.getLocation())).equals(SPAWN_CLAIM) && !playerDataCache.get(p).currentClaim.equals(SPAWN_CLAIM)) {
            e.setCancelled(true);
            p.sendMessage(getDangerComponent("invalid (entering spawn)"));
            enderPearl.remove();
            return;
        }
        else if (e.getHitBlock() != null && e.getHitBlock().getType().equals(Material.END_GATEWAY) && playerDataCache.get(p).combatTag != 0) {
            e.setCancelled(true);
            p.sendMessage(getDangerComponent("cancelled (tagged)"));
            enderPearl.remove();
            return;
        }
        // Cubecore end
    }
    public static void handleModeProjectileHit(ProjectileHitEvent e, Player p) {
        switch (e.getEntity().getType()) {
            // Cubecore start
            case POTION -> {
                ThrownPotion tp = (ThrownPotion) e.getEntity();
                if (rogueDebuffs.containsKey(tp)) {
                    p = Bukkit.getPlayer(rogueDebuffs.get(tp));
                    tp.setShooter(p);
                    rogueDebuffs.remove(tp);
                }
                if (p != null) {
                    PlayerData data = playerDataCache.get(p);
                    if (e.getHitEntity() instanceof Player p1 && data.getNullableFaction() instanceof FactionData factionData) {
                        PotionType potionType = tp.getPotionMeta().getBasePotionType();
                        boolean isTeammate = factionData.getOnlineRosterPlayerStream()
                                .anyMatch(player -> player == p1);
                        if (BUFF_ARROW_CLASSES.contains(data.currentCubecoreClass)) {
                            if (BARD_LINGERING_DEBUFF_EFFECTS.contains(potionType) && isTeammate) {
                                doPotionWarp(tp, e, p1, p);
                                return;
                            } else if (BARD_LINGERING_BUFF_EFFECTS.contains(potionType) && !isTeammate) {
                                doPotionWarp(tp, e, p1, p);
                                return;
                            }
                        } else if (OFFENSIVE_CHASE_CLASSES.contains(data.currentCubecoreClass) && DEBUFF_EFFECTS.contains(potionType) && isTeammate) {
                            doPotionWarp(tp, e, p1, p);
                            return;
                        }
                    }
                }
            }
            case ARROW -> {
                Arrow aa = (Arrow)e.getEntity();
                if (archerArrows.containsKey(aa)) {
                    p = Bukkit.getPlayer(archerArrows.get(aa));
                    aa.setShooter(p);
                    archerArrows.remove(aa);
                }
                if (p != null) {
                    if (e.getHitEntity() instanceof Player p1) {
                        PlayerData data = playerDataCache.get(p);
                        if (data.getNullableFaction() instanceof FactionData factionData) {
                            boolean isTeammate = factionData.getOnlineRosterPlayerStream()
                                    .anyMatch(player -> player == p1);
                            if (CHASE_CLASSES.contains(data.currentCubecoreClass) && isTeammate
                                    && (aa.getBasePotionType() == null || DEBUFF_EFFECTS.contains(aa.getBasePotionType()))) {
                                doArrowWarp(e, aa, p1, p);
                                return;
                            } else if (BUFF_ARROW_CLASSES.contains(data.currentCubecoreClass) && !isTeammate && BARD_LINGERING_BUFF_EFFECTS.contains(aa.getBasePotionType())) {
                                doArrowWarp(e, aa, p1, p);
                                return;
                            } else if (Objects.equals(data.currentCubecoreClass, WARRIOR) && DEBUFF_EFFECTS.contains(aa.getBasePotionType())) {
                                doArrowWarp(e, aa, p1, p);
                                return;
                            }
                        }
                    }
                }
            }
            case SPECTRAL_ARROW -> {
                SpectralArrow aa = (SpectralArrow) e.getEntity();
                if (archerArrows.containsKey(aa)) {
                    p = Bukkit.getPlayer(archerArrows.get(aa));
                    aa.setShooter(p);
                    archerArrows.remove(aa);
                }
                if (e.getHitEntity() instanceof Player p1) {
                    PlayerData data = playerDataCache.get(p);
                    if (CHASE_CLASSES.contains(data.currentCubecoreClass) && data.getNullableFaction() instanceof FactionData factionData && factionData.getOnlineRosterPlayerStream().anyMatch(player -> player == p1)) {
                        aa.remove();
                        e.setCancelled(true);
                        SpectralArrow arrow = (SpectralArrow) aa.getWorld().spawnEntity(aa.getLocation(), EntityType.SPECTRAL_ARROW);
                        arrow.setVelocity(aa.getVelocity());
                        arrow.setDamage(aa.getDamage());
                        arrow.setPierceLevel(aa.getPierceLevel());
                        arrow.setFireTicks(aa.getFireTicks());
                        arrow.setKnockbackStrength(aa.getKnockbackStrength());
                        aa.setShotFromCrossbow(aa.isShotFromCrossbow());
                        arrow.setCritical(aa.isCritical());
                        arrow.setShooter(p1);
                        arrow.setHasLeftShooter(false);
                        archerArrows.put(arrow, data.uuid);
                        return;
                    }
                }
            }
            case TRIDENT -> {
                Trident aa = (Trident)e.getEntity();
                if (archerArrows.containsKey(aa)) {
                    p = Bukkit.getPlayer(archerArrows.get(aa));
                    aa.setShooter(p);
                    archerArrows.remove(aa);
                }
                PlayerData data = playerDataCache.get(p);
                if (CHASE_CLASSES.contains(data.currentCubecoreClass) && data.getNullableFaction() instanceof FactionData factionData && e.getHitEntity() instanceof Player p1 && factionData.getOnlineRosterPlayerStream().anyMatch(player -> player == p1)) {
                    aa.remove();
                    e.setCancelled(true);
                    Trident trident = (Trident) aa.getWorld().spawnEntity(aa.getLocation(), EntityType.TRIDENT);
                    trident.setVelocity(aa.getVelocity());
                    trident.setDamage(aa.getDamage());
                    trident.setCritical(aa.isCritical());
                    trident.setFireTicks(aa.getFireTicks());
                    trident.setHasDealtDamage(aa.hasDealtDamage());
                    trident.setGlint(aa.hasGlint());
                    trident.setLoyaltyLevel(aa.getLoyaltyLevel());
                    trident.setShooter(p1);
                    trident.setHasLeftShooter(false);
                    archerArrows.put(trident, data.uuid);
                    return;
                }
            }
            // Cubecore end
        }
    }
    private static void doArrowWarp(ProjectileHitEvent e, Arrow aa, Player p1, Player p) {
        aa.remove();
        e.setCancelled(true);
        Arrow arrow = aa.getWorld().spawnArrow(aa.getLocation(), aa.getVelocity(), 0F, 0F);
        arrow.setVelocity(aa.getVelocity());
        arrow.setDamage(aa.getDamage());
        arrow.setPierceLevel(aa.getPierceLevel());
        arrow.setBasePotionType((aa).getBasePotionType());
        arrow.setFireTicks(aa.getFireTicks());
        arrow.setKnockbackStrength(aa.getKnockbackStrength());
        aa.setShotFromCrossbow(aa.isShotFromCrossbow());
        arrow.setCritical(aa.isCritical());
        arrow.setShooter(p1);
        arrow.setHasLeftShooter(false);
        archerArrows.put(arrow, p.getUniqueId());
        p.sendMessage(getConsoleComponent("arrow warped through player"));
    }
    private static void doPotionWarp(ThrownPotion tp, ProjectileHitEvent e, Player p1, Player p) {
        tp.remove();
        e.setCancelled(true);
        ThrownPotion thrownPotion = (ThrownPotion) tp.getWorld().spawnEntity(tp.getLocation(), EntityType.POTION);
        thrownPotion.setVelocity(tp.getVelocity());
        thrownPotion.setPotionMeta(tp.getPotionMeta());
        thrownPotion.setFireTicks(tp.getFireTicks());
        thrownPotion.setShooter(p1);
        thrownPotion.setHasLeftShooter(false);
        rogueDebuffs.put(thrownPotion, p.getUniqueId());
    }
    public static boolean handleModeClaimClick(PlayerInteractEvent e, Player p, Block block, Material blockType, Object blockClaim) {
        // Cubecore start
        if (CLAIM_UN_CLICKABLE_BLOCKS.contains(blockType) && blockClaim instanceof UUID factionUUID) {
            if (!raidableFactionsCacheContains(factionUUID)) {
                if (!(playerDataCache.get(p).getNullableFaction() instanceof FactionData factionData) || !factionData.uuid.equals(factionUUID)) { // TODO blockMaturation meme. ie newly placed doors etc can be opened
                    e.setCancelled(true);
                    return true;
                }
                else {
                    BlockState blockState = block.getState();
                    if (blockState instanceof DoubleChest doubleChest) {
                        if (doubleChest.getLeftSide() instanceof InventoryHolder inventoryHolder && inventoryHolder.getInventory().getLocation() instanceof Location location && handleSubclaimSignCheck(location.getBlock(), p, e))
                            return true;
                        else if (doubleChest.getRightSide() instanceof InventoryHolder inventoryHolder && inventoryHolder.getInventory().getLocation() instanceof Location location && handleSubclaimSignCheck(location.getBlock(), p, e))
                            return true;
                    }
                    else if (blockState instanceof InventoryHolder) {
                        if (handleSubclaimSignCheck(block, p, e))
                            return true;
                    }
                }
            }
        }
        // Cubecore end
        return false;
    }
    private static boolean handleSubclaimSignCheck(Block block, Player p, Cancellable e) {
        for (Block blockIteration : List.of(block.getRelative(BlockFace.NORTH), block.getRelative(BlockFace.SOUTH), block.getRelative(BlockFace.EAST), block.getRelative(BlockFace.WEST), block.getRelative(BlockFace.UP)))
            if (blockIteration instanceof Sign sign && ((Attachable)sign).isSupported(block) && sign.getPersistentDataContainer().get(KEY_SUBCLAIM, PersistentDataType.STRING) != null && Stream.concat(sign.getSide(Side.BACK).lines().stream(), sign.getSide(Side.FRONT).lines().stream()).noneMatch(line -> PlainTextComponentSerializer.plainText().serialize(line).contains(p.getName()))) {
                e.setCancelled(true);
                return true;
            } // TODO -> officer+
        return false;
    }
    public static boolean isModeSmallBag(Block block) {
        return false;
    }
    public static boolean isModeShulkerUseLocked(PlayerData data, boolean isSmallBag) {
        return data.shulkerCd < getShulkerTimer(data);
    }
    public static String getModeShulkerCancelMessage(boolean isSmallBag) {
        return "cancelled (shulker timer)";
    }
    public static void doModeShulkerActionBarMsg(Player p, boolean isSmallBag, PlayerData data) {
        p.sendActionBar(Component.text("shulker (" + (int) p.getLocation().distance(data.shulkerLocation.toLocation()) + ") access in " + (getShulkerTimer(data) - data.shulkerCd)));
    }
    public static boolean isModeBowSpamBufferClear(Player p) {
        return true;
    }
    public static boolean handleModeItemUse(PlayerInteractEvent e, Player p, ItemStack is, Block block) {
        switch (is.getType()) {
            // Cubecore start
            case GOLDEN_APPLE -> {
                PlayerData data = playerDataCache.get(p);
                ScoreboardTimer gappleTimer = data.gappleTimer;
                if (gappleTimer.timer > 2 && gappleTimer.optionalSpamBuffer < 2) {
                    e.setCancelled(true);
                    p.sendMessage(getDangerComponent("cancelled (cooldown)"));
                }
            }
            case ENCHANTED_GOLDEN_APPLE -> {
                PlayerData data = playerDataCache.get(p);
                ScoreboardTimer scoreboardTimer = data.oppleTimer;
                if (scoreboardTimer.timer > 2 && scoreboardTimer.optionalSpamBuffer < 2) {
                    e.setCancelled(true);
                    p.sendMessage(getDangerComponent("cancelled (cooldown)"));
                }
            }
            case TRIDENT -> {
                PlayerData data = playerDataCache.get(p);
                if (is.containsEnchantment(Enchantment.RIPTIDE)) {
                    if (data.movementTimer.timer > 2) {
                        e.setCancelled(true);
                        p.sendMessage(getDangerComponent("cancelled (cooldown)"));
                        return true;
                    }
                    else if (handleIsRestrictedMovementKothCheck(data.currentClaim, e, p))
                        return true;
                }
            }
            case SHIELD -> {
                PlayerData data = playerDataCache.get(p);
                if (data.movementTimer.timer != 0) {
                    e.setCancelled(true);
                    e.getPlayer().sendMessage(getDangerComponent("shield disabled (movement cd)"));
                    return true;
                }
            }
            case CHORUS_FRUIT -> {
                PlayerData data = playerDataCache.get(p);
                if (data.movementTimer.timer > 2 && data.movementTimer.optionalSpamBuffer < 2) {
                    if (handleIsRestrictedMovementKothCheck(data.currentClaim, e, p))
                        return true;
                    // TODO toClaim ?
                    e.setCancelled(true);
                    p.sendMessage(getDangerComponent("movement cd active"));
                    return true;
                }
            }
            case HONEY_BOTTLE -> {
                PlayerData data = playerDataCache.get(p);
                if (data.gappleTimer.timer > 2 && data.gappleTimer.optionalSpamBuffer < 2) {
                    e.setCancelled(true);
                    p.sendMessage(getDangerComponent("cancelled (crapple cd)"));
                    return true;
                }
            }
            case MILK_BUCKET -> {
                PlayerData data = playerDataCache.get(p);
                if (is.getItemMeta().getPersistentDataContainer().has(KEY_ANTIDOTE) && data.antidoteMilkTimer.timer > 2) { // TODO milkcdbuffer
                    e.setCancelled(true);
                    p.sendMessage(getDangerComponent("cancelled (antidoteMilk cd"));
                    return true;
                }
            }
            case TOTEM_OF_UNDYING -> {
//                            if (!is.getItemMeta().getFood().equals(totemFoodComponent)) {
//                                ItemMeta im = is.getItemMeta();
//                                im.setFood(totemFoodComponent); TODO (?)
//                                is.setItemMeta(im);
//                            }
            }
            case ELYTRA -> {
                if (playerDataCache.get(p).movementTimer.timer != 0) {
                    e.setCancelled(true);
                    p.sendMessage(getDangerComponent("cancelled (movementCd)"));
                    return true;
                }
            }
            case COW_SPAWN_EGG -> {
                if (block != null && block.getType().equals(Material.SPAWNER) && is.getPersistentDataContainer().has(KEY_STARTER_COW_EGG)) {
                    e.setCancelled(true);
                    p.sendMessage(getDangerComponent("cancelled (starter cow egg)"));
                    return true;
                }
            }
            // Cubecore end
        }
        return false;
    }
    public static void handleModeClassItem(Player p, ItemStack is) {
        // Cubecore start
        PlayerData data = playerDataCache.get(p);
        if (data.currentCubecoreClass != null)
            switch (is.getType()) {
                case SUGAR -> {
                    switch (data.currentCubecoreClass) {
                        case BARD ->
                                handleBardActive(data.sugarTimer, data, BARD_ACTIVE_CD * 2, p, ACTIVE_SUGAR, is);
                        case WARRIOR, ARCHER, ROGUE, CUBECORE_ARCHER, CUBECORE_ROGUE ->
                                handleClassActive(data.sugarTimer, data, BARD_ACTIVE_CD * 3, p, () -> handleActivePotionEffect(p, classActiveSpeed), is);
                        case MINER -> {
                            if (data.diamondsMinedCache >= MINER_SPEED)
                                handleClassActive(data.sugarTimer, data, CLASS_ACTIVE_CD, p, () -> handleActivePotionEffect(p, classActiveSpeed), is);
                        }
                    }
                }
                case FEATHER -> {
                    switch (data.currentCubecoreClass) {
                        case BARD ->
                                handleBardActive(data.featherTimer, data, BARD_ACTIVE_CD * 2, p, ACTIVE_FEATHER, is);
                        case WARRIOR, ARCHER, ROGUE, CUBECORE_ARCHER, CUBECORE_ROGUE ->
                                handleClassActive(data.featherTimer, data, BARD_ACTIVE_CD * 3, p, () -> handleActivePotionEffect(p, getStackingPotionEffect(p, classActiveJump)), is);
                        case MINER -> {
                            if (data.diamondsMinedCache >= MINER_FEATHER)
                                handleClassActive(data.featherTimer, data, CLASS_ACTIVE_CD, p, () -> handleActivePotionEffect(p, getStackingPotionEffect(p, classActiveJump)), is);
                        }
                    }
                }
                case PHANTOM_MEMBRANE -> {
                    switch (data.currentCubecoreClass) {
                        case BARD ->
                                handleBardActive(data.membraneTimer, data, BARD_ACTIVE_CD * 2, p, ACTIVE_MEMBRANE, is);
                        case WARRIOR, ARCHER, ROGUE, CUBECORE_ARCHER, CUBECORE_ROGUE ->
                                handleClassActive(data.membraneTimer, data, BARD_ACTIVE_CD * 3, p, () -> handleActivePotionEffect(p, getStackingPotionEffect(p, classActiveMembrane)), is);
                        case MINER -> {
                            if (data.diamondsMinedCache >= MINER_FEATHER)
                                handleClassActive(data.membraneTimer, data, CLASS_ACTIVE_CD, p, () -> handleActivePotionEffect(p, getStackingPotionEffect(p, classActiveMembrane)), is);
                        }
                    }
                }
                case GHAST_TEAR -> {
                    switch (data.currentCubecoreClass) {
                        case BARD ->
                                handleBardActive(data.regenTimer, data, BARD_ACTIVE_CD * 3, p, bardRegenLevel == 0
                                        ? ACTIVE_REGEN0
                                        : bardRegenLevel == 1
                                        ? ACTIVE_REGEN1
                                        : ACTIVE_REGEN2, is);
                        case WARRIOR ->
                                handleClassActive(data.regenTimer, data, BARD_ACTIVE_CD * 3, p, () -> handleActivePotionEffect(p, bardRegenLevel == 0
                                        ? classActiveRegen0
                                        : bardRegenLevel == 1
                                        ? classActiveRegen1
                                        : classActiveRegen2), is);
                    }
                }
                case MAGMA_CREAM -> {
                    switch (data.currentCubecoreClass) {
                        case BARD ->
                                handleBardActive(data.fresTimer, data, CLASS_EXTENDED_ACTIVE_CD, p, ACTIVE_FRES, is);
                        case WARRIOR, MINER ->
                                handleClassActive(data.fresTimer, data, CLASS_EXTENDED_ACTIVE_DURATION, p, () -> handleActivePotionEffect(p, classActiveFres), is);
                    }
                }
                case ENDER_EYE -> {
                    switch (data.currentCubecoreClass) {
                        case BARD ->
                                handleBardActive(data.invisTimer, data, CLASS_EXTENDED_ACTIVE_CD, p, ACTIVE_INVIS, is);
                        case WARRIOR, ROGUE, ARCHER, CUBECORE_ROGUE, MINER ->
                                handleClassActive(data.invisTimer, data, CLASS_EXTENDED_ACTIVE_CD, p, () -> handleActivePotionEffect(p, classActiveInvis), is);
                    }
                }
                case PUFFERFISH -> {
                    switch (data.currentCubecoreClass) {
                        case BARD ->
                                handleBardActive(data.waterTimer, data, CLASS_EXTENDED_ACTIVE_CD, p, ACTIVE_PUFFERFISH, is);
                        case WARRIOR, MINER ->
                                handleClassActive(data.waterTimer, data, CLASS_EXTENDED_ACTIVE_DURATION, p, () -> handleActivePotionEffect(p, classActiveWater), is);
                    }
                }
                case GOLD_INGOT -> {
                    switch (data.currentCubecoreClass) {
                        case BARD ->
                                handleBardActive(data.hasteTimer, data, CLASS_EXTENDED_ACTIVE_CD, p, ACTIVE_HASTE, is);
                        case WARRIOR ->
                                handleClassActive(data.hasteTimer, data, CLASS_ACTIVE_CD, p, () -> handleActivePotionEffect(p, classActiveHaste), is);
                        case MINER ->
                                handleClassActive(data.hasteTimer, data, CLASS_ACTIVE_CD, p, () -> handleActivePotionEffect(p, data.diamondsMinedCache > MINER_HASTE ? MINER_ACTIVE_HASTE_UPGRADED : MINER_ACTIVE_HASTE), is);
                    }
                }
                case RAW_GOLD -> {
                    if (Objects.equals(data.currentCubecoreClass, MINER))
                        handleClassActive(data.hasteTimer, data, CLASS_ACTIVE_CD, p, () -> handleActivePotionEffect(p, data.diamondsMinedCache > MINER_HASTE ? MINER_ACTIVE_HASTE_UPGRADED : MINER_ACTIVE_HASTE), is);
                }
                case IRON_INGOT -> {
                    switch (data.currentCubecoreClass) {
                        case BARD ->
                                handleBardActive(data.resistanceTimer, data, BARD_ACTIVE_CD * 3, p, ACTIVE_RESISTANCE, is);
                        case WARRIOR ->
                                handleClassActive(data.resistanceTimer, data, BARD_ACTIVE_CD * 3, p, () -> handleActivePotionEffect(p, classActiveResistance), is);
                    }
                }
                case BLAZE_POWDER -> {
                    switch (data.currentCubecoreClass) {
                        case BARD ->
                                handleBardActive(data.strengthTimer, data, BARD_ACTIVE_CD * 2, p, bardStrengthLevel == 0
                                        ? ACTIVE_STRENGTH0
                                        : bardStrengthLevel == 1
                                        ? ACTIVE_STRENGTH1
                                        : ACTIVE_STRENGTH2, is);
                        case WARRIOR ->
                                handleClassActive(data.strengthTimer, data, BARD_ACTIVE_CD * 4, p, () -> handleActivePotionEffect(p, bardStrengthLevel == 0
                                        ? classActiveStrength0
                                        : bardStrengthLevel == 1
                                        ? classActiveStrength1
                                        : classActiveStrength2), is);
                    }
                }
                case WHEAT -> {
                    switch (data.currentCubecoreClass) {
                        case BARD ->
                                handleBardActive(data.wheatTimer, data, CLASS_EXTENDED_ACTIVE_CD, p, ACTIVE_WHEAT, is);
                        case WARRIOR ->
                                handleClassActive(data.wheatTimer, data, CLASS_ACTIVE_CD, p, () -> handleActivePotionEffect(p, classActiveWheat), is);
                        case MINER -> {
                            if (data.diamondsMinedCache >= MINER_WHEAT)
                                handleClassActive(data.wheatTimer, data, CLASS_ACTIVE_CD, p, () -> handleActivePotionEffect(p, classActiveWheat), is);
                        }
                    }
                }
                case GLISTERING_MELON_SLICE -> {
                    switch (data.currentCubecoreClass) {
                        case BARD ->
                                handleBardActive(data.melonTimer, data, BARD_ACTIVE_CD * 3, p, ACTIVE_MELON, is);
                        case WARRIOR ->
                                handleClassActive(data.melonTimer, data, CLASS_ACTIVE_CD * 3, p, () -> {
                                    int currentHealthBoost = p.getPotionEffect(PotionEffectType.HEALTH_BOOST) instanceof PotionEffect potionEffect ? potionEffect.getAmplifier() + 1 : 0;
                                    p.setHealth(Math.min(p.getHealth() + 4, 20 + currentHealthBoost * 2));
                                    p.getWorld().playSound(p, CLASS_ACTIVE_SOUND, 1F, 1F);
                                }, is);
                    }
                }
                case INK_SAC -> {
                    switch (data.currentCubecoreClass) {
                        case BARD, WARRIOR ->
                                handleBardActive(data.weaknessTimer, data, BARD_ACTIVE_CD * 3, p, !isWeaknessEnabled
                                        ? ACTIVE_BARD_WEAKNESS0
                                        : ACTIVE_BARD_WEAKNESS1, is);
                    }
                }
                case FERMENTED_SPIDER_EYE -> {
                    switch (data.currentCubecoreClass) {
                        case BARD, WARRIOR ->
                                handleBardActive(data.slownessTimer, data, BARD_ACTIVE_CD * 3, p, ACTIVE_BARD_SLOWNESS, is);
                        case ARCHER, ROGUE, CUBECORE_ARCHER, CUBECORE_ROGUE ->
                                handleBardActive(data.slownessTimer, data, BARD_ACTIVE_CD * 3, p, ACTIVE_ARCHER_SLOWNESS, is);
                    }
                }
                case BOWL -> {
                    switch (data.currentCubecoreClass) {
                        case BARD ->
                                handleBardActive(data.hungerTimer, data, BARD_ACTIVE_CD * 3, p, ACTIVE_BARD_HUNGER, is);
                        case WARRIOR ->
                                handleBardActive(data.hungerTimer, data, BARD_ACTIVE_CD * 4, p, ACTIVE_BARD_HUNGER, is);
                        case ROGUE, CUBECORE_ROGUE, CUBECORE_ARCHER, ARCHER ->
                                handleBardActive(data.hungerTimer, data, BARD_ACTIVE_CD * 4, p, ACTIVE_ROGUE_HUNGER, is);
                    }
                }
                case CHARCOAL -> {
                    switch (data.currentCubecoreClass) {
                        case BARD, WARRIOR ->
                                handleBardActive(data.fatigueTimer, data, CLASS_EXTENDED_ACTIVE_CD, p, ACTIVE_BARD_FATIGUE, is);
                        case MINER -> {} // TODO impl
                    }
                }
                case SPIDER_EYE -> {
                    switch (data.currentCubecoreClass) {
                        case WARRIOR ->
                                handleBardActive(data.poisonTimer, data, BARD_ACTIVE_CD * 4, p, ACTIVE_WARRIOR_POISON, is);
                        case ROGUE, CUBECORE_ROGUE, CUBECORE_ARCHER -> // TODO -> cubecoreArcher diff cooldown ?
                                handleBardActive(data.poisonTimer, data, BARD_ACTIVE_CD * 3, p, ACTIVE_ROGUE_POISON, is);
                    }
                }
                case COAL -> {
                    switch (data.currentCubecoreClass) {
                        case WARRIOR ->
                                handleBardActive(data.witherTimer, data, BARD_ACTIVE_CD * 4, p, ACTIVE_WARRIOR_WITHER, is);
                        case ROGUE, CUBECORE_ROGUE, CUBECORE_ARCHER ->
                                handleBardActive(data.witherTimer, data, BARD_ACTIVE_CD * 3, p, ACTIVE_ROGUE_WITHER, is);
                    }
                }
                case RABBIT_FOOT -> {
                    switch (data.currentCubecoreClass) {
                        case WARRIOR ->
                                handleBardActive(data.fallTimer, data, BARD_ACTIVE_CD * 4, p, ACTIVE_WARRIOR_SLOW_FALLING, is);
                        case ROGUE, CUBECORE_ROGUE, CUBECORE_ARCHER ->
                                handleBardActive(data.fallTimer, data, BARD_ACTIVE_CD * 3, p, ACTIVE_ROGUE_SLOW_FALLING, is);
                    }
                }
//                                case PRISMARINE_CRYSTALS -> {} // TODO
//                                case PRISMARINE_SHARD -> {} // TODO
                //                    case GLOW_INK_SAC -> {
                //                    case GLOW_INK_SAC -> {
                //                                        if (data.diamondOresMined >= MINER_INK_SAC) {
                //                                            p.sendMessage("damn");
                //                                        }
                //                                    }} TODO invis reveal
//                    case FIREWORK_STAR -> {} elytra counter
            }
        // Cubecore end
    }
    public static void handleModeLootChestOpened(Block block) {
    }
    public static void handleModePhysicalInteract(PlayerInteractEvent e, Block block) {
        // Cubecore start
        if (e.getAction().equals(Action.PHYSICAL)) {
            if (block != null && isUnbreakableClaim(getClaim(new ClaimCoordinate(block)), playerDataCache.get(e.getPlayer()))) {
                e.setCancelled(true);
                return;
            }
        }
        // Cubecore end
    }
    public static boolean handleModeFriendlyFire(EntityDamageByEntityEvent e, Player p, Player p1, PlayerData data, PlayerData data1, boolean isSelfInflicted) {
        // Cubecore start
        FactionData factionData = data.getNullableFaction();
        FactionData factionData1 = data1.getNullableFaction();
        if (factionData != null) {
            if (factionData == factionData1) {
                if (!factionData.friendlyFire
                        && !e.getDamager().getType().equals(EntityType.POTION)
                        && !isSelfInflicted
                        && !(e.getDamager() instanceof Arrow arrow
                        && BARD_LINGERING_BUFF_EFFECTS.contains(arrow.getBasePotionType()))) {
                    if (CHASE_CLASSES.contains(data.currentCubecoreClass))
                        e.setDamage(0);
                    else {
                        e.setCancelled(true);
                        return true;
                    }
                }
            } else if (factionData1 != null && factionData.allyCache.contains(factionData1.uuid)) {
                p.sendMessage(getDangerComponent("caution: " + p1.getName() + " is your ally"));
                p1.sendMessage(getDangerComponent("caution: ally hit you"));
            }
        }
        // Cubecore end
        return false;
    }
    public static void handleModeAttackStart(EntityDamageByEntityEvent e) {
    }
    public static boolean handleModeKnockbackAttack(EntityDamageByEntityEvent e, Player p, Player p1, PlayerData data, PlayerData data1, ItemStack weapon) {
        if (weapon.getEnchantmentLevel(Enchantment.KNOCKBACK) > 0) {

            // Cubecore start
            if (handleIsRestrictedMovementKothCheck(data1.currentClaim, e, p1))
                return true;
            // Cubecore end
            ScoreboardTimer movementTimer = data.movementTimer;
            if (movementTimer.timer == 0) {

                // Cubecore start
                if (!weapon.getPersistentDataContainer().has(KEY_EVENT_ITEM))
                    // Cubecore end
                handleScoreboardTimer(movementTimer, KNOCKBACK_CD * weapon.getEnchantmentLevel(Enchantment.KNOCKBACK), data, data.uuid, data.sqliteId);
            }
            else {
                e.setCancelled(true);
                p.sendMessage(getDangerComponent("cancelled (movement cd)"));
                return true;
            }

        }
        return false;
    }
    public static int getModeImpaling(ItemStack weapon) {
        return Math.min(sharpnessLimit, weapon.getEnchantmentLevel(Enchantment.IMPALING)); // Cubecore
    }
    public static float getModeBreach(ItemStack weapon) {
        return (float) weapon.getEnchantmentLevel(Enchantment.BREACH) / 4 * sharpnessLimit; // Cubecore
    }
    public static void handleModeClassAttack(EntityDamageByEntityEvent e, Player p, Player p1, PlayerData data, PlayerData data1, boolean shouldTotemDisable) {
        // Cubecore start

        if (data.currentCubecoreClass instanceof CubecoreClass cubecoreClass && CHASE_CLASSES.contains(cubecoreClass)) {
            handleChaseClassSpeedAttack(p);

            handleClassTag(data, p);
            switch (data.currentCubecoreClass) {
                case ROGUE ->
                        handleClassSupportTag(data1, data, p1, p);
                case CUBECORE_ROGUE, CUBECORE_ARCHER -> {
                    if (p.getInventory().getItemInMainHand().getType().equals(Material.GOLDEN_SWORD) && Math.abs(p.getEyeLocation().getYaw() - p1.getEyeLocation().getYaw()) < 180) {
                        e.setDamage(0);
                        float strengthModifier = p.getPotionEffect(STRENGTH) instanceof PotionEffect strength
                                ? (strength.getAmplifier() + 1) * .5f
                                : 0;
                        float weaknessModifier = p.getPotionEffect(WEAKNESS) instanceof PotionEffect weakness
                                ? (weakness.getAmplifier() + 1) * .25f
                                : 0;
                        float hitCounterModifier = (float) data.classHitCounter / CLASS_HIT_CAP * 0.25F;
                        float archerTagModifier = (float) data1.getArgClassTaggingMeLevel(data) / CLASS_HIT_CAP * 0.25F;
                        if (e.isCritical())
                            p1.setHealth(Math.max(p1.getHealth() - 6.5 + strengthModifier - weaknessModifier + hitCounterModifier + archerTagModifier, 0));
                        else
                            p1.setHealth(Math.max(p1.getHealth() - 6 + strengthModifier - weaknessModifier + hitCounterModifier + archerTagModifier, 0));
                        ItemStack is = p.getInventory().getItemInMainHand();
                        ItemMeta im = is.getItemMeta();
                        ((Damageable) im).setDamage(1000);
                        is.setItemMeta(im);
                        p.updateInventory();
                        p1.sendMessage(getDangerComponent("you've been backstabbed"));
                        p1.sendActionBar(getDangerComponent("you've been backstabbed"));
                        p1.getWorld().spawnParticle(Particle.DAMAGE_INDICATOR, p1.getLocation(), 3);
                        p1.getWorld().playSound(p1, Sound.ENTITY_PLAYER_DEATH, 1F, 1F);
                        p1.addPotionEffects(List.of(cubecoreRogueSlow, cubecoreRogueSlowfalling));
                    } else
                        handleClassDamageTag(data, e);
                    shouldTotemDisable = false;
                }
                default ->
                        p.sendActionBar(Component.text("class stacks: " + data.classHitCounter));
            }
        }
        SCHEDULER.runTaskLater(plugin, () ->
                data1.isPlayerAttackAirborne = true, 1L);

        if (!Objects.equals(data.currentCubecoreClass, CubecoreClass.ROGUE))
            e.setDamage(e.getDamage() * (1 + data1.getArgClassTaggingMeLevel(data) * CLASS_HIT_MULTIPLIER));

        if (shouldTotemDisable)
            doTotemDisable(p1, e.getFinalDamage());

        // Cubecore end
    }
    private static void handleKnockbackArrow(AbstractArrow aa, PlayerData data, Cancellable e, Player p, Player pArg, PlayerData dataArg, boolean isSelfInflicted) { // Cubecore
        ItemStack weapon = aa.getWeapon();
        if (weapon != null && weapon.getEnchantmentLevel(Enchantment.PUNCH) > 0) {
            ScoreboardTimer timer = data.movementTimer;

            // Cubecore start
            boolean isKothKnockback = weapon.getPersistentDataContainer().has(KEY_EVENT_ITEM);
            // Cubecore end
            if (timer.timer != 0 && !isKothKnockback) { // Cubecore
                e.setCancelled(true);
                p.sendMessage(getDangerComponent("punch arrow cancelled (movement cd)"));
                return;
            }

            // Cubecore start
            else if (capZones.containsKey(new LocationCoordinate(pArg.getLocation()))) {
                e.setCancelled(true);
                p.sendMessage(getDangerComponent("cancelled (capzone)"));
                return;
            } else if (!isSelfInflicted && handleIsRestrictedMovementKothCheck(dataArg.currentClaim, e, p))
                return;
                // Cubecore end
            else if (!isKothKnockback) { // Cubecore
                handleScoreboardTimer(timer, KNOCKBACK_CD * weapon.getEnchantmentLevel(Enchantment.PUNCH), data, data.uuid, data.sqliteId);
            }
        }
    }
    public static void handleModeArrowHit(AbstractArrow aa, PlayerData data, EntityDamageByEntityEvent e, Player p, Player p1, PlayerData data1, boolean isSelfInflicted) {
        handleKnockbackArrow(aa, data, e, p, p1, data1, isSelfInflicted); // Cubecore

        // Cubecore start
        handleArcherArrow(data, isSelfInflicted, aa, p, e, data1, p1);
        // Cubecore end
    }
    public static void handleModeProjectileAttack(EntityDamageByEntityEvent e, Player p, Player p1, PlayerData data, PlayerData data1, boolean isSelfInflicted) {
        switch (e.getDamager().getType()) {
            // Cubecore start
            case TRIDENT -> {
                Trident aa = (Trident) e.getDamager();
                if (p1.isInWater())
                    e.setDamage(e.getDamage() + aa.getItemStack().getEnchantmentLevel(Enchantment.IMPALING) * 1.25F);

                handleArcherArrow(data, isSelfInflicted, aa, p, e, data1, p1);
            }
            // Cubecore end
        }
    }
    private static void handleArcherArrow(PlayerData data, boolean isSelfInflicted, AbstractArrow aa, Player p, EntityDamageByEntityEvent e, PlayerData data1, Player p1) {
        if (data.currentCubecoreClass != null && !isSelfInflicted && CHASE_CLASSES.contains(data.currentCubecoreClass)) {
            if (aa.isCritical()) {
                handleChaseClassSpeedAttack(p);

                handleClassTag(data, p);

                switch (data.currentCubecoreClass) {
                    case ARCHER -> {
                        handleArcherStrengthArrow(p, e);
                        handleClassSupportTag(data1, data, p1, p);
                    }
                    case CUBECORE_ARCHER -> {
                        handleArcherStrengthArrow(p, e);
                        handleClassDamageTag(data, e);
                    }
                    default -> p.sendActionBar(Component.text("class stacks: " + data.classHitCounter));
                }
            }
        }
    }
    private static void handleClassSupportTag(PlayerData data1, PlayerData data, Player p1, Player p) {
        data1.handleIncomingClassTag(data, p1, p);
        p1.sendActionBar(Component.text("you've been class tagged"));
    }
    private static void handleClassDamageTag(PlayerData data, EntityDamageByEntityEvent e) {
        float damageModifier = data.classHitCounter * CLASS_HIT_MULTIPLIER; // 50% max damage boost
        e.setDamage(e.getDamage() * (1 + damageModifier));
    }
    private static void handleClassTag(PlayerData data, Player p) {
        if (data.classHitCounter < CLASS_HIT_CAP)
            data.classHitCounter++;
        p.sendActionBar(Component.text("class stacks: " + data.classHitCounter));

        if (!(data.classHitTask instanceof BukkitTask task) || task.isCancelled())
            data.classHitTask = new BukkitRunnable() {
                @Override
                public void run() {
                    if (data.classHitTimer > 0)
                        data.classHitTimer--;
                    else if (data.classHitCounter > 0)
                        data.classHitCounter--;
                    else
                        cancel();
                    p.sendActionBar(Component.text("class stacks: " + data.classHitCounter));
                }
            }.runTaskTimer(plugin, 20L, 20L);

        data.classHitTimer = CLASS_HIT_TIMER;
    }
    private static void handleArcherStrengthArrow(Player p, EntityDamageByEntityEvent e) {
        PotionEffect strength = p.getPotionEffect(STRENGTH);
        if (strength != null) {
            e.setDamage(e.getDamage() * (1 + .3 * (strength.getAmplifier() + 1)));
            p.sendMessage("archer strength applied");
        }
        PotionEffect weakness = p.getPotionEffect(WEAKNESS);
        if (weakness != null) {
            e.setDamage(e.getDamage() - ((weakness.getAmplifier() + 1) * 0.5));
            p.sendMessage("archer weakness applied");
        }
    }
    private static void handleChaseClassSpeedAttack(Player p) {
        if (p.getPotionEffect(SPEED) instanceof PotionEffect currentSpeed && currentSpeed.getAmplifier() >= chaseClassSpeed.getAmplifier())
            p.addPotionEffect(new PotionEffect(SPEED, chaseClassSpeed.getDuration(), currentSpeed.getAmplifier()));
        else
            p.addPotionEffect(chaseClassSpeed);
    }
    private static void handleBardEffectHit(ScoreboardClassItemTimer timer, Player p, PlayerData data) {
        if (timer.booster != 0)
            handleBardEffectHold(p, data, timer.material);
//        else
//            timer.booster = BARD_HOLD_EFFECT_DURATION / 20; // TODO -> this would be nice but fuck
    }
//    void handleBuffArrow(PlayerData data, Player p, Cancellable e, int cooldown) {
//        if (data.gappleCd[0] == 0)
//            handleScoreboard(p, p.getScoreboard(), SCOREBOARD_GAPPLE, data.gappleCd, data.gappleSpamBuffer, null, SCORE_GAPPLE, cooldown, data);
//        else {
//            e.setCancelled(true); // TODO ? cancel shot too
//            p.sendMessage("invalid (crapple cd)");
//        }
//    }
//    void handleDebuffArrow(PlayerData data, Player p, Cancellable e, int cooldown) {
//        if (data.harmingCd[0] == 0)
//            doOrUpdateScoreboardTimer(p, p.getScoreboard(), SCOREBOARD_HARMING, data.harmingCd, null, null, SCORE_HARMING, cooldown, data);
//        else {
//            e.setCancelled(true); // TODO ? cancel shot too
//            p.sendMessage("invalid (crapple cd)");
//        }
//    } TODO
    public static boolean handleModeDamageCause(EntityDamageByEntityEvent e, Player p, Player p1, PlayerData data, boolean isSelfInflicted) {
        switch (e.getCause()) {
            // Cubecore start
            case THORNS -> {
                if (!isSelfInflicted)
                    if (WEAPONS.contains(p1.getInventory().getItemInMainHand().getType()) && p1.getLocation().distance(p.getLocation()) < 5) {
                        e.setCancelled(true); // TODO find best way to check that attack was melee
                        return true;
                    }
            }
            case ENTITY_SWEEP_ATTACK -> {
                ItemStack weapon = p.getInventory().getItemInMainHand();
                if (!CHASE_CLASSES.contains(data.currentCubecoreClass)) {
                    e.setCancelled(true);
                    return true;
                } else {
                    p1.setFireTicks(Math.max(weapon.getEnchantmentLevel(Enchantment.FIRE_ASPECT) * 80, p1.getFireTicks()));
                    p.getWorld().playSound(p, Sound.ENTITY_PLAYER_ATTACK_SWEEP, 1F, 1F);
                    doTotemDisable(p1, e.getFinalDamage());
                }
                // TODO STRENGTH WEAKNESS! ETC!
                // TODO sword cooldown if sweep mobs
            }
            // Cubecore end
        }
        return false;
    }
    public static void handleModeBardHit(Player p, PlayerData data, boolean isSelfInflicted) {
        // Cubecore start
        if (data.currentCubecoreClass != null && !isSelfInflicted)
            for (ScoreboardClassItemTimer scoreboardClassItemTimer : List.of(data.sugarTimer, data.regenTimer, data.fresTimer, data.invisTimer, data.waterTimer, data.hasteTimer, data.wheatTimer, data.resistanceTimer, data.strengthTimer, data.melonTimer, data.weaknessTimer, data.slownessTimer, data.hungerTimer, data.fatigueTimer, data.poisonTimer, data.witherTimer, data.fallTimer))
                handleBardEffectHit(scoreboardClassItemTimer, p, data);
        // Cubecore end
    }
    public static void handleModeCombatTag(EntityDamageByEntityEvent e, Player p, Player p1, PlayerData data, PlayerData data1) {
        if (p1.isBlocking()) {
            handleCombatTag(data1, COMBAT_TAG);

            // Cubecore start
            handleScoreboardTimer(data1.movementTimer, 1, data1, data1.uuid, data1.sqliteId);
            // Cubecore end
        }
        if (!e.isCancelled()) { // Cubecore

            // Cubecore start
            // TODO spawnMovementBool false or something
//                        data1.classHitCounter = 0;
            if (p.getGameMode().equals(GameMode.CREATIVE))
                p.sendMessage(String.valueOf(e.getDamage()));
            // Cubecore end

            handleCombatTag(data, COMBAT_TAG);
        } // Cubecore
    }
    public static void handleModePlayerHitEffects(Player p1) {
    }
    public static void handleModeEntityHit(EntityDamageByEntityEvent e, Player p, Entity hitEntity) {
        if (e.getCause().equals(EntityDamageEvent.DamageCause.ENTITY_ATTACK)
                && !hitEntity.getPersistentDataContainer().has(KEY_PIGLIN_LOGGER)) {
            if (!ATTACK_SPEED_VANILLA_VALUES.contains(p.getAttribute(Attribute.ATTACK_SPEED).getBaseValue())) {
                p.getAttribute(Attribute.ATTACK_SPEED).setBaseValue(ATTACK_SPEED_VALUES.get(REVERTED_VANILLA));
                p.sendMessage(getFocusComponent("attack speed: vanilla"));
            }
        }
    }
    public static boolean handleModePiglinHit(EntityDamageByEntityEvent e, Piglin piglin) {
        // Cubecore start
        if (e.getDamager() instanceof Player p1) {
            LoggerData piglinData = loggerDataCache.get(piglin);
            if (piglinData.playerData.getNullableFaction() instanceof FactionData factionData) {
                playerDataCache.get(p1).getCurrentParties()
                        .forEach(party -> {
                            if (!e.isCancelled()) {
                                if (factionData == party)
                                    e.setCancelled(true);
                                else if (factionData.allyCache.contains(party.uuid)) {
                                    executeNetworkPartyMessage(factionData.uuid, fetchNonnullPartyName(factionData.uuid), getDangerComponent("<" + piglin.getName() + ">" + ": caution: ally just hit me"));
                                    p1.sendMessage(getDangerComponent("caution: " + piglin.getName() + " is your ally"));
                                } // TODO officerchat check (?)
                            }
                        });
                if (e.isCancelled())
                    return true;
            }
        }
        // Cubecore end
        return false;
    }
    public static void handleModePlayerVictim(EntityDamageByEntityEvent e) {
    }
    public static void handleModeDamageEnd(EntityDamageByEntityEvent e) {
        switch (e.getEntity().getType()) {
            // Cubecore start
            case VILLAGER -> {
                if (e.getEntity().getPersistentDataContainer().has(KEY_CUBECORE_VILLAGER) && (!(e.getDamager() instanceof Player player) || !player.getGameMode().equals(GameMode.CREATIVE))) {
                    e.setCancelled(true);
                    return;
                }
            }
            // Cubecore end
        }
    }
    public static void onEnableModeExtras(JavaPlugin plugin, PluginManager pm, PotpissersOpCommands potpissersOpCommands, ClaimsOpCommands claimsOpCommands, PartyCommands partyCommands, PartyTabCompleter partyTabCompleter) {
        // Cubecore start
        pm.registerEvents(new CubecoreListeners(), plugin);
        pm.registerEvents(new EntityToggleGlideListener(), plugin);
        pm.registerEvents(new PlayerArmorChangeListener(), plugin);
        pm.registerEvents(new PlayerItemHeldListener(), plugin);
        pm.registerEvents(new PlayerTeleportListener(), plugin);

        CubecoreOpCommands cubecoreOpCommands = new CubecoreOpCommands();
        for (String commandName : List.of("opplereset", "totemreset", "getcubecorearmor", "setbalance", "sellsign", "buysign", "adddtr", "setdtrfreeze", "setcubecorevillager", "handlecubecorespawnersdontusethis", "setbardregenlevel", "setbardstrengthlevel", "simulatekothcapture"))
            plugin.getCommand(commandName).setExecutor(cubecoreOpCommands);
        KothsOpCommands kothsOpCommands = new KothsOpCommands();
        for (String commandName : List.of("claimkoth", "removekoth", "togglekoth", "setkothmaxtimer", "setkothminloot", "toggleactivekothpearlable", "claimcapzone", "unclaimcapzone"))
            plugin.getCommand(commandName).setExecutor(kothsOpCommands);
        for (String commandName : List.of("claimwarzone", "claimprotectedwarzone", "claimprotectedroad", "claimoverworldroad"))
            plugin.getCommand(commandName).setExecutor(claimsOpCommands);
        for (String commandName : List.of("faction", "stuck"))
            plugin.getCommand(commandName).setExecutor(partyCommands);
        plugin.getCommand("faction").setTabCompleter(partyTabCompleter);
        CubecoreCommands cubecoreCommands = new CubecoreCommands();
        for (String commandName : List.of("pay", "balance", "event", "classitems")) // TODO -> upstream event with KOTHs
            plugin.getCommand(commandName).setExecutor(cubecoreCommands);

        doCubecoreRecipes();

        // Cubecore end

        VariantHooks.onEnableVariantExtras(plugin, cubecoreCommands, cubecoreOpCommands);
    }
}

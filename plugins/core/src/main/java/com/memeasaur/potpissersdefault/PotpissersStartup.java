package com.memeasaur.potpissersdefault;

import com.memeasaur.potpissersdefault.player.PlayerData;
import com.memeasaur.potpissersdefault.Commands.Claims.ClaimsOpCommands;
import com.memeasaur.potpissersdefault.Commands.Duels.DuelsTabCompleter;
import com.memeasaur.potpissersdefault.Commands.CustomItemOpCommands;
import com.memeasaur.potpissersdefault.Commands.Kits.KitsCommands;
import com.memeasaur.potpissersdefault.Commands.Kits.KitsOpCommands;
import com.memeasaur.potpissersdefault.Commands.Kits.KitsTabCompleter;
import com.memeasaur.potpissersdefault.Commands.Party.PartyCommands;
import com.memeasaur.potpissersdefault.Commands.Party.PartyTabCompleter;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.Location;
import com.memeasaur.potpissersdefault.Commands.Warps.WarpsCommands;
import com.memeasaur.potpissersdefault.Commands.Warps.WarpsOpCommands;
import com.memeasaur.potpissersdefault.Commands.Warps.WarpsTabExecutor;
import com.memeasaur.potpissersdefault.Listeners.EntityDamageListener;
import com.memeasaur.potpissersdefault.Listeners.PlayerLaunchProjectileListener;
import org.bukkit.entity.*;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import java.sql.*;
import java.util.*;
import java.util.List;
import static com.memeasaur.potpissersdefault.player.PlayerData.JOIN_MESSAGES;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Constants1.*;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Methods1.handleLootChestTask;
import static com.memeasaur.potpissersdefault.Util.Serialization.IO.Methods.*;
import static com.memeasaur.potpissersdefault.Util.Serialization.SQL.Postgres.Methods.*;
import static com.memeasaur.potpissersdefault.PotpissersDefault.*;
import com.memeasaur.potpissersdefault.Classes.LocationCoordinate;
import com.memeasaur.potpissersdefault.Commands.DeathbanOpCommands;
import com.memeasaur.potpissersdefault.Commands.PotpissersCommands;
import com.memeasaur.potpissersdefault.Commands.PotpissersOpCommands;
import com.memeasaur.potpissersdefault.Listeners.AreaEffectCloudApplyListener;
import com.memeasaur.potpissersdefault.Listeners.AsyncChatListener;
import com.memeasaur.potpissersdefault.Listeners.BlockBreakListener;
import com.memeasaur.potpissersdefault.Listeners.BlockDamageListener;
import com.memeasaur.potpissersdefault.Listeners.BlockPlaceListener;
import com.memeasaur.potpissersdefault.Listeners.ClaimListeners;
import com.memeasaur.potpissersdefault.Listeners.CreatureSpawnListener;
import com.memeasaur.potpissersdefault.Listeners.EntityDamageByEntityListener;
import com.memeasaur.potpissersdefault.Listeners.EntityDeathListener;
import com.memeasaur.potpissersdefault.Listeners.EntityExhaustionListener;
import com.memeasaur.potpissersdefault.Listeners.EntityPotionEffectListener;
import com.memeasaur.potpissersdefault.Listeners.EntityShootBowListener;
import com.memeasaur.potpissersdefault.Listeners.InventoryClickListener;
import com.memeasaur.potpissersdefault.Listeners.LoggerListeners;
import com.memeasaur.potpissersdefault.Listeners.PlayerAttemptPickupItemListener;
import com.memeasaur.potpissersdefault.Listeners.PlayerDeathListener;
import com.memeasaur.potpissersdefault.Listeners.PlayerFishListener;
import com.memeasaur.potpissersdefault.Listeners.PlayerInteractListener;
import com.memeasaur.potpissersdefault.Listeners.PlayerItemConsumeListener;
import com.memeasaur.potpissersdefault.Listeners.PlayerJoinListener;
import com.memeasaur.potpissersdefault.Listeners.PlayerMoveListener;
import com.memeasaur.potpissersdefault.Listeners.PlayerOpenSignListener;
import com.memeasaur.potpissersdefault.Listeners.PlayerQuitListener;
import com.memeasaur.potpissersdefault.Listeners.PlayerRespawnListener;
import com.memeasaur.potpissersdefault.Listeners.PotionSplashListener;
import com.memeasaur.potpissersdefault.Listeners.PotpissersListeners;
import com.memeasaur.potpissersdefault.Listeners.PrepareItemCraftListener;
import com.memeasaur.potpissersdefault.Listeners.ProjectileHitListener;
import com.memeasaur.potpissersdefault.loot.LootChestData;
import com.memeasaur.potpissersdefault.hooks.ModeHooks;
import com.memeasaur.potpissersdefault.loot.LootTableType;

public class PotpissersStartup {
    static void start(JavaPlugin plugin) {
        PluginManager pm = plugin.getServer().getPluginManager();
        pm.registerEvents(new EntityDamageByEntityListener(), plugin);
        pm.registerEvents(new EntityDamageListener(), plugin);
        pm.registerEvents(new EntityDeathListener(), plugin);
        pm.registerEvents(new PlayerJoinListener(), plugin);
        pm.registerEvents(new PlayerMoveListener(), plugin);
        pm.registerEvents(new PlayerQuitListener(), plugin);
        pm.registerEvents(new EntityPotionEffectListener(), plugin);

        PotpissersOpCommands potpissersOpCommands = new PotpissersOpCommands();
        for (String commandName : List.of("heal", "feed", "freeze", "unfreeze", "setdefaultattackspeed", "setworldborder", "setdefaultkitname", "invsee", "togglemobimmunity", "vanish", "unvanish", "repair", "fly", "spectator", "survival", "visit", "godmode", "opmute", "opunmute", "mute", "unmute", "opban", "opunban", "tempban", "untempban", "toggleipexempt", "tpall", "stash", "setsharpnesslimit", "setpowerlimit", "setprotectionlimit", "toggleuserunlockedchatprefix"))
            plugin.getCommand(commandName).setExecutor(potpissersOpCommands);
        // Default end

        // Potion start
        pm.registerEvents(new PlayerLaunchProjectileListener(), plugin);
        pm.registerEvents(new EntityShootBowListener(), plugin);
        pm.registerEvents(new PotionSplashListener(), plugin);
        // Potion end

        // Logout start
        PotpissersCommands potpissersCommands = new PotpissersCommands();
        for (String commandName : List.of("logout", "prefix", "killme", "helpop", "hcfrevive", "hcflives", "mzrevive", "mzlives", "referral"))
            plugin.getCommand(commandName).setExecutor(potpissersCommands);
        pm.registerEvents(new LoggerListeners(), plugin);
        pm.registerEvents(new PlayerDeathListener(), plugin);
        pm.registerEvents(new AreaEffectCloudApplyListener(), plugin);
        plugin.getCommand("getcombattags").setExecutor(potpissersOpCommands);
        // Logout end

        // Claims start
        // PlayerRanks start
        for (String commandName : List.of("addplayertransaction", "setplayerstaffrank", "chatmod"))
            plugin.getCommand(commandName).setExecutor(potpissersOpCommands);
        // PlayerRanks end
        ClaimsOpCommands claimsOpCommands = new ClaimsOpCommands();
        for (String commandName : List.of("claimspawn", "unclaimarea", "unclaimall", "claimarena", "unclaimarena", "claimset1", "claimset2", "addarenawarp"))
            plugin.getCommand(commandName).setExecutor(claimsOpCommands);

        KitsCommands kitsCommands = new KitsCommands();
        for (String commandName : List.of("save", "removeall"))
            plugin.getCommand(commandName).setExecutor(kitsCommands);
        KitsTabCompleter kitsTabExecutor = new KitsTabCompleter();
        for (String commandName : List.of("load", "remove", "loaddefault", "kit")) {
            plugin.getCommand(commandName).setExecutor(kitsCommands);
            plugin.getCommand(commandName).setTabCompleter(kitsTabExecutor);
        }
        KitsOpCommands kitsOpCommands = new KitsOpCommands();
        for (String commandName : List.of("savedefault", "removedefault", "adddefaultpersonalkit", "cubecorechest"))
            plugin.getCommand(commandName).setExecutor(kitsOpCommands);

        PartyCommands partyCommands = new PartyCommands();
        PartyTabCompleter partyTabCompleter = new PartyTabCompleter();
        for (String commandName : List.of("party", "chat", "rally", "caution", "focus", "unfocus", "dequeue")) {
            plugin.getCommand(commandName).setExecutor(partyCommands);
            plugin.getCommand(commandName).setTabCompleter(partyTabCompleter);
        }

        DuelsTabCompleter duelsTabCompleter = new DuelsTabCompleter();
        for (String commandName : List.of("duel", "anon")) {
            plugin.getCommand(commandName).setExecutor(partyCommands);
            plugin.getCommand(commandName).setTabCompleter(duelsTabCompleter);
        }

        WarpsCommands warpsCommands = new WarpsCommands();
        plugin.getCommand("spawn").setExecutor(warpsCommands);
        WarpsTabExecutor warpsTabExecutor = new WarpsTabExecutor();
        for (String commandName : List.of("warp", "tpa", "tpahere")) {
            plugin.getCommand(commandName).setExecutor(warpsCommands);
            plugin.getCommand(commandName).setTabCompleter(warpsTabExecutor);
        }
        WarpsOpCommands warpsOpCommands = new WarpsOpCommands();
        for (String commandName : List.of("addwarp", "removewarp", "addprivatewarp", "removeprivatewarp", "privatewarp"))
            plugin.getCommand(commandName).setExecutor(warpsOpCommands);

        pm.registerEvents(new ClaimListeners(), plugin);
        pm.registerEvents(new InventoryClickListener(), plugin);
        pm.registerEvents(new BlockPlaceListener(), plugin);
        pm.registerEvents(new BlockBreakListener(), plugin);
        pm.registerEvents(new BlockDamageListener(), plugin);
        pm.registerEvents(new PlayerOpenSignListener(), plugin);
        pm.registerEvents(new PlayerInteractListener(), plugin);
        pm.registerEvents(new PlayerAttemptPickupItemListener(), plugin);
        pm.registerEvents(new AsyncChatListener(), plugin);
        pm.registerEvents(new CreatureSpawnListener(), plugin);
        pm.registerEvents(new PlayerRespawnListener(), plugin);
        pm.registerEvents(new EntityExhaustionListener(), plugin);

        PotpissersPluginMessageListener potpissersPluginMessageListener = new PotpissersPluginMessageListener();

        MESSENGER.registerOutgoingPluginChannel(plugin, PLUGIN_PLAYER_MESSAGER);
        MESSENGER.registerIncomingPluginChannel(plugin, PLUGIN_PLAYER_MESSAGER, potpissersPluginMessageListener);

        MESSENGER.registerOutgoingPluginChannel(plugin, PLUGIN_PARTY_MESSAGER);
        MESSENGER.registerIncomingPluginChannel(plugin, PLUGIN_PARTY_MESSAGER, potpissersPluginMessageListener);

        MESSENGER.registerOutgoingPluginChannel(plugin, PLUGIN_PARTY_UNALLIER);
        MESSENGER.registerIncomingPluginChannel(plugin, PLUGIN_PARTY_UNALLIER, potpissersPluginMessageListener);

        MESSENGER.registerOutgoingPluginChannel(plugin, PLUGIN_PARTY_UNENEMIER);
        MESSENGER.registerIncomingPluginChannel(plugin, PLUGIN_PARTY_UNENEMIER, potpissersPluginMessageListener);

        MESSENGER.registerOutgoingPluginChannel(plugin, PLUGIN_PARTY_ALLIER);
        MESSENGER.registerIncomingPluginChannel(plugin, PLUGIN_PARTY_ALLIER, potpissersPluginMessageListener);

        MESSENGER.registerOutgoingPluginChannel(plugin, PLUGIN_PARTY_ENEMIER);
        MESSENGER.registerIncomingPluginChannel(plugin, PLUGIN_PARTY_ENEMIER, potpissersPluginMessageListener);

        MESSENGER.registerOutgoingPluginChannel(plugin, PLUGIN_PARTY_DISBANDER);
        MESSENGER.registerIncomingPluginChannel(plugin, PLUGIN_PARTY_DISBANDER, potpissersPluginMessageListener);

        MESSENGER.registerOutgoingPluginChannel(plugin, PLUGIN_PARTY_KICKER);
        MESSENGER.registerIncomingPluginChannel(plugin, PLUGIN_PARTY_KICKER, potpissersPluginMessageListener);

        executeDefaultKitNamesCacheUpdate();
        executeArenaNamesCacheUpdate();
        // Claims end
        // LootChest start
        pm.registerEvents(new PotpissersListeners(), plugin);
        for (String commandName : List.of("setlootchest", "unsetlootchest"))
            plugin.getCommand(commandName).setExecutor(potpissersOpCommands);
        // LootChest end

        // Grapple start
        pm.registerEvents(new ProjectileHitListener(), plugin);
        pm.registerEvents(new PlayerFishListener(), plugin);
        CustomItemOpCommands customItemOpCommands = new CustomItemOpCommands();
        plugin.getCommand("getgrapple").setExecutor(customItemOpCommands);
        // Grapple end

        // Server switcher start
        plugin.getCommand("getservercompass").setExecutor(customItemOpCommands);
        // Server switcher end

        // Cubecore swords start
        plugin.getCommand("getcubecoreswords").setExecutor(customItemOpCommands);
        // Cubecore swords end
        // Grapple repair start
        pm.registerEvents(new PrepareItemCraftListener(), plugin);
        // Grapple repair end

        // Cubecore sign start
        plugin.getCommand("cubecoresign").setExecutor(potpissersOpCommands);
        // Cubecore sign end

        // ServerWarping start
        for (String commandName : List.of("toggleenforcedwhitelist", "addservergateway", "removeservergateway"))
            plugin.getCommand(commandName).setExecutor(potpissersOpCommands);
        plugin.getServer().getMessenger().registerOutgoingPluginChannel(plugin, "potpissers:serverswitcher");
        // ServerWarping end
        // LocationWarping start
        for (String commandName : List.of("addlocationgateway", "removelocationgateway"))
            plugin.getCommand(commandName).setExecutor(potpissersOpCommands);
        // LocationWarping end
        // SpawnCannon start
        plugin.getCommand("spawncannon").setExecutor(potpissersOpCommands);
        // SpawnCannon end
        // Supply drops start
        plugin.getCommand("activatesupplydrop").setExecutor(potpissersOpCommands);
        // Supply drops end

        // Deathbanz start
        DeathbanOpCommands deathbanOpCommands = new DeathbanOpCommands();
        for (String commandName : List.of("setglobaldeathbanlength", "oprevive"))
            plugin.getCommand(commandName).setExecutor(deathbanOpCommands);
        // Deathbanz end

        // Spawn kit start
        plugin.getCommand("setspawnkit").setExecutor(potpissersOpCommands);
        // Spawn kit end
        pm.registerEvents(new PlayerItemConsumeListener(), plugin);

        ModeHooks.onEnableModeExtras(plugin, pm, potpissersOpCommands, claimsOpCommands, partyCommands, partyTabCompleter);

        new BukkitRunnable() {
            @Override
            public void run() {
                Component tip = JOIN_MESSAGES.get(RANDOM.nextInt(JOIN_MESSAGES.size()));
                for (Map.Entry<Player, PlayerData> entry : playerDataCache.entrySet())
                    if (entry.getValue().unViewedTipsCache.remove(tip))
                        entry.getKey().sendMessage(tip);
            }
        }.runTaskTimer(plugin, 0L, 2400L);
    }

    public static void handleLootChestsDictList(ArrayList<HashMap<String, Object>> dictList) {
        try {
            for (HashMap<String, Object> dict : dictList) {
                LocationCoordinate locationCoordinate = new LocationCoordinate((String) dict.get("world_name"), (Integer) dict.get("x"), (Integer) dict.get("y"), (Integer) dict.get("z"));
                LootChestData lootChestData = new LootChestData(LootTableType.valueOf((String) dict.get("loot_table_name")), (Integer) dict.get("min_amount"), (Integer) dict.get("loot_variance"), (Integer) dict.get("restock_time"), dict.get("direction") instanceof String string ? BlockFace.valueOf(string) : null, Material.valueOf((String) dict.get("block_type")));
                lootChestsCache.put(locationCoordinate, lootChestData);

                Location location = locationCoordinate.toLocation();
                Block block = location.getBlock();
                if (!block.getType().equals(lootChestData.blockMaterial()))
                    handleLootChestTask(location, block, lootChestData);
            }
        }
        catch (Exception e) {
            handlePotpissersExceptions(null, e);
        }
    }
}

package com.memeasaur.potpissersdefault.Util.LootChest;

import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.Chest;
import org.bukkit.block.data.Directional;
import org.bukkit.inventory.BlockInventoryHolder;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import java.util.*;
import static com.memeasaur.potpissersdefault.PotpissersDefault.*;
import static com.memeasaur.potpissersdefault.loot.LootTables.getLootTableLoot;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Constants1.*;
import static com.memeasaur.potpissersdefault.Util.Serialization.SQL.Methods.fetchQueryVoid;
import com.memeasaur.potpissersdefault.Classes.LocationCoordinate;
import com.memeasaur.potpissersdefault.loot.LootChestData;
import com.memeasaur.potpissersdefault.player.AbstractPartyData;
import com.memeasaur.potpissersdefault.player.PlayerData;
import com.memeasaur.potpissersdefault.loot.LootTableType;
import org.bukkit.Material;
import org.bukkit.Location;
import org.bukkit.entity.*;
import java.sql.*;
import static com.memeasaur.potpissersdefault.Util.Serialization.IO.Methods.*;
import static com.memeasaur.potpissersdefault.server.ServerState.plugin;
import static com.memeasaur.potpissersdefault.server.ServerState.POSTGRES_POOL;
import static com.memeasaur.potpissersdefault.loot.LootChestState.lootChestsCache;
import static com.memeasaur.potpissersdefault.loot.LootChestState.lootChestItems;
import static com.memeasaur.potpissersdefault.loot.LootChestState.openedLootChests;
import static com.memeasaur.potpissersdefault.loot.LootChestState.currentSupplyDropChestQueries;


public class Methods {
    public static void handleLootChestLoot(BlockInventoryHolder chest, int minAmount, int lootVariance, LootTableType lootTable) {
        Inventory chestInventory = chest.getInventory();
        chestInventory.clear(); // I can't think of ever needing to add loot to a non-empty chest
        int inventorySize = chestInventory.getSize();
        for (ItemStack itemStack : getLootTableLoot(minAmount, lootVariance, lootTable)) {
            // TODO these items can replace each other, which is fine for now
            if (chestInventory.firstEmpty() != -1) {
                chestInventory.setItem(RANDOM.nextInt(inventorySize), itemStack);
            }
            // else dropNaturally
        }
    }
    public static void handleLootChestBreak(Block block, BlockInventoryHolder blockInventoryHolder, Map.Entry<Integer, PlayerData> nullableSupplyDropData) {
        ItemStack[] contents = blockInventoryHolder.getInventory().getContents();
        block.setType(Material.AIR); // TODO breakNaturally is so much nicer

        openedLootChests.remove(blockInventoryHolder);

        World world = block.getWorld();
        Location location = block.getLocation();
        for (ItemStack itemStack : contents) {
            if (itemStack != null) {
                lootChestItems.add(world.dropItemNaturally(location, itemStack));
            }
        }
        if (lootChestsCache.get(new LocationCoordinate(block)) instanceof LootChestData lootChestData)
            handleLootChestTask(location, block, lootChestData);
        else if (nullableSupplyDropData != null) {
            PlayerData data = nullableSupplyDropData.getValue();
            currentSupplyDropChestQueries.add(fetchQueryVoid(POSTGRES_POOL, "CALL upsert_supply_drop_round_data(?, ?, ?)", new Object[]{nullableSupplyDropData.getKey(), data.uuid, data.getActiveMutableParty()[0] instanceof AbstractPartyData abstractPartyData ? abstractPartyData.uuid : null}));
        }
    }
    public static void handleLootChestTask(Location location, Block block, LootChestData lootChestData) {
        new BukkitRunnable() {
            @Override
            public void run() {
                if (!location.getNearbyPlayers(15).isEmpty()) {
                    handleLootChestTask(location, block, lootChestData);
                    cancel();
                    return;
                }
                else if (Math.random() > .98) {
                    block.breakNaturally();
                    block.setType(lootChestData.blockMaterial());
                    if (lootChestData.enumChestDirection() instanceof BlockFace direction) {
                        Directional directional = (Directional) block.getBlockData();
                        directional.setFacing(direction);
                        block.setBlockData(directional);
                    }
                    handleLootChestLoot((Chest) block.getState(), lootChestData.minAmount(), lootChestData.lootVariance(), lootChestData.lootTableType());
                    cancel();
                    return;
                }
            }
        }.runTaskTimer(plugin, lootChestData.restockTime(), 20L);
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

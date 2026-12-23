package com.memeasaur.potpissersdefault.Util.LootChest;

import static com.memeasaur.potpissersdefault.Util.Serialization.SQL.Methods.fetchPgVoid;
import com.memeasaur.database.postgres.Routines;
import com.memeasaur.database.postgres.tables.records.GetServerLootChestsRecord;
import java.util.List;
import java.util.UUID;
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
import static com.memeasaur.potpissersdefault.loot.LootTables.getLootTableLoot;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Constants1.*;
import com.memeasaur.potpissersdefault.Classes.LocationCoordinate;
import com.memeasaur.potpissersdefault.loot.LootChestData;
import com.memeasaur.potpissersdefault.player.AbstractPartyData;
import com.memeasaur.potpissersdefault.player.PlayerData;
import com.memeasaur.potpissersdefault.loot.LootTableType;
import org.bukkit.Material;
import org.bukkit.Location;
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
            Integer supplyDropId = nullableSupplyDropData.getKey();
            UUID partyUuid = data.getActiveMutableParty()[0] instanceof AbstractPartyData abstractPartyData ? abstractPartyData.uuid : null;
            currentSupplyDropChestQueries.add(fetchPgVoid(c -> Routines.upsertSupplyDropRoundData(c, supplyDropId, data.uuid, partyUuid)));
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
    public static void handleLootChestsDictList(List<GetServerLootChestsRecord> dictList) {
        try {
            for (GetServerLootChestsRecord dict : dictList) {
                LocationCoordinate locationCoordinate = new LocationCoordinate(dict.getWorldName(), dict.getX(), dict.getY(), dict.getZ());
                LootChestData lootChestData = new LootChestData(LootTableType.valueOf(dict.getLootTableName()), dict.getMinAmount(), dict.getLootVariance(), dict.getRestockTime(), dict.getDirection() instanceof String string ? BlockFace.valueOf(string) : null, Material.valueOf(dict.getBlockType()));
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

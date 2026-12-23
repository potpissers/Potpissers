package com.memeasaur.potpissersdefault.loot;

import org.bukkit.entity.*;
import org.bukkit.inventory.BlockInventoryHolder;
import java.sql.*;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.WeakHashMap;
import com.memeasaur.potpissersdefault.Classes.LocationCoordinate;


// Loot chests and the items they drop.
public class LootChestState {
    public static final HashMap<LocationCoordinate, LootChestData> lootChestsCache = new HashMap<>();
    public static final Set<Entity> lootChestItems = Collections.newSetFromMap(new WeakHashMap<>());
    public static final Set<BlockInventoryHolder> openedLootChests = Collections.newSetFromMap(new WeakHashMap<>());
    public static final Set<CompletableFuture<Void>> currentSupplyDropChestQueries = Collections.newSetFromMap(new WeakHashMap<>()); // TODO -> this doesn't differ between different supply drops, which is fine for now
}

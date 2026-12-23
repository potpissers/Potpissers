package com.memeasaur.potpissersdefault.world;

import org.bukkit.Location;
import org.bukkit.entity.*;
import org.bukkit.inventory.ItemStack;
import java.sql.*;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.List;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import com.memeasaur.potpissersdefault.Classes.ClaimCoordinate;
import com.memeasaur.potpissersdefault.Classes.LocationCoordinate;


// Claims, warps, loot chests and other world state every mode has.
public class WorldState {
    public static final Set<ThrownPotion> headSplashPotions = Collections.newSetFromMap(new WeakHashMap<>());
    public static final ConcurrentHashMap<ClaimCoordinate, Object> claims = new ConcurrentHashMap<>();
    public static CompletableFuture<Void> saveClaimsTask = CompletableFuture.completedFuture(null);
    public static CompletableFuture<Void> queueSaveClaimsTaskTask = CompletableFuture.completedFuture(null);
    public static final HashMap<LocationCoordinate, int[]> claimsBlocks = new HashMap<>(); // TODO: serialize this so restarts doing cause damage
    public static final HashMap<String, ArrayList<Location>> arenaWarps = new HashMap<>();
    public static final HashMap<String, Location> publicWarps = new HashMap<>();
    public static final HashMap<String, Location> privateWarps = new HashMap<>();
    public static List<String> immutableDefaultKitNamesCache;
    public static List<String> consumableKitNamesCache;
    public static List<String> arenaNamesCache;
    public static final HashMap<LocationCoordinate, String> serverWarps = new HashMap<>();
    public static final HashMap<LocationCoordinate, Location> locationWarps = new HashMap<>();
    public static final Set<FishHook> grappleHooks = Collections.newSetFromMap(new WeakHashMap<>());
    public static final Set<ItemStack> fightTrackerItemStacks = Collections.newSetFromMap(new WeakHashMap<>());
    public static final HashMap<UUID, ItemStack> spawnCannonChestplates = new HashMap<>(); // TODO same as claimsBlockMap
    public static ItemStack[] hubKit;
}

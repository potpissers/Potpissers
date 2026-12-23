package com.memeasaur.potpissersdefault.world;

import net.kyori.adventure.text.Component;
import org.bukkit.block.Block;
import org.bukkit.entity.AbstractArrow;
import org.bukkit.entity.ThrownPotion;
import com.memeasaur.potpissersdefault.Classes.LocationCoordinate;
import java.sql.Types;
import java.util.*;
import static com.memeasaur.potpissersdefault.PotpissersDefault.*;
import static com.memeasaur.potpissersdefault.Util.Serialization.SQL.Methods.fetchPgCallNonnullT;
import static com.memeasaur.potpissersdefault.server.ServerState.MODE_JOIN_MESSAGES;
import static com.memeasaur.potpissersdefault.server.ServerState.POSTGRESQL_SERVER_ID;



// State only cubecore and hcf have. PotpissersDefault has what every mode shares.
public class CubecoreState {
    public static final List<Component> CUBECORE_JOIN_MESSAGES = MODE_JOIN_MESSAGES.getOrDefault("cubecore", List.of());
    public static final List<Component> CUBECORE_CLASSES_JOIN_MESSAGES = MODE_JOIN_MESSAGES.getOrDefault("cubecore_classes", List.of());
    // TODO -> get line item lore

    public static Integer bardRegenLevel;
    public static Integer bardStrengthLevel;
    public static Boolean isWeaknessEnabled;
    public static Boolean isBardPassiveDebuffingEnabled;
    public static final int bardRadius = 15;
    public static final int rogueRadius = 3;

    public static final int DEFAULT_KOTH_TIMER = 300;
    public static Map<LocationCoordinate, Integer> capZones;
    public static final Set<Integer> movementRestrictedKothsCache = Collections.newSetFromMap(new WeakHashMap<>());
    private static final Set<UUID> raidableFactionsCache = Collections.newSetFromMap(new WeakHashMap<>());
    public static boolean raidableFactionsCacheContains(UUID uuid) {
        fetchPgCallNonnullT("{? = call get_dtr(?, ?)}", Types.REAL, new Object[]{POSTGRESQL_SERVER_ID, uuid}, Float.class)
                .thenAccept(dtr -> {
                    if (dtr < 0) // TODO -> 0 == raidable?
                        raidableFactionsCache.add(uuid);
                    else
                        raidableFactionsCache.remove(uuid);
                });
        return raidableFactionsCache.contains(uuid);
    }
    public static void raidableFactionsCacheRemove(UUID uuid) {
        raidableFactionsCache.remove(uuid);
    }
    public static final WeakHashMap<AbstractArrow, UUID> archerArrows = new WeakHashMap<>();
    public static final WeakHashMap<ThrownPotion, UUID> rogueDebuffs = new WeakHashMap<>();
    public static final Set<Block> chatOres = Collections.newSetFromMap(new WeakHashMap<>());
}

package com.memeasaur.potpissersdefault.player;

import org.bukkit.entity.*;
import org.bukkit.inventory.ItemStack;
import java.sql.*;
import java.util.*;
import java.util.UUID;
import java.util.WeakHashMap;


// Online players, loggers and duel queues.
public class PlayerCaches {
    public static final WeakHashMap<Player, PlayerData> playerDataCache = new WeakHashMap<>();
    public static final WeakHashMap<Piglin, LoggerData> loggerDataCache = new WeakHashMap<>();
    public static final WeakHashMap<UUID, Piglin> playerLoggerCache = new WeakHashMap<>();
    public static final WeakHashMap<UUID, LoggerUpdate> loggerUpdateCache = new WeakHashMap<>();
    public static final Set<Player> loggerUpdateDeadPlayers = Collections.newSetFromMap(new WeakHashMap<>());
    public static final LinkedHashMap<PlayerData, DuelOptions> playerDuelQueue = new LinkedHashMap<>(); // auto-remove when logout TODO
    public static final LinkedHashMap<AbstractPartyData, DuelOptions> partyDuelQueue = new LinkedHashMap<>();
    public static final WeakHashMap<Entity, DuelTracker> duelEntities = new WeakHashMap<>(); // TODO -> make serialize these and remove them onenable, especially duelitems
    public static final WeakHashMap<ItemStack, DuelTracker> duelDeathItemStacks = new WeakHashMap<>();
}

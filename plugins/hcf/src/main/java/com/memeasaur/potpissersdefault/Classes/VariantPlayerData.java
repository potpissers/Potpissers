package com.memeasaur.potpissersdefault.Classes;

import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.UUID;

public abstract class VariantPlayerData extends BasePlayerData {
    public int pvpProtectionTimer;
    public transient BukkitTask pvpProtectionTimerTask;

    protected VariantPlayerData(UUID uuid, HashMap<String, Object> resultDict, Player p, String playerAddress) {
        super(uuid, resultDict, p, playerAddress);
    }
}

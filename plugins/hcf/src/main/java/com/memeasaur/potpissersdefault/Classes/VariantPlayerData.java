package com.memeasaur.potpissersdefault.Classes;

import org.bukkit.scheduler.BukkitTask;

import java.util.UUID;

public abstract class VariantPlayerData extends AbstractData {
    public int pvpProtectionTimer;
    public transient BukkitTask pvpProtectionTimerTask;

    protected VariantPlayerData(UUID uuid) {
        super(uuid);
    }
}

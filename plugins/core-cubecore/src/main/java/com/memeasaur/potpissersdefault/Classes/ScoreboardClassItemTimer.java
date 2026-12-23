package com.memeasaur.potpissersdefault.Classes;

import org.bukkit.Material;

import java.util.UUID;

public class ScoreboardClassItemTimer extends ScoreboardTimer {
    public final Material material;
    public int booster;
    public ScoreboardClassItemTimer(ScoreboardData scoreboardData, int initialTimer, Integer optionalSpamBuffer, PlayerData data, UUID uuid, int sqliteId, Material material) {
        super(scoreboardData, initialTimer, optionalSpamBuffer, data, uuid, sqliteId);
        this.material = material;
    }
}

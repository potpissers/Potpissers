package com.memeasaur.potpissersdefault.Classes;

import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.UUID;

public abstract class VariantPlayerData extends BasePlayerData {
    protected VariantPlayerData(UUID uuid, HashMap<String, Object> resultDict, Player p, String playerAddress) {
        super(uuid, resultDict, p, playerAddress);
    }
}

package com.memeasaur.potpissersdefault.player;

import org.bukkit.entity.Player;
import java.util.HashMap;
import java.util.UUID;
import static com.memeasaur.potpissersdefault.hooks.variant.VariantHooks.*;


public abstract class VariantPlayerData extends BasePlayerData {
    protected VariantPlayerData(UUID uuid, HashMap<String, Object> resultDict, Player p, String playerAddress) {
        super(uuid, resultDict, p, playerAddress);
    }

    public static void handleVariantLogin(PlayerData data, HashMap<String, Object> resultDict, Player p) {
    }
}

package com.memeasaur.potpissersdefault.player;

import com.memeasaur.database.sqlite.tables.records.PlayerDataRecord;
import org.bukkit.entity.Player;
import java.util.HashMap;
import java.util.UUID;

public abstract class VariantPlayerData extends BasePlayerData {
    protected VariantPlayerData(UUID uuid, PlayerDataRecord saved, Player p, String playerAddress) {
        super(uuid, saved, p, playerAddress);
    }

    public static void handleVariantLogin(PlayerData data, PlayerDataRecord saved, Player p) {
    }
}

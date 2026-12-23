package com.memeasaur.potpissersdefault.player;

import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;
import java.util.HashMap;
import java.util.UUID;
import static com.memeasaur.potpissersdefault.Util.Constants.CombatConstants.PVP_PROTECTION_TIMER;
import static com.memeasaur.potpissersdefault.player.PvpProtection.*;
import static com.memeasaur.potpissersdefault.hooks.variant.VariantHooks.*;


public abstract class VariantPlayerData extends BasePlayerData {
    public int pvpProtectionTimer;
    public transient BukkitTask pvpProtectionTimerTask;

    protected VariantPlayerData(UUID uuid, HashMap<String, Object> resultDict, Player p, String playerAddress) {
        super(uuid, resultDict, p, playerAddress);
    }

    public static void handleVariantLogin(PlayerData data, HashMap<String, Object> resultDict, Player p) {
        int timer = PVP_TIMER_SAVES.recall(data.uuid, (int) resultDict.get("pvp_protection_timer"));
        if (timer == 0 && !p.hasPlayedBefore())
            timer = PVP_PROTECTION_TIMER;
        if (!p.isConnected()) { // quit while loading
            data.pvpProtectionTimer = timer;
            savePvpProtectionTimer(data);
        } else if (timer != 0)
            handlePvpProtectionTimer(data, timer);
    }
}

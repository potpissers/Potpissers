package com.memeasaur.potpissersdefault.Listeners.Cubecore;

import com.memeasaur.potpissersdefault.player.PlayerData;
import org.bukkit.WeatherType;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import java.util.Objects;
import static com.memeasaur.potpissersdefault.player.PlayerCaches.playerDataCache;
import static com.memeasaur.potpissersdefault.Util.Cubecore.Methods.ClassUtils.handleBardEffectHold;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Methods.Component.getFocusComponent;



public class PlayerItemHeldListener implements Listener {
    @EventHandler
    void doPlayerItemHeld(PlayerItemHeldEvent e) {
        Player p = e.getPlayer(); // TODO this doesn't cover swapping from inv to off-hand
        PlayerInventory pi = p.getInventory();
        ItemStack is = pi.getItem(e.getNewSlot());
        PlayerData data = playerDataCache.get(p);
        if (is != null) {
            handleBardEffectHold(p, data, is.getType());
            if (is.containsEnchantment(Enchantment.RIPTIDE) && !Objects.equals(p.getPlayerWeather(), WeatherType.DOWNFALL)) {
                p.setPlayerWeather(WeatherType.DOWNFALL);
                p.sendMessage(getFocusComponent("incoming client riptide downfall"));
            }
        }
    }
}

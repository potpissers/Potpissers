package com.memeasaur.potpissersdefault.Listeners;

import com.memeasaur.potpissersdefault.Classes.ClaimCoordinate;
import io.papermc.paper.event.player.PlayerOpenSignEvent;
import org.bukkit.Material;
import org.bukkit.block.Sign;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

import static com.memeasaur.potpissersdefault.PotpissersDefault.playerDataCache;
import static com.memeasaur.potpissersdefault.Util.Claim.Methods.getClaim;
import static com.memeasaur.potpissersdefault.Util.Claim.Methods.isUnbreakableClaim;
import static com.memeasaur.potpissersdefault.Util.Combat.Methods.handleGivePlayerItem;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Constants1.*;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Methods.Component.getNormalComponent;
import static com.memeasaur.potpissersdefault.Util.Serialization.SQL.Methods.fetchSqliteNonnullT;
import static com.memeasaur.potpissersdefault.Util.Serialization.SQL.Methods.fetchSqliteOptionalT;
import static com.memeasaur.potpissersdefault.Util.Serialization.SQL.Sqlite.Constants.UPDATE_ADD_CURRENT_BALANCE_RETURNING_NEW_BALANCE;
import static com.memeasaur.potpissersdefault.Util.Serialization.SQL.Sqlite.Constants.UPDATE_SUBTRACT_CURRENT_BALANCE_RETURNING_OPTIONAL_NEW_BALANCE;
import static com.memeasaur.potpissersdefault.ModeConstants.KEY_SELL_SIGN_STRING;
import static com.memeasaur.potpissersdefault.ModeConstants.KEY_SELL_SIGN_VALUE;
import static com.memeasaur.potpissersdefault.ModeConstants.KEY_BUY_SIGN_ITEM_BYTE_ARRAY;
import static com.memeasaur.potpissersdefault.ModeConstants.KEY_BUY_SIGN_VALUE;

public class PlayerOpenSignListener implements Listener {
    @EventHandler
    void onSignInteract(PlayerOpenSignEvent e) {
        Player p = e.getPlayer();
        Sign sign = e.getSign();
        // Cubecore sign start
        if (sign.getPersistentDataContainer().get(KEY_CUBECORE_SIGN, PersistentDataType.STRING) instanceof String command) {
            e.setCancelled(true);
            p.performCommand(command);
            return;
        }
        // Cubecore sign end

        // Cubecore start
        if (sign.getPersistentDataContainer().get(KEY_SELL_SIGN_STRING, PersistentDataType.STRING) instanceof String string && sign.getPersistentDataContainer().get(KEY_SELL_SIGN_VALUE, PersistentDataType.INTEGER) instanceof Integer price) {
            e.setCancelled(true);
            Material sellMaterial = Material.matchMaterial(string);
            if (!p.getInventory().getItemInMainHand().getType().equals(sellMaterial)) {
                p.sendMessage("invalid (hand item)");
                return;
            }
            else {
                int grossProfit = price * p.getInventory().getItemInMainHand().getAmount();
                p.getInventory().setItemInMainHand(null);
                fetchSqliteNonnullT(UPDATE_ADD_CURRENT_BALANCE_RETURNING_NEW_BALANCE, new Object[]{grossProfit, playerDataCache.get(p).sqliteId}, "current_balance", Integer.class)
                        .thenAccept(currentBalance ->
                                p.sendMessage(getNormalComponent("sold: " + grossProfit + ". new balance: " + currentBalance)));
                return;
            }
        }
        else if (sign.getPersistentDataContainer().get(KEY_BUY_SIGN_VALUE, PersistentDataType.INTEGER) instanceof Integer price) {
            e.setCancelled(true);

            fetchSqliteOptionalT(UPDATE_SUBTRACT_CURRENT_BALANCE_RETURNING_OPTIONAL_NEW_BALANCE, new Object[]{price, playerDataCache.get(p).sqliteId, price}, "current_balance", Integer.class)
                    .thenAccept(optional -> {
                        if (optional.isEmpty())
                            p.sendMessage("invalid (balance)");
                        else {
                            p.sendMessage("done. new balance: " + optional.get());
                            handleGivePlayerItem(p.getInventory(), p, ItemStack.deserializeBytes(sign.getPersistentDataContainer().get(KEY_BUY_SIGN_ITEM_BYTE_ARRAY, PersistentDataType.BYTE_ARRAY)));
                        }
                    });
            return;
        }
        // Cubecore end

        if (!p.getGameMode().isInvulnerable()) {
            if (isUnbreakableClaim(getClaim(new ClaimCoordinate(sign.getBlock())), playerDataCache.get(p))) { // Cubecore // TODO -> one if statement
                e.setCancelled(true);
                return;
            }
        }
    }
}

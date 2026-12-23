package com.memeasaur.potpissersdefault.Commands.Cubecore;

import com.memeasaur.potpissersdefault.Classes.*;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;

import static com.memeasaur.potpissersdefault.PotpissersDefault.*;
import static com.memeasaur.potpissersdefault.Util.CubecoreClasses.Constants.CLASS_ITEMS_LORE_COMPONENT;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Methods.Component.getConsoleComponent;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Methods.Component.getNormalComponent;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Methods1.executeNetworkPlayerMessage;
import static com.memeasaur.potpissersdefault.Util.Serialization.SQL.Methods.*;
import static com.memeasaur.potpissersdefault.Util.Serialization.SQL.Sqlite.Constants.*;

public class CubecoreCommands implements CommandExecutor {
    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String s, @NotNull String[] strings) {
        if (commandSender instanceof Player p)
            switch (command.getName().toLowerCase()) {
                case "pay" -> {
                    OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(strings[0]);
                    if (strings.length > 2)
                        p.sendMessage(getConsoleComponent("?"));
                    if (strings.length < 2)
                        p.sendMessage(getNormalComponent("usage: /pay (player) (amount)"));
                    else if (strings[1].matches("\\d+"))
                        p.sendMessage("invalid (value)");
                    else if (!(offlinePlayer.getName() == null))
                        p.sendMessage("invalid (name)");
                    else {
                        fetchOptionalDict(SQLITE_POOL, RETURN_PLAYER_DATA_LOGGER_UPDATE, new Object[]{offlinePlayer.getUniqueId()})
                                .thenAccept(optional -> {
                                    if (optional.isEmpty())
                                        p.sendMessage("invalid (player data)");
                                    else {
                                        int value = Integer.parseInt(strings[1]);
                                        PlayerData data = playerDataCache.get(p);
                                        fetchSqliteOptionalT(UPDATE_SUBTRACT_CURRENT_BALANCE_RETURNING_OPTIONAL_NEW_BALANCE, new Object[]{value, data.sqliteId, value}, "id", Integer.class)
                                                .thenAccept(optionalSqliteId -> {
                                                    if (optionalSqliteId.isEmpty())
                                                        p.sendMessage("invalid (balance)");
                                                    else
                                                        fetchSqliteNonnullT(UPDATE_ADD_CURRENT_BALANCE_RETURNING_NEW_BALANCE, new Object[]{value, optionalSqliteId.get()}, "current_balance", Integer.class)
                                                                .thenAccept(newBalance -> {
                                                                    p.sendMessage("done");
                                                                    executeNetworkPlayerMessage(offlinePlayer.getUniqueId(), getNormalComponent(p.getName() + " has paid you " + value + ". new balance: " + newBalance));
                                                                });
                                                });
                                    }
                                });
                    }
                    return true;
                }
                case "balance" -> {
                    if (strings.length != 0)
                        p.sendMessage(getConsoleComponent("?"));
                    fetchSqliteNonnullT(RETURN_CURRENT_BALANCE, new Object[]{playerDataCache.get(p).sqliteId}, "current_balance", Integer.class)
                            .thenAccept(currentBalance -> p.sendMessage(getNormalComponent("current balance: " + currentBalance)));
                    return true;
                }
                case "event" -> {
                    if (strings.length > 1)
                        p.sendMessage(getConsoleComponent("?"));
                    fetchDictList(POSTGRES_POOL, "SELECT * FROM get_server_koth_datas(?)", new Object[]{POSTGRESQL_SERVER_ID})
                            .thenAccept(dictList -> {
                                Component eventList = getNormalComponent("- events: ");
                                for (HashMap<String, Object> dict : dictList)
                                    eventList = eventList
                                            .appendNewline()
                                            .append(Component.text("- " + dict.get("name") + ": " + dict.get("world") + ", " + dict.get("x") + ", " + dict.get("y") + ", " + dict.get("z")));
                                p.sendMessage(eventList);
                            });
                    // TODO -> /event (x) for cool details
                }
                case "classitems" -> {
                    if (strings.length > 0)
                        p.sendMessage("?");
                    p.sendMessage(CLASS_ITEMS_LORE_COMPONENT);
                }

                // Hcf start
                case "pvpenable" -> { // TODO -> make opCommand instead of this weird shit
                    if (p.isOp() && strings.length > 0) {
                        Player pArg = Bukkit.getPlayer(strings[0]);
                        if (pArg != null && playerDataCache.get(pArg).pvpProtectionTimer > 0) {
                            playerDataCache.get(pArg).pvpProtectionTimer = 0;
                            p.sendMessage("done");
                            return true;
                        }
                    }
                    PlayerData data = playerDataCache.get(p);
                    if (data.pvpProtectionTimer == 0) {
                        p.sendMessage("invalid (timer)");
                        return true;
                    }
                    else {
                        data.pvpProtectionTimer = 0;
                        p.sendMessage("pvp enabled");
                        return true;
                    }
                }
                // Hcf end
            }
        return false;
    }
}

package com.memeasaur.potpissersdefault.Commands.Cubecore;

import com.memeasaur.database.postgres.Routines;
import com.memeasaur.database.postgres.tables.records.GetServerKothDatasRecord;
import static com.memeasaur.potpissersdefault.Util.Serialization.SQL.Methods.fetchSqlite;
import static com.memeasaur.potpissersdefault.Util.Serialization.SQL.PlayerDataUpdates.fetchSavedPlayer;
import static com.memeasaur.potpissersdefault.Util.Serialization.SQL.CurrentBalance.fetchCurrentBalance;
import static com.memeasaur.potpissersdefault.Util.Serialization.SQL.CurrentBalance.fetchSubtractCurrentBalance;
import static com.memeasaur.potpissersdefault.Util.Serialization.SQL.CurrentBalance.fetchAddCurrentBalance;
import com.memeasaur.potpissersdefault.hooks.variant.VariantHooks;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import java.math.BigInteger;
import java.util.HashMap;
import static com.memeasaur.potpissersdefault.Util.CubecoreClasses.Constants.CLASS_ITEMS_LORE_COMPONENT;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Methods.Component.getConsoleComponent;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Methods.Component.getNormalComponent;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Methods1.executeNetworkPlayerMessage;
import static com.memeasaur.potpissersdefault.Util.Serialization.SQL.Methods.*;
import com.memeasaur.potpissersdefault.player.PlayerData;
import static com.memeasaur.potpissersdefault.server.ServerState.SQLITE_POOL;
import static com.memeasaur.potpissersdefault.server.ServerState.POSTGRES_POOL;
import static com.memeasaur.potpissersdefault.server.ServerState.POSTGRESQL_SERVER_ID;
import static com.memeasaur.potpissersdefault.player.PlayerCaches.playerDataCache;

public class CubecoreCommands implements CommandExecutor {
    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String s, @NotNull String[] strings) {
        if (commandSender instanceof Player p)
            switch (command.getName().toLowerCase()) {
                case "pay" -> {
                    OfflinePlayer offlinePlayer = strings.length < 2 ? null : Bukkit.getOfflinePlayer(strings[0]);
                    if (strings.length > 2)
                        p.sendMessage(getConsoleComponent("?"));
                    if (strings.length < 2)
                        p.sendMessage(getNormalComponent("usage: /pay (player) (amount)"));
                    else if (!strings[1].matches("\\d+") || new BigInteger(strings[1]).signum() == 0 || new BigInteger(strings[1]).bitLength() > 31)
                        p.sendMessage("invalid (value)");
                    else if (offlinePlayer.getName() == null)
                        p.sendMessage("invalid (name)");
                    else if (offlinePlayer.getUniqueId().equals(p.getUniqueId()))
                        p.sendMessage("invalid (self)");
                    else {
                        fetchSqlite(db -> fetchSavedPlayer(db, offlinePlayer.getUniqueId()))
                                .thenAccept(optional -> {
                                    if (optional.isEmpty())
                                        p.sendMessage("invalid (player data)");
                                    else {
                                        int value = Integer.parseInt(strings[1]);
                                        PlayerData data = playerDataCache.get(p);
                                        fetchSubtractCurrentBalance(value, data.sqliteId)
                                                .thenAccept(optionalPayerBalance -> {
                                                    if (optionalPayerBalance.isEmpty())
                                                        p.sendMessage("invalid (balance)");
                                                    else
                                                        fetchAddCurrentBalance(value, optional.get().value1().getUserId())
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
                    fetchCurrentBalance(playerDataCache.get(p).sqliteId)
                            .thenAccept(currentBalance -> p.sendMessage(getNormalComponent("current balance: " + currentBalance)));
                    return true;
                }
                case "event" -> {
                    if (strings.length > 1)
                        p.sendMessage(getConsoleComponent("?"));
                    fetchPg(c -> Routines.getServerKothDatas(c, POSTGRESQL_SERVER_ID))
                            .thenAccept(dictList -> {
                                Component eventList = getNormalComponent("- events: ");
                                for (GetServerKothDatasRecord dict : dictList)
                                    eventList = eventList
                                            .appendNewline()
                                            .append(Component.text("- " + dict.getName() + ": " + dict.getWorld() + ", " + dict.getX() + ", " + dict.getY() + ", " + dict.getZ()));
                                p.sendMessage(eventList);
                            });
                    // TODO -> /event (x) for cool details
                }
                case "classitems" -> {
                    if (strings.length > 0)
                        p.sendMessage("?");
                    p.sendMessage(CLASS_ITEMS_LORE_COMPONENT);
                }
                default -> {
                    return VariantHooks.handleVariantCommand(command, p, strings);
                }
            }
        return false;
    }
}

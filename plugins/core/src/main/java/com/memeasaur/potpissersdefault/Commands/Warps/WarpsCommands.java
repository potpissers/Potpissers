package com.memeasaur.potpissersdefault.Commands.Warps;

import com.memeasaur.potpissersdefault.hooks.ModeHooks;
import com.memeasaur.potpissersdefault.player.PlayerData;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import static com.memeasaur.potpissersdefault.player.LogoutMethods.handleLogoutTeleport;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Constants.LogoutTeleport.*;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Methods.Component.*;
import static com.memeasaur.potpissersdefault.server.ServerState.IS_KIT_SERVER;
import static com.memeasaur.potpissersdefault.world.WorldState.publicWarps;
import static com.memeasaur.potpissersdefault.player.PlayerCaches.playerDataCache;


public class WarpsCommands implements CommandExecutor {
    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String s, @NotNull String[] strings) {
        if (ModeHooks.isModeWarpsDisabled())
            return true;
        if (commandSender instanceof Player p) {
            if (!IS_KIT_SERVER)
                p.sendMessage("invalid (disabled)");
            else
                switch (command.getName().toLowerCase()) {
                    case "spawn" -> {
                        if (strings.length != 0)
                            p.sendMessage(getConsoleComponent("?"));
                        PlayerData data = playerDataCache.get(p);
                        data.logoutTeleportString = "Spawn teleport in ";
                        handleLogoutTeleport(p, data, STRING_SPAWN, Bukkit.getWorld("world").getSpawnLocation());
                    }
                    case "warp" -> {
                        if (strings.length == 0) {
                            StringBuilder stringBuilder = new StringBuilder().append("warps: ");
                            for (String string : publicWarps.keySet())
                                stringBuilder.append(string).append(" ");
                            p.sendMessage(getNormalComponent(stringBuilder.toString()));
                            return true;
                        }
                        if (strings.length > 1)
                            p.sendMessage("?");
                        if (!(publicWarps.getOrDefault(strings[0], null) instanceof Location location))
                            p.sendMessage("invalid (strings)");
                        else
                            handleLogoutTeleport(p, playerDataCache.get(p), STRING_WARP, location);
                        return true;
                    }
                    case "tpa" -> {
                        if (strings.length == 0)
                            p.sendMessage(getNormalComponent("warps you to player arg. usage: /tpa (player)"));
                        else if (!(Bukkit.getPlayer(strings[0]) instanceof Player pArg))
                            p.sendMessage(getNormalComponent("invalid (player)"));
                        else
                            playerDataCache.get(p).handleRequestTpa(p, pArg, playerDataCache.get(pArg));
                    }
                    case "tpahere" -> {
                        if (strings.length == 0)
                            p.sendMessage(getNormalComponent("warps player arg to you. usage: /tpahere (player)"));
                        else if (!(Bukkit.getPlayer(strings[0]) instanceof Player pArg))
                            p.sendMessage(getNormalComponent("invalid (player)"));
                        else
                            playerDataCache.get(p).handleRequestTpaHere(p, pArg, playerDataCache.get(pArg));
                    }
                }
        }
        return false;
    }
}

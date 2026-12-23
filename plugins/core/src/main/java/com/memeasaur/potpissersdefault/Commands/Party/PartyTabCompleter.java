package com.memeasaur.potpissersdefault.Commands.Party;

import com.memeasaur.potpissersdefault.Commands.Support.PartyCompletes;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import java.util.List;
import com.memeasaur.potpissersdefault.hooks.ModeHooks;



public class PartyTabCompleter extends PartyCompletes implements TabCompleter {
    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String s, @NotNull String[] strings) {
        if (commandSender instanceof Player) {
            switch (command.getName().toLowerCase()) {
                case "party" -> {
                    return handlePartyCompletes(strings);
                }
                default -> {
                    if (ModeHooks.handleModeTabComplete(this, command.getName().toLowerCase(), strings) instanceof List<String> completes)
                        return completes;
                }
            }
        }
        return List.of();
    }
}

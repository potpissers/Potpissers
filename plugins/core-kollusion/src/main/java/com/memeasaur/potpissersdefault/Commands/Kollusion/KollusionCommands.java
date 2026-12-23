package com.memeasaur.potpissersdefault.Commands.Kollusion;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.jetbrains.annotations.NotNull;
import java.util.Map;
import java.util.function.Supplier;
import static com.memeasaur.potpissersdefault.server.ServerState.POSTGRES_POOL;
import static com.memeasaur.potpissersdefault.player.PlayerCaches.playerDataCache;
import static com.memeasaur.potpissersdefault.Util.Constants.Claim.Constants.SPAWN_CLAIM;
import static com.memeasaur.potpissersdefault.player.CombatMethods.handleGivePlayerItem;
import static com.memeasaur.potpissersdefault.Util.Item.Methods.getEnchantedDamageableItemStack;
import static com.memeasaur.potpissersdefault.Util.Constants.Kollusion.Constants.KOLLUSION_SPAWN_KIT;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Constants1.RANDOM;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Methods.Component.getConsoleComponent;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Methods.Component.getNormalComponent;
import static com.memeasaur.potpissersdefault.Util.Serialization.SQL.Methods.fetchNonnullDict;

public class KollusionCommands implements CommandExecutor {

    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String s, @NotNull String[] strings) {
        if (commandSender instanceof Player p) {
            switch (command.getName().toLowerCase()) {
                case "mz" -> {
                    if (strings.length == 0) {

                    }
                    else {
                        if (strings.length > 1)
                            p.sendMessage(getConsoleComponent("?"));
                        switch (strings[0]) {

                        }
                    }
                }
                case "mzspawn" -> {
                    if (!playerDataCache.get(p).currentClaim.equals(SPAWN_CLAIM)) {
                        p.sendMessage(Component.text("invalid (spawn)"));
                        return true;
                    }
                    else {
                        fetchNonnullDict(POSTGRES_POOL, "SELECT * FROM get_random_kollusion_spawn()", null)
                                .thenAccept(dict -> {
                                    PlayerInventory playerInventory = p.getInventory();
                                    for (Supplier<ItemStack> itemStackSupplier : KOLLUSION_SPAWN_KIT)
                                        handleGivePlayerItem(playerInventory, p, itemStackSupplier.get());

                                    ItemStack helmet = getEnchantedDamageableItemStack(Material.LEATHER_HELMET, Map.of(Enchantment.VANISHING_CURSE, 1), 2 + RANDOM.nextInt(2));
                                    if (playerInventory.getHelmet() == null)
                                        playerInventory.setHelmet(helmet);
                                    else
                                        handleGivePlayerItem(playerInventory, p, helmet);

                                    p.setHealth(20);
                                    p.setFoodLevel(20);
                                    p.setSaturation(20);
                                    p.teleport(new Location(Bukkit.getWorld((String) dict.get("world_name")), (Integer) dict.get("x"), (Integer) dict.get("y"), (Integer) dict.get("z"), p.getPitch(), p.getYaw()));
                                    p.sendMessage(getNormalComponent("good luck out there"));
                                });
                        return true;
                    }
                }
                case "mzkill" -> {
                }
                case "mzstuck" -> {

                }
            }
        }
        return false;
    }
}

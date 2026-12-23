package com.memeasaur.potpissersdefault.Commands.Kollusion;

import static com.memeasaur.potpissersdefault.Util.Serialization.SQL.Methods.fetchPgVoid;
import com.memeasaur.database.postgres.Routines;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.CreatureSpawner;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.entity.Zombie;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.NotNull;
import static com.memeasaur.potpissersdefault.server.ServerState.POSTGRES_POOL;
import static com.memeasaur.potpissersdefault.Util.Constants.Kollusion.Constants.*;
import static com.memeasaur.potpissersdefault.Util.Kollusion.Methods.*;
import static com.memeasaur.potpissersdefault.Util.Constants.Kollusion.Constants.getKollusionGlassBottle;
import static com.memeasaur.potpissersdefault.Util.Constants.Kollusion.Constants.getKollusionSmallBag;

public class KollusionOpCommands implements CommandExecutor {
    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String s, @NotNull String[] strings) {
        if (commandSender instanceof Player p) {
            switch (command.getName().toLowerCase()) {
                case "getminezitems" -> {
                    PlayerInventory pi = p.getInventory();
                    pi.addItem(getKollusionGlassBottle(Material.GLASS_BOTTLE, KOLLUSION_BOTTLE_MEDIUM));
                    pi.addItem(getKollusionGlassBottle(Material.POTION, KOLLUSION_BOTTLE_MEDIUM));
                    pi.addItem(getKollusionGlassBottle(Material.GLASS_BOTTLE, KOLLUSION_BOTTLE_LARGE));
                    pi.addItem(getKollusionGlassBottle(Material.POTION, KOLLUSION_BOTTLE_LARGE));
                    pi.addItem(getKollusionSmallBag());
                }
                case "getminezgiant" -> {
                    Zombie zombie = (Zombie) p.getWorld().spawnEntity(p.getLocation(), EntityType.ZOMBIE, CreatureSpawnEvent.SpawnReason.CUSTOM);
                    handleKollusionGiant(zombie);
                    p.sendMessage("done");
                    return true;
                }
                case "setmzrandomspawn" -> {
                    Location location = p.getLocation();
                String worldName = location.getWorld().getName();
                    fetchPgVoid(c -> Routines.upsertKollusionSpawn(c, strings[0], worldName, location.getBlockX(), location.getBlockY(), location.getBlockZ()))
                            .thenRun(() ->
                                    p.sendMessage("done"));
                    return true;
                }
                case "setmzgiantspawner" -> {
                    Block block = p.getTargetBlockExact(4);
                    if (block == null || !(block.getState() instanceof CreatureSpawner creatureSpawner)) {
                        p.sendMessage("?");
                        return true;
                    }
                    else {
                        PersistentDataContainer pdc = creatureSpawner.getPersistentDataContainer();
                        if (pdc.has(KEY_KOLLUSION_GIANT)) {
                            p.sendMessage("?");
                            return true;
                        }
                        pdc.set(KEY_KOLLUSION_GIANT, PersistentDataType.BOOLEAN, Boolean.TRUE);
                        creatureSpawner.setMinSpawnDelay(600);
                        creatureSpawner.setMaxSpawnDelay(3600);
                        creatureSpawner.update();
                        p.sendMessage("giant spawner set");
                        return true;
                    }
                }
            }
        }
        return false;
    }
}

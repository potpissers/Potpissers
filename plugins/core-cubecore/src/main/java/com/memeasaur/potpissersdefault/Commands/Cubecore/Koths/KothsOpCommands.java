package com.memeasaur.potpissersdefault.Commands.Cubecore.Koths;

import com.memeasaur.database.postgres.Routines;
import com.memeasaur.potpissersdefault.Classes.LocationCoordinate;
import com.memeasaur.potpissersdefault.player.PlayerData;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import static com.memeasaur.potpissersdefault.Util.Claim.Methods.doObjectUnclaim;
import static com.memeasaur.potpissersdefault.Util.Claim.Methods.handleOpClaimArea;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Methods.Component.getFocusComponent;
import static com.memeasaur.potpissersdefault.mode.ModeConstants.DATA_CAPZONES;
import static com.memeasaur.potpissersdefault.Util.Serialization.IO.Methods.handleBlockingFileSerialization;
import static com.memeasaur.potpissersdefault.Util.Serialization.IO.Methods.writeBinaryFile;
import static com.memeasaur.potpissersdefault.Util.Serialization.SQL.Methods.*;
import static com.memeasaur.potpissersdefault.world.CubecoreState.*;
import static com.memeasaur.potpissersdefault.server.ServerState.plugin;
import static com.memeasaur.potpissersdefault.server.ServerState.config;
import static com.memeasaur.potpissersdefault.server.ServerState.POSTGRES_POOL;
import static com.memeasaur.potpissersdefault.server.ServerState.POSTGRESQL_SERVER_ID;
import static com.memeasaur.potpissersdefault.player.PlayerCaches.playerDataCache;

public class KothsOpCommands implements CommandExecutor {
    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String s, @NotNull String[] strings) {
        if (commandSender instanceof Player p) {
            switch (command.getName().toLowerCase()) {
                case "claimkoth" -> {
                    if (strings.length != 2)
                        p.sendMessage("?");
                    else {
                        Location location = p.getLocation();
                        PlayerData data = playerDataCache.get(p);
                        String worldName = location.getWorld().getEnvironment().name();
                        fetchPgNonnull(c -> Routines.upsertServerKothReturnId(c, strings[0], strings[1], POSTGRESQL_SERVER_ID, worldName, location.getBlockX(), location.getBlockY(), location.getBlockZ()))
                                .thenAccept(id -> {
                                    handleOpClaimArea(p, data.claimPos1, data.claimPos2, id);
                                    p.sendMessage("done");
                                });
                    }
                    return true;
                }
                case "removekoth" -> {
                    if (strings.length != 1)
                        p.sendMessage("?");
                    else
                        fetchPgOptional(c -> Routines.deleteServerKothReturnId(c, strings[0], POSTGRESQL_SERVER_ID))
                                .thenAccept(optionalId -> {
                                    if (optionalId.isEmpty())
                                        p.sendMessage("invalid (koth)");
                                    else {
                                        Integer id = optionalId.get();
                                        doObjectUnclaim(id);
                                        handleCapZoneRemoveIf(optionalId.get(), () -> p.sendMessage(strings[0] + " removed and unclaimed"));
                                    }
                                });
                    return true;
                }
                case "togglekoth" -> {
                    if (strings.length != 1)
                        p.sendMessage("?");
                    fetchPgOptionalRow(c -> Routines.handleServerKothToggleReturnStar(c, strings[0], POSTGRESQL_SERVER_ID, DEFAULT_KOTH_TIMER, false))
                            .thenAccept(optional -> {
                                boolean wasInserted = optional.isPresent();

                                Bukkit.broadcast(getFocusComponent(strings[0] + " has been " + (wasInserted ? "activated" : "deactivated")));
                                if (!wasInserted) {
                                    // TODO -> handle cancel;
                                }
                                else {
                                    // TODO -> handle koth start scoreboard
                                }
//                                if (optional.isEmpty())
//                                    p.sendMessage("invalid (koth)");
                            });
                    return true;
                }
                // TODO -> setactivekothmaxtimer
                case "setkothmaxtimer" -> {
                    if (strings.length < 1)
                        p.sendMessage("?");
                    else if (!strings[0].matches("\\d+"))
                        p.sendMessage("?");
                    else {
                        config.set("defaultKothTimer", Integer.parseInt(strings[0]));
                        plugin.saveConfig();
                        p.sendMessage("done");
                    }
                    return true;
                }
                // TODO -> setactivekothlootfactor
                case "setkothminloot" -> {
                    if (strings.length < 1)
                        p.sendMessage("?");
                    else if (!strings[0].matches("\\d+"))
                        p.sendMessage("?");
                    else
                        fetchPgVoid(c -> Routines.updateServerDefaultLootFactor(c, Integer.parseInt(strings[0]), POSTGRESQL_SERVER_ID))
                                .thenRun(() ->
                                        Bukkit.broadcast(getFocusComponent(p.getName() + " has changed the default koth loot factor to " + strings[0] + "x")));
                    return true;
                }
                case "toggleactivekothpearlable" -> {
                    if (strings.length < 1)
                        p.sendMessage("?");
                    else
                        fetchPgOptional(c -> Routines.toggleActiveKothIsMovementRestrictedReturnResult(c, strings[0], POSTGRESQL_SERVER_ID))
                                .thenAccept(optional -> {
                                    if (optional.isEmpty())
                                        p.sendMessage("invalid (koth)");
                                    else
                                        Bukkit.broadcast(getFocusComponent(p.getName() + " has toggled koth movement restriction on " + strings[0] + ": " + optional.get()));
                                });
                }
                case "claimcapzone" -> {
                    PlayerData data = playerDataCache.get(p);
                    if (strings.length != 1)
                        p.sendMessage("?");
                    else if (data.claimPos1 == null || data.claimPos2 == null)
                        p.sendMessage("?");
                    else
                        fetchServerKothId(strings[0])
                                .thenAccept(optional -> {
                                    if (optional.isEmpty())
                                        p.sendMessage("invalid (server koth)");
                                    else {
                                        Integer serverKothId = optional.get();
                                        HashMap<LocationCoordinate, Integer> newCapZones = new HashMap<>(capZones);
                                        for (int x = Math.min(data.claimPos1.getBlockX(), data.claimPos2.getBlockX()); x <= Math.max(data.claimPos1.getBlockX(), data.claimPos2.getBlockX()); x++)
                                            for (int y = Math.min(data.claimPos1.getBlockY(), data.claimPos2.getBlockY()); y <= Math.max(data.claimPos1.getBlockY(), data.claimPos2.getBlockY()); y++)
                                                for (int z = Math.min(data.claimPos1.getBlockZ(), data.claimPos2.getBlockZ()); z <= Math.max(data.claimPos1.getBlockZ(), data.claimPos2.getBlockZ()); z++)
                                                    newCapZones.put(new LocationCoordinate(data.claimPos1.getWorld().getName(), x, y, z), serverKothId);
                                        handleBlockingFileSerialization("capZones", writeBinaryFile(DATA_CAPZONES, newCapZones))
                                                .thenRun(() -> {
                                                    capZones = Map.copyOf(newCapZones);
                                                    p.sendMessage("done");
                                                });
                                    }
                                });
                    return true;
                }
                case "unclaimcapzone" -> {
                    if (strings.length > 1)
                        p.sendMessage("?");
                    else
                        fetchServerKothId(strings[0])
                                .thenAccept(optional -> {
                                    if (optional.isEmpty())
                                        p.sendMessage("invalid (server koth)");
                                    else
                                        handleCapZoneRemoveIf(optional.get(), () -> p.sendMessage("done"));
                                });
                    return true;
                }
            }
        }
        return false;
    }
    CompletableFuture<Optional<Integer>> fetchServerKothId(String name) {
        return fetchPgOptional(c -> Routines.getServerKothId(c, name, POSTGRESQL_SERVER_ID));
    }
    void handleCapZoneRemoveIf(int serverKothId, Runnable runnable) {
        HashMap<LocationCoordinate, Integer> newCapZones = new HashMap<>(capZones);
        capZones.entrySet()
                .removeIf(entry -> entry.getValue().equals(serverKothId));
        handleBlockingFileSerialization("capZones", writeBinaryFile(DATA_CAPZONES, capZones))
                .thenRun(() -> {
                    capZones = Map.copyOf(newCapZones);
                    runnable.run();
                });
    }
}

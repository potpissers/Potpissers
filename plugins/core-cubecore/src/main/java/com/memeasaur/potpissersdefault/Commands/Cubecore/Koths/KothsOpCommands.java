package com.memeasaur.potpissersdefault.Commands.Cubecore.Koths;

import com.memeasaur.potpissersdefault.Classes.LocationCoordinate;
import com.memeasaur.potpissersdefault.player.PlayerData;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import java.sql.Types;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import static com.memeasaur.potpissersdefault.PotpissersDefault.*;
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
                        fetchPgCallNonnullT("{? = call upsert_server_koth_return_id(?, ?, ?, ?, ?, ?, ?)}", Types.INTEGER, new Object[]{strings[0], strings[1], POSTGRESQL_SERVER_ID, location.getWorld().getEnvironment().name(), location.getBlockX(), location.getBlockY(), location.getBlockZ()}, Integer.class)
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
                        fetchPgCallOptionalT("{? = call delete_server_koth_return_id(?, ?)}", Types.INTEGER, new Object[]{strings[0], POSTGRESQL_SERVER_ID}, Integer.class)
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
                    fetchOptionalDict(POSTGRES_POOL, "SELECT * FROM handle_server_koth_toggle_return_star(?, ?, ?, ?)", new Object[]{strings[0], POSTGRESQL_SERVER_ID, DEFAULT_KOTH_TIMER, Boolean.FALSE})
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
                        fetchQueryVoid(POSTGRES_POOL, "{call update_server_default_loot_factor(?, ?)}", new Object[]{strings[0], POSTGRESQL_SERVER_ID})
                                .thenRun(() ->
                                        Bukkit.broadcast(getFocusComponent(p.getName() + " has changed the default koth loot factor to " + strings[0] + "x")));
                    return true;
                }
                case "toggleactivekothpearlable" -> {
                    if (strings.length < 1)
                        p.sendMessage("?");
                    else
                        fetchPgCallOptionalT("{? = call toggle_active_koth_is_movement_restricted_return_result(?, ?)}", Types.BOOLEAN, new Object[]{strings[0], POSTGRESQL_SERVER_ID}, Boolean.class)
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
        return fetchPgCallOptionalT("{? = call get_server_koth_id(?, ?)}", Types.INTEGER, new Object[]{name, POSTGRESQL_SERVER_ID}, Integer.class);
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

package com.memeasaur.potpissersdefault.Util.Potpissers;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.json.JSONComponentSerializer;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.Chest;
import org.bukkit.block.data.Directional;
import org.bukkit.entity.Player;
import org.bukkit.inventory.BlockInventoryHolder;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.messaging.PluginMessageRecipient;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;
import org.json.simple.JSONObject;
import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import static com.memeasaur.potpissersdefault.PotpissersDefault.*;
import static com.memeasaur.potpissersdefault.Util.Crypto.CURRENT_DEATHBANS_IP_HMAC_KEY;
import static com.memeasaur.potpissersdefault.Util.Crypto.getHmacBytes;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Constants1.*;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Methods.Component.getDangerComponent;
import static com.memeasaur.potpissersdefault.Util.Serialization.SQL.Methods.fetchOptionalDict;
import static com.memeasaur.potpissersdefault.server.ServerState.SERVER;
import static com.memeasaur.potpissersdefault.server.ServerState.plugin;
import static com.memeasaur.potpissersdefault.server.ServerState.POSTGRES_POOL;
import static com.memeasaur.potpissersdefault.server.ServerState.POSTGRESQL_SERVER_ID;




public class Methods1 {
    private static PluginMessageRecipient getPluginMessageRecipient() {
        for (Player player : Bukkit.getOnlinePlayers())
            return player; // velocity is such a piece of shit for requiring this solution. if you use SERVER here it sends one message per player on the fucking server
        return SERVER;
    }
    public static void sendPotpissersPluginMessage(String s, byte[] bytes) {
        getPluginMessageRecipient().sendPluginMessage(plugin, s, bytes);
    }

    public static CompletableFuture<Optional<HashMap<String, Object>>> fetchFarthestUserDeathBan(UUID uuid, int serverId) {
        return fetchOptionalDict(POSTGRES_POOL, "SELECT * FROM get_farthest_user_death_ban(?, ?)", new Object[]{uuid, serverId});
    }
    public static CompletableFuture<Optional<HashMap<String, Object>>> fetchFarthestUserIpDeathban(UUID uuid, String playerAddress, int serverId) {
        return fetchOptionalDict(POSTGRES_POOL, "SELECT * FROM get_farthest_user_ip_deathban(?, ?, ?)", new Object[]{uuid, getHmacBytes(CURRENT_DEATHBANS_IP_HMAC_KEY, playerAddress), serverId});
    }
    public static void executeDeathbanCheck(UUID uuid, Player p, String playerAddress) {
        fetchFarthestUserDeathBan(uuid, POSTGRESQL_SERVER_ID)
                .thenAccept(optionalDIct -> optionalDIct
                        .ifPresent(dict -> // TODO -> just do this entirely in postgres ?
                                p.kick(getDangerComponent("death-banned " + Duration.between(LocalDateTime.now(), ((Timestamp) dict.get("expiration")).toLocalDateTime()).toSeconds() + "s: " + dict.get("death_message")))));
        fetchFarthestUserIpDeathban(uuid, playerAddress, POSTGRESQL_SERVER_ID)
                .thenAccept(optionalResultDict -> optionalResultDict
                        .ifPresent(dict ->
                                p.kick(getDangerComponent("ip-death-banned " + Duration.between(LocalDateTime.now(), ((Timestamp) dict.get("expiration")).toLocalDateTime()).toSeconds() + "s: " + dict.get("death_message")))));
    }
    public static String getPotpissersCommandReason(String[] commandArgs) {
        return String.join(" ", Arrays.copyOfRange(commandArgs, 1, commandArgs.length));
    }
    public static List<String> getOnlinePlayerNamesList() {
        return Bukkit.getOnlinePlayers().stream().map(Player::getName).toList();
    }
    public static void executeNetworkPlayerMessage(UUID uuid, Component msg) {
        sendPotpissersPluginMessage(PLUGIN_PLAYER_MESSAGER, new JSONObject(Map.of("playerUUID", uuid.toString(), "msg", JSONComponentSerializer.json().serialize(msg))).toJSONString().getBytes(StandardCharsets.UTF_8));
    }
    // LootChests start


    // LootChests end

    // Cubecore swords start
    public static void spawnEntityParticles(World world, Particle particleType, Vector boundingBoxCenter, int particleAmount) {
        world.spawnParticle(particleType, boundingBoxCenter.getX(), boundingBoxCenter.getY(), boundingBoxCenter.getZ(), particleAmount);
    }
    // Cubecore swords end
}

package com.memeasaur.potpissersdefault.Util.Serialization.SQL.Postgres;

import com.memeasaur.database.postgres.Routines;
import com.memeasaur.potpissersdefault.chat.ChatPrefix;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.inventory.ItemStack;
import javax.annotation.Nullable;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import static com.memeasaur.potpissersdefault.chat.ChatPrefix.CHAT_PREFIX_ID_MAP;
import static com.memeasaur.potpissersdefault.Util.Crypto.*;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Constants1.CHAT_RANK_COLORS;
import static com.memeasaur.potpissersdefault.Util.Serialization.IO.Methods.fetchBukkitObject;
import static com.memeasaur.potpissersdefault.Util.Serialization.SQL.Methods.*;
import static com.memeasaur.potpissersdefault.server.ServerState.GAMEMODE_NAME;
import static com.memeasaur.potpissersdefault.server.ServerState.POSTGRESQL_SERVER_ID;
import static com.memeasaur.potpissersdefault.world.WorldState.immutableDefaultKitNamesCache;
import static com.memeasaur.potpissersdefault.world.WorldState.arenaNamesCache;

public class Methods {
    public static CompletableFuture<String> fetchChatRankName(UUID uuid) {
        CompletableFuture<String> futureDonationRankName = fetchDonationRankName(uuid);
        return fetchStaffRankName(uuid)
                .thenCompose(optionalStaffRankName ->
                        optionalStaffRankName.<java.util.concurrent.CompletionStage<String>>map(CompletableFuture::completedFuture).orElse(futureDonationRankName));
    }
    public static CompletableFuture<ChatPrefix> fetchNullableChatPrefix(UUID uuid) {
        return fetchPgOptional(c -> Routines.getNullableUserChatPrefixId(c, uuid))
                .thenCompose(nullableId -> CompletableFuture.completedFuture(CHAT_PREFIX_ID_MAP.get(nullableId.orElse(null))));
    }
    public static CompletableFuture<NamedTextColor> fetchChatRankColor(UUID uuid) {
        return fetchChatRankName(uuid).thenCompose(name -> CompletableFuture.completedFuture(CHAT_RANK_COLORS.get(name)));
    }
    public static CompletableFuture<Void> fetchInsertUserReferralVoid(String ip, UUID uuid, @Nullable String string) {
        byte[] ipBytes = getHmacBytes(IP_REFERRAL_IP_HMAC_KEY, ip);
        byte[] referrerBytes = string != null ? getAesGcmFixedIvBytes(IP_REFERRAL_REFERRER_KEY, string) : null;
        return fetchPgVoid(c -> Routines.insertUserReferral(c, ipBytes, referrerBytes, uuid, string));
    }
    public static CompletableFuture<Boolean> handleUserReferralDataFetchExists(UUID uuid, String ip) {
        CompletableFuture<Boolean> futureExists = new CompletableFuture<>();
        byte[] ipBytes = getHmacBytes(IP_REFERRAL_IP_HMAC_KEY, ip);
        fetchPgNonnullRow(c -> Routines.getUserReferralData(c, uuid, ipBytes))
                .thenAccept(data -> {
                    boolean exists = data.getExists();
                    if (!exists && data.getNullableReffererBytes() instanceof byte[] bytes)
                        fetchInsertUserReferralVoid(ip, uuid, getAesGcmFixedIvString(IP_REFERRAL_REFERRER_KEY, bytes))
                                .thenRun(() -> futureExists.complete(Boolean.TRUE));
                    else {
                        if (exists && !data.getIpExists())
                            fetchInsertUserReferralVoid(ip, uuid, data.getNullableRefferer());
                        futureExists.complete(exists);
                    }
                });
        return futureExists;
    }
    public static CompletableFuture<Optional<String>> fetchStaffRankName(UUID uuid) {
        return fetchPgOptional(c -> Routines.getUserStaffRankName(c, uuid, POSTGRESQL_SERVER_ID));
    }
    public static CompletableFuture<String> fetchDonationRankName(UUID uuid) {
        return fetchPgNonnull(c -> Routines.getDonationRank(c, uuid, GAMEMODE_NAME));
    }
    public static CompletableFuture<Void> fetchInsertReviveVoid(UUID revivedUuid, String reason, UUID reviverUuid) {
        return fetchPgVoid(c -> Routines.insertRevive(c, revivedUuid, POSTGRESQL_SERVER_ID, reason, reviverUuid));
    }
    public static CompletableFuture<ItemStack[]> fetchDefaultKitContents(String kitName) {
        return fetchPgNonnull(c -> Routines.getKitBukkitDefaultContents(c, kitName))
                .thenCompose(bytes -> fetchBukkitObject(bytes, ItemStack[].class));
    }
    public static void executeDefaultKitNamesCacheUpdate() {
        fetchPgNonnull(Routines::getKitNames)
                .thenAccept(array -> immutableDefaultKitNamesCache = List.of(array));
    }
    public static void executeDefaultConsumableKitNamesCacheUpdate() {
        fetchPgNonnull(c -> Routines.getServerConsumableKitNames(c, POSTGRESQL_SERVER_ID))
                .thenAccept(list -> immutableDefaultKitNamesCache = List.of(list));
    }
    public static void executeArenaNamesCacheUpdate() {
        fetchPgNonnull(c -> Routines.getArenaNames(c, POSTGRESQL_SERVER_ID))
                .thenAccept(list -> arenaNamesCache = List.of(list));
    }
}

package com.memeasaur.potpissersdefault.Listeners;

import com.memeasaur.database.postgres.Routines;
import com.memeasaur.database.postgres.tables.records.GetFarthestUserPunishmentRecord;
import com.memeasaur.database.postgres.tables.records.GetFarthestUserIpPunishmentRecord;
import java.time.OffsetDateTime;
import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import static com.memeasaur.potpissersdefault.player.AbstractPartyData.executeNetworkPartyMessage;
import static com.memeasaur.potpissersdefault.player.AbstractPartyData.fetchNonnullPartyName;
import static com.memeasaur.potpissersdefault.Util.Crypto.CURRENT_PUNISHMENTS_IP_HMAC_KEY;
import static com.memeasaur.potpissersdefault.Util.Crypto.getHmacBytes;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Constants1.*;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Methods.Component.getDangerComponent;
import static com.memeasaur.potpissersdefault.Util.Serialization.IO.Methods.handlePotpissersExceptions;
import static com.memeasaur.potpissersdefault.Util.Serialization.SQL.Methods.*;
import static com.memeasaur.potpissersdefault.Util.Serialization.SQL.Postgres.Methods.*;
import com.memeasaur.potpissersdefault.hooks.ModeHooks;
import com.memeasaur.potpissersdefault.chat.ChatPrefix;
import com.memeasaur.potpissersdefault.player.AbstractPartyData;
import com.memeasaur.potpissersdefault.player.PlayerData;
import static com.memeasaur.potpissersdefault.server.ServerState.GAMEMODE_NAME;
import static com.memeasaur.potpissersdefault.server.ServerState.GAMEMODE_NAME_SUFFIX;
import static com.memeasaur.potpissersdefault.server.ServerState.SCHEDULER;
import static com.memeasaur.potpissersdefault.server.ServerState.plugin;
import static com.memeasaur.potpissersdefault.server.ServerState.POSTGRES_POOL;
import static com.memeasaur.potpissersdefault.server.ServerState.POSTGRESQL_SERVER_ID;
import static com.memeasaur.potpissersdefault.player.PlayerCaches.playerDataCache;

public class AsyncChatListener implements Listener {
    @EventHandler
    void onPlayerChat(AsyncChatEvent e) {
        e.setCancelled(true);
        Player p = e.getPlayer();
        PlayerData data = playerDataCache.get(p);
        UUID uuid = data.uuid;

        CompletableFuture<Optional<GetFarthestUserPunishmentRecord>> futureFarthestUUIDMuteDict = fetchPgOptionalRow(c -> Routines.getFarthestUserPunishment(c, "mute", uuid, POSTGRESQL_SERVER_ID));
        byte[] ipBytes = getHmacBytes(CURRENT_PUNISHMENTS_IP_HMAC_KEY, data.hostAddress);
        CompletableFuture<Optional<GetFarthestUserIpPunishmentRecord>> futureFarthestIpMuteDict = fetchPgOptionalRow(c -> Routines.getFarthestUserIpPunishment(c, uuid, ipBytes, POSTGRESQL_SERVER_ID, "mute"));
        CompletableFuture<ChatPrefix> futureNullableChatPrefix = fetchNullableChatPrefix(uuid);

//        Component originalComponentMessage = ;

        String tempMessageString = PlainTextComponentSerializer.plainText().serialize(e.originalMessage());
        CompletableFuture<String> futureChatType;
        if (!tempMessageString.isEmpty())
            switch (tempMessageString.charAt(0)) {
                case '#' -> {
                    futureChatType = CompletableFuture.completedFuture(CHAT_ALLY);
                    tempMessageString = tempMessageString.substring(1);
                }
                case '!' -> {
                    futureChatType = CompletableFuture.completedFuture(CHAT_SERVER);
                    tempMessageString = tempMessageString.substring(1);
                }
                case '@' -> {
                    futureChatType = CompletableFuture.completedFuture(CHAT_FACTION);
                    tempMessageString = tempMessageString.substring(1);
                }
                case '$' -> {
                    futureChatType = CompletableFuture.completedFuture(CHAT_LOCAL);
                    tempMessageString = tempMessageString.substring(1);
                }
                default ->
                        futureChatType = fetchPgNonnull(c -> Routines.getUserChatType(c, uuid));
            }
        else
            futureChatType = fetchPgNonnull(c -> Routines.getUserChatType(c, uuid));

        String messageString = tempMessageString;

        fetchChatRankColor(uuid)
                .thenAccept(chatRankColor -> {

                    String preColoredName = "<" + p.getName() + "> ";
                    Component coloredName = Component.text(preColoredName, chatRankColor);

                    String finalFullMessageString = preColoredName + messageString;
                    Component finalOriginalMessageComponent = Component.text(messageString)
                            .clickEvent(ClickEvent.suggestCommand(finalFullMessageString));

                    futureChatType
                            .thenAccept(chatType -> {
                                switch (chatType) {
                                    case CHAT_LOCAL -> {
                                        Component localMessageBody = finalOriginalMessageComponent.color(NamedTextColor.YELLOW);
                                        Component message = coloredName.append(localMessageBody);
                                        SCHEDULER.runTask(plugin, () -> { // TODO ?
                                            for (Player player : p.getLocation().getNearbyPlayers(72)) { // TODO magic number
                                                Component localDistance = Component.text(" [" + Math.round(p.getLocation().distance(player.getLocation())) + "]").color(NamedTextColor.YELLOW);
                                                player.sendMessage(message.append(localDistance));
                                            }
                                        });
//                for (Player player : Bukkit.getOnlinePlayers()) {
//                    if (player)
//                } // TODO show ops all local chats
                                    }
                                    case CHAT_PARTY -> {
                                        Component partyMessageBody = finalOriginalMessageComponent.color(NamedTextColor.GREEN);
                                        Component message = coloredName.append(partyMessageBody);
                                        if (data.mutableNetworkParty[0] instanceof AbstractPartyData party)
                                            executeNetworkPartyMessage(party.uuid, fetchNonnullPartyName(party.uuid), message);
                                            // TODO -> faction too
                                        else
                                            p.sendMessage(message);
                                    }
                                    case CHAT_ALLY -> {
                                        Component allyMessageBody = finalOriginalMessageComponent.color(NamedTextColor.AQUA);
                                        Component message = coloredName.append(allyMessageBody);
                                        if (data.getActiveMutableParty()[0] instanceof AbstractPartyData party) {
                                            CompletableFuture<String> futurePartyName = fetchNonnullPartyName(party.uuid);
                                            party.allyCache.forEach(allyUUID ->
                                                    executeNetworkPartyMessage(allyUUID, futurePartyName, message));
                                            executeNetworkPartyMessage(party.uuid, futurePartyName, message);
                                        } else
                                            p.sendMessage(message);
                                    }
                                    case CHAT_SERVER -> futureFarthestUUIDMuteDict
                                            .thenAccept(optionalFarthestUUIDMute -> futureFarthestIpMuteDict
                                                    .thenAccept(optionalFarthestIpMute ->
                                                            futureNullableChatPrefix.thenAccept(nullableChatPrefix -> {
                                                                try {
                                                                    if ((optionalFarthestUUIDMute.orElse(null) instanceof GetFarthestUserPunishmentRecord dict && dict.getExpiration().isAfter(OffsetDateTime.now()))) {
                                                                        e.setCancelled(true);
                                                                        p.sendMessage(getDangerComponent("muted " + Duration.between(OffsetDateTime.now(), dict.getExpiration()).toSeconds() + "s: " + dict.getReason()));
                                                                        return;
                                                                    } else if (optionalFarthestIpMute.orElse(null) instanceof GetFarthestUserIpPunishmentRecord dict && dict.getExpiration().isAfter(OffsetDateTime.now())) {
                                                                        e.setCancelled(true);
                                                                        p.sendMessage(getDangerComponent("ip-muted " + Duration.between(OffsetDateTime.now(), dict.getExpiration()).toSeconds() + "s: " + dict.getReason()));
                                                                        return;
                                                                    } else {
                                                                        Component publicMessageBody = finalOriginalMessageComponent.color(NamedTextColor.WHITE);
                                                                        Component prefixedColoredName = nullableChatPrefix == null
                                                                                ? coloredName
                                                                                : nullableChatPrefix.component.appendSpace().append(coloredName);
                                                                        ModeHooks.sendModeServerChat(data, prefixedColoredName, publicMessageBody);

                                                                        fetchPgVoid(c -> Routines.handleInsertWebChatHistory(c, uuid, finalFullMessageString, GAMEMODE_NAME, GAMEMODE_NAME_SUFFIX));
                                                                    }
                                                                } catch (Exception ex) {
                                                                    handlePotpissersExceptions(null, ex);
                                                                }
                                                            })));
                                    default -> ModeHooks.handleModeChatType(e, p, data, coloredName, chatType);
                                }
                            });
                });
    }
}

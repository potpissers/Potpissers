package com.memeasaur.potpissersdefault.Commands.Support;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import static com.memeasaur.potpissersdefault.player.NetworkPartyData.*;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Constants1.*;
import com.memeasaur.potpissersdefault.player.AbstractPartyData;
import static com.memeasaur.potpissersdefault.Commands.Party.PartyCommands.*;


// The parts of /party that ModeHooks also uses.
public class PartyWho {
    public void executeOfflinePlayerCommand(OfflinePlayer offlinePlayer, Player p, Runnable runnable) {
        if (offlinePlayer.getName() == null)
            p.sendMessage("invalid (player)");
        else
            runnable.run();
    }
    public Component getFactionMemberDataComponent(UUID factionUUID, ArrayList<HashMap<String, Object>> memberData) { // TODO -> red for dead members, yellow for in-network offline members
        List<Map.Entry<OfflinePlayer, Integer>> memberDataList = new ArrayList<>();
        for (HashMap<String, Object> dict : memberData)
            memberDataList.add(Map.entry(Bukkit.getOfflinePlayer((UUID)dict.get("user_uuid")), PARTY_RANK_LEVELS.get((String) dict.get("name"))));

        memberDataList.sort(Comparator
                .comparing(Map.Entry<OfflinePlayer, Integer>::getValue, Comparator.reverseOrder())
                .thenComparing(entry -> entry.getKey().getName()));

        Component memberComponent = getFWhoConsolePlainComponent("members: ");

        boolean isFirst = true;
        for (Map.Entry<OfflinePlayer, Integer> entry : memberDataList) {
            if (entry.getKey().isOnline()) {
                if (!isFirst)
                    memberComponent = memberComponent.append(getFWhoConsolePlainComponent(", "));

                memberComponent = memberComponent.append(Component.text("*".repeat(Math.max(0, entry.getValue())), NamedTextColor.GREEN).decoration(TextDecoration.ITALIC, false));
                memberComponent = memberComponent.append(Component.text(entry.getKey().getName(), NamedTextColor.GREEN).decoration(TextDecoration.ITALIC, false));
                isFirst = false;
            }
        }
        // TODO -> iterate once
        for (Map.Entry<OfflinePlayer, Integer> entry : memberDataList) {
            if (!entry.getKey().isOnline()) {
                if (!isFirst)
                    memberComponent = memberComponent.append(getFWhoConsolePlainComponent(", "));

                memberComponent = memberComponent.append(Component.text("*".repeat(Math.max(0, entry.getValue())), NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
                memberComponent = memberComponent.append(Component.text(entry.getKey().getName(), NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
                isFirst = false;
                // TODO if player is death-banned meme
            }
        }

        long onlineCount = getOnlinePartyStream().filter(faction -> faction.uuid.equals(factionUUID))
                .findAny() // TODO -> do this in one iteration
                .map(faction -> faction.getOnlineRosterPlayerStream()
                        .count())
                .orElse(0L);

        return getFWhoConsolePlainComponent("player count: ")
                .append(getFWhoGreenPlainComponent(onlineCount + " / " + memberData.size()))
                .appendNewline()
                .append(memberComponent);
    }
    public Component getOtherPartiesData(ArrayList<HashMap<String, Object>> dictList) {
        Component allies = getFWhoConsolePlainComponent("allies: ");
        boolean flagAllies = false;
        Component enemies = getFWhoConsolePlainComponent("enemies: ");
        boolean flagEnemies = false; // TODO -> get allies/enemies total members too
        for (HashMap<String, Object> dict : dictList) {
            UUID partyUUID = (UUID) dict.get("party_arg_uuid");
            AbstractPartyData party = getOnlinePartyStream().filter(party1 -> party1.uuid.equals(partyUUID))
                    .findAny()
                    .orElse(null);
            if (party != null || dict.get("name") != null) {
                if ((Boolean) dict.get("is_ally_else_enemy")) {
                    if (!flagAllies)
                        allies = allies.append(Component.text(", "));
                    allies = allies.append(Component.text((dict.get("name") instanceof String name ? name : "?'s party") + " (" + (party != null ? party.getOnlineRosterPlayerStream().count() : 0) + ")", NamedTextColor.AQUA).decoration(TextDecoration.ITALIC, false));
                    flagAllies = true;
                } else {
                    if (!flagEnemies)
                        enemies = enemies.append(Component.text(", "));
                    enemies = enemies.append(Component.text((dict.get("name") instanceof String name ? name : "?'s party") + " (" + (party != null ? party.getOnlineRosterPlayerStream().count() : 0) + ")", NamedTextColor.RED).decoration(TextDecoration.ITALIC, false));
                    flagEnemies = true;
                }
            }
        }
        return allies.appendNewline().append(enemies);
    }
    public Component getFWhoConsolePlainComponent(String string) {
        return Component.text(string, NamedTextColor.GRAY, TextDecoration.ITALIC);
    }
    public Component getFWhoGreenPlainComponent(String string) {
        return Component.text(string, NamedTextColor.GREEN).decoration(TextDecoration.ITALIC, false);
    }
    public void handleAbstractPartyWhoMessageSuffix(CompletableFuture<ArrayList<HashMap<String, Object>>> futureRelations, CompletableFuture<ArrayList<HashMap<String, Object>>> futureMembers, Player p, Component messagePrefix, UUID partyUUID) {
        futureRelations
                .thenAccept(factionRelations -> futureMembers
                        .thenAccept(factionMembers ->
                                p.sendMessage(messagePrefix
                                        .appendNewline()
                                        .append(getFactionMemberDataComponent(partyUUID, factionMembers))
                                        .appendNewline()
                                        .append(getOtherPartiesData(factionRelations)))));
    }
}

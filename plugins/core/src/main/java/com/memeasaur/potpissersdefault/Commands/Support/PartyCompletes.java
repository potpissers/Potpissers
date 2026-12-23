package com.memeasaur.potpissersdefault.Commands.Support;

import java.util.List;
import static com.memeasaur.potpissersdefault.Util.Potpissers.Methods1.getOnlinePlayerNamesList;


// The parts of /party tab completion that ModeHooks also uses.
public class PartyCompletes {
    public List<String> handlePartyCompletes(String[] strings) {
        switch (strings.length) {
            case 1 -> {
                return List.of("create"
                        , "disband"
                        , "invite"
                        , "uninvite"
                        , "kick"
                        , "join"
                        , "leave"
                        , "officer"
                        , "demote"
                        , "ally"
                        , "enemy"
                        , "neutral"
                        , "focus"
                        , "leader"
                        , "rally"
                        , "warp"
                        , "setwarp");
            }
            case 2 -> {
                switch (strings[0]) {
                    case "invite" -> {
                        return getOnlinePlayerNamesList();
                        // TODO subtract current members
                    }
                    case "kick", "officer", "demote", "leader" -> {
                    }
                    case "uninvite" -> {
                    }
                }
            }
        }
        return List.of();
    }
}

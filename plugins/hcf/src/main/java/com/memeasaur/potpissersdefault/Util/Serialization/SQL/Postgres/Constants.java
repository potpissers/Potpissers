package com.memeasaur.potpissersdefault.Util.Serialization.SQL.Postgres;

public class Constants {
    // TODO -> add current attack speed to fight data etc

    // Cubecore start
//    public static final String RETURN_CURRENT_DTR = """
//            WITH cte AS (SELECT GREATEST(LEAST(EXTRACT(EPOCH FROM (NOW() - frozen_until)) / ?, 1.0), 0.0) AS regen_percentage,
//                                LEAST(COUNT(user_uuid) + 0.01, ?)                                         AS current_max_dtr,
//                                current_minimum_dtr
//                         FROM faction_data
//                                  JOIN faction_current_dtr_regen_players
//                                       ON faction_data.faction_id = faction_current_dtr_regen_players.faction_id
//                                  JOIN factions ON factions.id = faction_data.faction_id
//                         WHERE party_uuid = ?
//                         GROUP BY frozen_until, current_minimum_dtr)
//            SELECT current_minimum_dtr +
//                   ((current_max_dtr - current_minimum_dtr) * regen_percentage) AS current_regen_adjusted_dtr -- minimum + (amount to be regen'd * regen percentage)
//            FROM cte""";
    //    public static final String HANDLE_CREATE_FACTION_RETURNING_OPTIONAL_STAR = """
//            """;
    // Cubecore end
}

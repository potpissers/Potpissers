package com.memeasaur.potpissersdefault.Util.Serialization.SQL;

import org.jooq.Record1;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import static com.memeasaur.database.sqlite.Tables.PLAYER_DATA;
import static com.memeasaur.database.sqlite.Tables.USERS;
import static com.memeasaur.potpissersdefault.Util.Serialization.SQL.Methods.fetchSqlite;
import static org.jooq.impl.DSL.select;

public class CurrentBalance {
    public static CompletableFuture<Integer> fetchCurrentBalance(int sqliteId) {
        return fetchSqlite(db -> db.select(PLAYER_DATA.CURRENT_BALANCE)
                .from(PLAYER_DATA)
                .where(PLAYER_DATA.USER_ID.eq(sqliteId))
                .fetchSingle()
                .value1());
    }
    // Empty if the player cannot afford it.
    public static CompletableFuture<Optional<Integer>> fetchSubtractCurrentBalance(int value, int sqliteId) {
        return fetchSqlite(db -> db.update(PLAYER_DATA)
                .set(PLAYER_DATA.CURRENT_BALANCE, PLAYER_DATA.CURRENT_BALANCE.minus(value))
                .where(PLAYER_DATA.USER_ID.eq(sqliteId).and(PLAYER_DATA.CURRENT_BALANCE.ge(value)))
                .returningResult(PLAYER_DATA.CURRENT_BALANCE)
                .fetchOptional()
                .map(Record1::value1));
    }
    public static CompletableFuture<Integer> fetchAddCurrentBalance(int value, int sqliteId) {
        return fetchSqlite(db -> db.update(PLAYER_DATA)
                .set(PLAYER_DATA.CURRENT_BALANCE, PLAYER_DATA.CURRENT_BALANCE.plus(value))
                .where(PLAYER_DATA.USER_ID.eq(sqliteId))
                .returningResult(PLAYER_DATA.CURRENT_BALANCE)
                .fetchSingle()
                .value1());
    }
    // Empty if the player has never been on this server.
    public static CompletableFuture<Optional<Integer>> fetchSetCurrentBalance(int value, UUID uuid) {
        return fetchSqlite(db -> db.update(PLAYER_DATA)
                .set(PLAYER_DATA.CURRENT_BALANCE, value)
                .where(PLAYER_DATA.USER_ID.eq(select(USERS.ID).from(USERS).where(USERS.USER_UUID.eq(uuid))))
                .returningResult(PLAYER_DATA.CURRENT_BALANCE)
                .fetchOptional()
                .map(Record1::value1));
    }
}

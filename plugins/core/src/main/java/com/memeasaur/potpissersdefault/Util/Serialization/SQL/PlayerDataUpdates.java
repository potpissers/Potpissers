package com.memeasaur.potpissersdefault.Util.Serialization.SQL;

import com.memeasaur.database.sqlite.tables.records.LoggerUpdatesRecord;
import com.memeasaur.database.sqlite.tables.records.PlayerDataRecord;
import org.jooq.DSLContext;
import org.jooq.Record2;
import org.jooq.TableField;
import org.jooq.impl.DSL;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import static com.memeasaur.database.sqlite.Tables.LOGGER_UPDATES;
import static com.memeasaur.database.sqlite.Tables.PLAYER_DATA;
import static com.memeasaur.database.sqlite.Tables.USERS;
import static com.memeasaur.potpissersdefault.Util.Serialization.SQL.Methods.fetchSqlite;
import static com.memeasaur.potpissersdefault.Util.Serialization.SQL.Methods.fetchSqliteVoid;

// The SQLite queries more than one place runs.
public class PlayerDataUpdates {
    public static Optional<Record2<PlayerDataRecord, LoggerUpdatesRecord>> fetchSavedPlayer(DSLContext db, UUID uuid) {
        return db.select(PLAYER_DATA, LOGGER_UPDATES)
                .from(USERS)
                .join(PLAYER_DATA).on(USERS.ID.eq(PLAYER_DATA.USER_ID))
                .join(LOGGER_UPDATES).on(USERS.ID.eq(LOGGER_UPDATES.USER_ID))
                .where(USERS.USER_UUID.eq(uuid))
                .fetchOptional();
    }
    // A user or player data row that already exists is replaced by a new one, with every other column at its default.
    public static CompletableFuture<Integer> fetchReplaceUserReturnId(UUID uuid) {
        return fetchSqlite(db -> db.transactionResult(configuration -> {
            DSLContext transaction = DSL.using(configuration);
            transaction.deleteFrom(USERS).where(USERS.USER_UUID.eq(uuid)).execute();
            return transaction.insertInto(USERS, USERS.USER_UUID)
                    .values(uuid)
                    .returningResult(USERS.ID)
                    .fetchSingle()
                    .value1();
        }));
    }
    public static CompletableFuture<Void> fetchReplacePlayerDataVoid(int sqliteId) {
        return fetchSqliteVoid(db -> db.transaction(configuration -> {
            DSLContext transaction = DSL.using(configuration);
            transaction.deleteFrom(PLAYER_DATA).where(PLAYER_DATA.USER_ID.eq(sqliteId)).execute();
            transaction.insertInto(PLAYER_DATA, PLAYER_DATA.USER_ID).values(sqliteId).execute();
        }));
    }
    public static CompletableFuture<Void> fetchUpsertLoggerUpdateVoid(int sqliteId, Double health, byte[] location, byte[] inventory) {
        return fetchSqliteVoid(db -> db.insertInto(LOGGER_UPDATES,
                        LOGGER_UPDATES.USER_ID, LOGGER_UPDATES.HEALTH, LOGGER_UPDATES.BUKKIT_LOCATION, LOGGER_UPDATES.BUKKIT_INVENTORY)
                .values(sqliteId, health, location, inventory)
                .onConflict(LOGGER_UPDATES.USER_ID)
                .doUpdate()
                .setAllToExcluded()
                .execute());
    }
    public static CompletableFuture<Void> fetchUpdatePlayerDataIntVoid(TableField<PlayerDataRecord, Integer> column, int value, int sqliteId) {
        return fetchSqliteVoid(db -> db.update(PLAYER_DATA)
                .set(column, value)
                .where(PLAYER_DATA.USER_ID.eq(sqliteId))
                .execute());
    }
}

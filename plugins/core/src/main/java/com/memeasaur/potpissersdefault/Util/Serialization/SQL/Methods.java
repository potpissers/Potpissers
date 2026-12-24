package com.memeasaur.potpissersdefault.Util.Serialization.SQL;

import org.jooq.Configuration;
import org.jooq.DSLContext;
import org.jooq.Result;
import org.jooq.SQLDialect;
import org.jooq.exception.DataAccessException;
import org.jooq.impl.DSL;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import static com.memeasaur.potpissersdefault.Util.Serialization.IO.Methods.handlePotpissersExceptions;
import static com.memeasaur.potpissersdefault.server.ServerState.SCHEDULER;
import static com.memeasaur.potpissersdefault.server.ServerState.plugin;
import static com.memeasaur.potpissersdefault.server.ServerState.SQLITE_POOL;
import static com.memeasaur.potpissersdefault.server.ServerState.POSTGRES_POOL;

// Runs jOOQ queries off the main thread and completes their futures on it. The query lambdas run on the async
// thread, so copy anything read from live game state into a local before passing it in.
public class Methods {
    public static Configuration postgres() {
        return DSL.using(POSTGRES_POOL, SQLDialect.POSTGRES).configuration();
    }
    public static DSLContext sqlite() {
        return DSL.using(SQLITE_POOL, SQLDialect.SQLITE);
    }

    private static <T> CompletableFuture<T> fetchAsync(Supplier<T> query) {
        CompletableFuture<T> future = new CompletableFuture<>();

        SCHEDULER.runTaskAsynchronously(plugin, () -> {
            try {
                T result = query.get();
                SCHEDULER.runTask(plugin, () ->
                        future.complete(result));
            } catch (DataAccessException e) {
                handlePotpissersExceptions(future, e);
            }
        });
        return future;
    }
    // A query with no row where one is required is handled like any other SQL error.
    private static <R> R requireRow(Result<?> result, Function<Result<?>, R> first) {
        if (result.isEmpty())
            throw new DataAccessException("THE METHOD CLEARLY SAYS NON NULL!");
        return first.apply(result);
    }

    public static CompletableFuture<Void> fetchPgVoid(Consumer<Configuration> call) {
        return fetchAsync(() -> {
            call.accept(postgres());
            return null;
        });
    }
    public static <T> CompletableFuture<T> fetchPg(Function<Configuration, T> call) {
        return fetchAsync(() -> call.apply(postgres()));
    }
    // A function that returns null here is a bug: the future never completes.
    public static <T> CompletableFuture<T> fetchPgNonnull(Function<Configuration, T> call) {
        return fetchAsync(() -> Objects.requireNonNull(call.apply(postgres()), "ERR: NON NULL!"));
    }
    public static <T> CompletableFuture<Optional<T>> fetchPgOptional(Function<Configuration, T> call) {
        return fetchAsync(() -> Optional.ofNullable(call.apply(postgres())));
    }
    public static <R extends org.jooq.Record> CompletableFuture<Optional<R>> fetchPgOptionalRow(Function<Configuration, Result<R>> call) {
        return fetchAsync(() -> call.apply(postgres()).stream().findFirst());
    }
    @SuppressWarnings("unchecked")
    public static <R extends org.jooq.Record> CompletableFuture<R> fetchPgNonnullRow(Function<Configuration, Result<R>> call) {
        return fetchAsync(() -> requireRow(call.apply(postgres()), result -> (R) result.get(0)));
    }

    public static CompletableFuture<Void> fetchSqliteVoid(Consumer<DSLContext> query) {
        return fetchAsync(() -> {
            query.accept(sqlite());
            return null;
        });
    }
    public static <T> CompletableFuture<T> fetchSqlite(Function<DSLContext, T> query) {
        return fetchAsync(() -> query.apply(sqlite()));
    }
}

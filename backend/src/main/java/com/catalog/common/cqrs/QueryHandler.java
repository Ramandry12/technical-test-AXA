package com.catalog.common.cqrs;

import java.util.concurrent.CompletableFuture;

/**
 * Asynchronous handler for a specific CQRS {@link Query}.
 */
public interface QueryHandler<Q extends Query<R>, R> {
    CompletableFuture<R> handle(Q query);
}


package com.catalog.common.cqrs;

import java.util.concurrent.CompletableFuture;

public interface QueryBus {
    <R, Q extends Query<R>> CompletableFuture<R> dispatch(Q query);
}


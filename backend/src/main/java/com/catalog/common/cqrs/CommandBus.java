package com.catalog.common.cqrs;

import java.util.concurrent.CompletableFuture;

public interface CommandBus {
    <R, C extends Command<R>> CompletableFuture<R> dispatch(C command);
}


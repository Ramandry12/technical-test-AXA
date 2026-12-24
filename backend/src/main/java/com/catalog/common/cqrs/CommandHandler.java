package com.catalog.common.cqrs;

import java.util.concurrent.CompletableFuture;

/**
 * Asynchronous handler for a specific CQRS {@link Command}.
 */
public interface CommandHandler<C extends Command<R>, R> {
    CompletableFuture<R> handle(C command);
}


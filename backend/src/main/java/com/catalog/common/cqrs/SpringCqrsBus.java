package com.catalog.common.cqrs;

import org.springframework.aop.framework.AopProxyUtils;
import org.springframework.core.ResolvableType;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Spring-backed CQRS mediator routing commands and queries to their single registered handler.
 */
@Component
public class SpringCqrsBus implements CommandBus, QueryBus {

    private final Map<Class<?>, CommandHandler<?, ?>> commandHandlers = new ConcurrentHashMap<>();
    private final Map<Class<?>, QueryHandler<?, ?>> queryHandlers = new ConcurrentHashMap<>();

    public SpringCqrsBus(List<CommandHandler<?, ?>> commands, List<QueryHandler<?, ?>> queries) {
        for (CommandHandler<?, ?> handler : commands) {
            Class<?> targetClass = AopProxyUtils.ultimateTargetClass(handler);
            Class<?> commandType = ResolvableType.forClass(targetClass)
                    .as(CommandHandler.class)
                    .getGeneric(0)
                    .resolve();
            if (commandType != null) {
                commandHandlers.put(commandType, handler);
            }
        }
        for (QueryHandler<?, ?> handler : queries) {
            Class<?> targetClass = AopProxyUtils.ultimateTargetClass(handler);
            Class<?> queryType = ResolvableType.forClass(targetClass)
                    .as(QueryHandler.class)
                    .getGeneric(0)
                    .resolve();
            if (queryType != null) {
                queryHandlers.put(queryType, handler);
            }
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public <R, C extends Command<R>> CompletableFuture<R> dispatch(C command) {
        CommandHandler<C, R> handler = (CommandHandler<C, R>) commandHandlers.get(command.getClass());
        if (handler == null) {
            throw new IllegalStateException("No CommandHandler registered for " + command.getClass().getName());
        }
        return handler.handle(command);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <R, Q extends Query<R>> CompletableFuture<R> dispatch(Q query) {
        QueryHandler<Q, R> handler = (QueryHandler<Q, R>) queryHandlers.get(query.getClass());
        if (handler == null) {
            throw new IllegalStateException("No QueryHandler registered for " + query.getClass().getName());
        }
        return handler.handle(query);
    }
}


package com.catalog.product.command;

import com.catalog.common.cqrs.Command;

public record DeleteProductCommand(int id) implements Command<Void> {
}


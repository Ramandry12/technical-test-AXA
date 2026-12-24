package com.catalog.product.command;

import com.catalog.common.cqrs.Command;
import com.catalog.product.dto.ProductResponse;

import java.math.BigDecimal;

public record UpdateProductCommand(int id, String name, String description, BigDecimal price)
        implements Command<ProductResponse> {
}


package com.catalog.product.query;

import com.catalog.common.cqrs.Query;
import com.catalog.product.dto.ProductResponse;

public record GetProductByIdQuery(int id) implements Query<ProductResponse> {
}


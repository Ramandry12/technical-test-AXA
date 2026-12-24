package com.catalog.product.query;

import com.catalog.common.cqrs.Query;
import com.catalog.product.dto.ProductListResponse;

import java.math.BigDecimal;

public record SearchProductsQuery(String name, BigDecimal minPrice, BigDecimal maxPrice)
        implements Query<ProductListResponse> {
}


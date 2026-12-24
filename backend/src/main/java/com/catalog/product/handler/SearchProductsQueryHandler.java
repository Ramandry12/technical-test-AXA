package com.catalog.product.handler;

import com.catalog.common.cqrs.QueryHandler;
import com.catalog.common.exception.BadRequestException;
import com.catalog.product.dto.ProductListResponse;
import com.catalog.product.query.SearchProductsQuery;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Service
public class SearchProductsQueryHandler implements QueryHandler<SearchProductsQuery, ProductListResponse> {

    private final ProductQueryCache queryCache;

    public SearchProductsQueryHandler(ProductQueryCache queryCache) {
        this.queryCache = queryCache;
    }

    @Override
    @Async("applicationTaskExecutor")
    public CompletableFuture<ProductListResponse> handle(SearchProductsQuery query) {
        if (query.minPrice() != null && query.maxPrice() != null
                && query.minPrice().compareTo(query.maxPrice()) > 0) {
            throw new BadRequestException("minPrice must be less than or equal to maxPrice");
        }
        String name = query.name() != null && !query.name().isBlank() ? query.name().trim() : null;
        return CompletableFuture.completedFuture(queryCache.search(name, query.minPrice(), query.maxPrice()));
    }
}

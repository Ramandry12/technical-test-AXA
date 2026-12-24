package com.catalog.product.handler;

import com.catalog.common.cqrs.QueryHandler;
import com.catalog.product.dto.ProductResponse;
import com.catalog.product.query.GetProductByIdQuery;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

/**
 * CQRS read-side handler. Runs asynchronously; caching is delegated to {@link ProductQueryCache}
 * so the cached value is the plain DTO rather than the CompletableFuture wrapper.
 */
@Service
public class GetProductByIdQueryHandler implements QueryHandler<GetProductByIdQuery, ProductResponse> {

    private final ProductQueryCache queryCache;

    public GetProductByIdQueryHandler(ProductQueryCache queryCache) {
        this.queryCache = queryCache;
    }

    @Override
    @Async("applicationTaskExecutor")
    public CompletableFuture<ProductResponse> handle(GetProductByIdQuery query) {
        return CompletableFuture.completedFuture(queryCache.findById(query.id()));
    }
}

package com.catalog.product.handler;

import com.catalog.common.exception.ResourceNotFoundException;
import com.catalog.product.dto.ProductListResponse;
import com.catalog.product.dto.ProductResponse;
import com.catalog.product.repository.ProductReadRepository;
import com.catalog.product.repository.ProductSpecifications;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * Cached read model access for frequently requested product queries (Redis in Docker).
 */
@Component
public class ProductQueryCache {

    private static final Logger log = LogManager.getLogger(ProductQueryCache.class);

    private final ProductReadRepository readRepository;

    public ProductQueryCache(ProductReadRepository readRepository) {
        this.readRepository = readRepository;
    }

    @Cacheable(cacheNames = "products", key = "#id")
    @Transactional(readOnly = true)
    public ProductResponse findById(int id) {
        log.info("Cache miss: loading product id={} from database", id);
        return readRepository.findById(id)
                .map(ProductResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id " + id));
    }

    @Cacheable(cacheNames = "product-search",
            key = "T(java.util.Objects).toString(#name, '') + '|' + T(java.util.Objects).toString(#minPrice, '') + '|' + T(java.util.Objects).toString(#maxPrice, '')")
    @Transactional(readOnly = true)
    public ProductListResponse search(String name, BigDecimal minPrice, BigDecimal maxPrice) {
        log.info("Cache miss: searching products name={} minPrice={} maxPrice={}", name, minPrice, maxPrice);
        return new ProductListResponse(
                readRepository.findAll(
                                ProductSpecifications.withFilters(name, minPrice, maxPrice),
                                Sort.by(Sort.Direction.DESC, "createdAt").and(Sort.by(Sort.Direction.DESC, "id")))
                        .stream()
                        .map(ProductResponse::from)
                        .toList()
        );
    }
}

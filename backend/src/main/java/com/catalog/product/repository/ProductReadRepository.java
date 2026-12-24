package com.catalog.product.repository;

import com.catalog.domain.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

/**
 * CQRS Read-side repository supporting dynamic search and price-range specifications.
 */
public interface ProductReadRepository extends JpaRepository<Product, Integer>, JpaSpecificationExecutor<Product> {
}


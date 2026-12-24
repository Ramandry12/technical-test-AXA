package com.catalog.product.repository;

import com.catalog.domain.Product;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * CQRS Write-side repository dedicated to product mutations.
 */
public interface ProductWriteRepository extends JpaRepository<Product, Integer> {
}


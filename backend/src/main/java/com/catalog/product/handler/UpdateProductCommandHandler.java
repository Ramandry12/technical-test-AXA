package com.catalog.product.handler;

import com.catalog.common.cqrs.CommandHandler;
import com.catalog.common.exception.ResourceNotFoundException;
import com.catalog.domain.Product;
import com.catalog.product.command.UpdateProductCommand;
import com.catalog.product.dto.ProductResponse;
import com.catalog.product.repository.ProductWriteRepository;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Caching;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.CompletableFuture;

@Service
public class UpdateProductCommandHandler implements CommandHandler<UpdateProductCommand, ProductResponse> {

    private static final Logger log = LogManager.getLogger(UpdateProductCommandHandler.class);

    private final ProductWriteRepository writeRepository;

    public UpdateProductCommandHandler(ProductWriteRepository writeRepository) {
        this.writeRepository = writeRepository;
    }

    @Override
    @Async("applicationTaskExecutor")
    @Transactional
    @Caching(evict = {
            @CacheEvict(cacheNames = "products", key = "#command.id()"),
            @CacheEvict(cacheNames = "product-search", allEntries = true)
    })
    public CompletableFuture<ProductResponse> handle(UpdateProductCommand command) {
        Product product = writeRepository.findById(command.id())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id " + command.id()));

        product.setName(command.name().trim());
        product.setDescription(command.description() != null ? command.description().trim() : null);
        product.setPrice(command.price());

        Product saved = writeRepository.save(product);
        log.info("Updated product id={}", saved.getId());
        return CompletableFuture.completedFuture(ProductResponse.from(saved));
    }
}


package com.catalog.product.handler;

import com.catalog.common.cqrs.CommandHandler;
import com.catalog.domain.Product;
import com.catalog.product.command.CreateProductCommand;
import com.catalog.product.dto.ProductResponse;
import com.catalog.product.repository.ProductWriteRepository;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.CompletableFuture;

@Service
public class CreateProductCommandHandler implements CommandHandler<CreateProductCommand, ProductResponse> {

    private static final Logger log = LogManager.getLogger(CreateProductCommandHandler.class);

    private final ProductWriteRepository writeRepository;

    public CreateProductCommandHandler(ProductWriteRepository writeRepository) {
        this.writeRepository = writeRepository;
    }

    @Override
    @Async("applicationTaskExecutor")
    @Transactional
    @CacheEvict(cacheNames = "product-search", allEntries = true)
    public CompletableFuture<ProductResponse> handle(CreateProductCommand command) {
        Product product = new Product(
                command.name().trim(),
                command.description() != null ? command.description().trim() : null,
                command.price()
        );
        Product saved = writeRepository.save(product);
        log.info("Created product id={} name={}", saved.getId(), saved.getName());
        return CompletableFuture.completedFuture(ProductResponse.from(saved));
    }
}


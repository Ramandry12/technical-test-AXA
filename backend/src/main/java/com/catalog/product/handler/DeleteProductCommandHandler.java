package com.catalog.product.handler;

import com.catalog.common.cqrs.CommandHandler;
import com.catalog.common.exception.ResourceNotFoundException;
import com.catalog.product.command.DeleteProductCommand;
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
public class DeleteProductCommandHandler implements CommandHandler<DeleteProductCommand, Void> {

    private static final Logger log = LogManager.getLogger(DeleteProductCommandHandler.class);

    private final ProductWriteRepository writeRepository;

    public DeleteProductCommandHandler(ProductWriteRepository writeRepository) {
        this.writeRepository = writeRepository;
    }

    @Override
    @Async("applicationTaskExecutor")
    @Transactional
    @Caching(evict = {
            @CacheEvict(cacheNames = "products", key = "#command.id()"),
            @CacheEvict(cacheNames = "product-search", allEntries = true)
    })
    public CompletableFuture<Void> handle(DeleteProductCommand command) {
        if (!writeRepository.existsById(command.id())) {
            throw new ResourceNotFoundException("Product not found with id " + command.id());
        }
        writeRepository.deleteById(command.id());
        log.info("Deleted product id={}", command.id());
        return CompletableFuture.completedFuture(null);
    }
}


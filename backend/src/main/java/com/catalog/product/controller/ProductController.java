package com.catalog.product.controller;

import com.catalog.common.cqrs.CommandBus;
import com.catalog.common.cqrs.QueryBus;
import com.catalog.product.command.CreateProductCommand;
import com.catalog.product.command.DeleteProductCommand;
import com.catalog.product.command.UpdateProductCommand;
import com.catalog.product.dto.ProductListResponse;
import com.catalog.product.dto.ProductRequest;
import com.catalog.product.dto.ProductResponse;
import com.catalog.product.query.GetProductByIdQuery;
import com.catalog.product.query.SearchProductsQuery;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/products")
@Validated
@Tag(name = "Products", description = "CRUD and search operations for products")
@SecurityRequirement(name = "bearerAuth")
public class ProductController {

    private final CommandBus commandBus;
    private final QueryBus queryBus;

    public ProductController(CommandBus commandBus, QueryBus queryBus) {
        this.commandBus = commandBus;
        this.queryBus = queryBus;
    }

    @GetMapping
    @Operation(summary = "List or filter products")
    public CompletableFuture<ResponseEntity<ProductListResponse>> listProducts(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) @DecimalMin("0") BigDecimal minPrice,
            @RequestParam(required = false) @DecimalMin("0") BigDecimal maxPrice) {
        return runSearch(name, minPrice, maxPrice);
    }

    @GetMapping("/search")
    @Operation(summary = "Search products by name and price range")
    public CompletableFuture<ResponseEntity<ProductListResponse>> searchProducts(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) @DecimalMin("0") BigDecimal minPrice,
            @RequestParam(required = false) @DecimalMin("0") BigDecimal maxPrice) {
        return runSearch(name, minPrice, maxPrice);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get product detail by ID")
    public CompletableFuture<ResponseEntity<ProductResponse>> findProduct(@PathVariable int id) {
        return queryBus.dispatch(new GetProductByIdQuery(id)).thenApply(ResponseEntity::ok);
    }

    @PostMapping
    @Operation(summary = "Create a new product")
    public CompletableFuture<ResponseEntity<ProductResponse>> addProduct(@Valid @RequestBody ProductRequest body) {
        CreateProductCommand cmd = new CreateProductCommand(body.getName(), body.getDescription(), body.getPrice());
        return commandBus.dispatch(cmd).thenApply(res -> ResponseEntity.status(HttpStatus.CREATED).body(res));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing product")
    public CompletableFuture<ResponseEntity<ProductResponse>> editProduct(
            @PathVariable int id,
            @Valid @RequestBody ProductRequest body) {
        UpdateProductCommand cmd = new UpdateProductCommand(id, body.getName(), body.getDescription(), body.getPrice());
        return commandBus.dispatch(cmd).thenApply(ResponseEntity::ok);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a product")
    public CompletableFuture<ResponseEntity<Void>> removeProduct(@PathVariable int id) {
        return commandBus.dispatch(new DeleteProductCommand(id))
                .thenApply(ignored -> ResponseEntity.noContent().build());
    }

    private CompletableFuture<ResponseEntity<ProductListResponse>> runSearch(
            String name, BigDecimal minPrice, BigDecimal maxPrice) {
        return queryBus.dispatch(new SearchProductsQuery(name, minPrice, maxPrice))
                .thenApply(ResponseEntity::ok);
    }
}

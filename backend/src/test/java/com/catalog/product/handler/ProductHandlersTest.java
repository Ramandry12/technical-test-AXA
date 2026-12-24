package com.catalog.product.handler;

import com.catalog.common.exception.BadRequestException;
import com.catalog.common.exception.ResourceNotFoundException;
import com.catalog.domain.Product;
import com.catalog.product.command.CreateProductCommand;
import com.catalog.product.command.DeleteProductCommand;
import com.catalog.product.command.UpdateProductCommand;
import com.catalog.product.dto.ProductResponse;
import com.catalog.product.query.GetProductByIdQuery;
import com.catalog.product.query.SearchProductsQuery;
import com.catalog.product.repository.ProductReadRepository;
import com.catalog.product.repository.ProductWriteRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductHandlersTest {

    @Mock
    private ProductWriteRepository writeRepo;

    @Mock
    private ProductReadRepository readRepo;

    @InjectMocks
    private CreateProductCommandHandler createHandler;

    @InjectMocks
    private UpdateProductCommandHandler updateHandler;

    @InjectMocks
    private DeleteProductCommandHandler deleteHandler;

    private Product buildProduct(int id, String name, String price) {
        Product p = new Product(name, "sample", new BigDecimal(price));
        p.setId(id);
        p.setCreatedAt(new Date());
        return p;
    }

    @Test
    void createTrimsAndSaves() {
        when(writeRepo.save(any(Product.class))).thenAnswer(inv -> {
            Product item = inv.getArgument(0);
            item.setId(11);
            return item;
        });

        ProductResponse out = createHandler
                .handle(new CreateProductCommand("  Lamp  ", "  LED  ", new BigDecimal("25.50")))
                .join();

        assertThat(out.getId()).isEqualTo(11);
        assertThat(out.getName()).isEqualTo("Lamp");
        assertThat(out.getDescription()).isEqualTo("LED");
    }

    @Test
    void updateChangesExistingFields() {
        Product existing = buildProduct(2, "Old", "10.00");
        when(writeRepo.findById(2)).thenReturn(Optional.of(existing));
        when(writeRepo.save(existing)).thenReturn(existing);

        ProductResponse out = updateHandler
                .handle(new UpdateProductCommand(2, "New", null, new BigDecimal("19.99")))
                .join();

        assertThat(out.getName()).isEqualTo("New");
        assertThat(out.getDescription()).isNull();
        assertThat(out.getPrice()).isEqualByComparingTo("19.99");
    }

    @Test
    void updateThrowsWhenMissing() {
        when(writeRepo.findById(99)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> updateHandler.handle(new UpdateProductCommand(99, "X", null, BigDecimal.ONE)))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void deleteRemovesExistingRecord() {
        when(writeRepo.existsById(4)).thenReturn(true);
        deleteHandler.handle(new DeleteProductCommand(4)).join();
        verify(writeRepo).deleteById(4);
    }

    @Test
    void deleteThrowsWhenMissing() {
        when(writeRepo.existsById(4)).thenReturn(false);
        assertThatThrownBy(() -> deleteHandler.handle(new DeleteProductCommand(4)))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(writeRepo, never()).deleteById(4);
    }

    @Test
    @SuppressWarnings("unchecked")
    void readCacheReturnsMatchesAndNotFound() {
        ProductQueryCache cache = new ProductQueryCache(readRepo);
        when(readRepo.findAll(any(Specification.class), any(Sort.class)))
                .thenReturn(List.of(buildProduct(1, "Desk", "120.00")));
        when(readRepo.findById(1)).thenReturn(Optional.of(buildProduct(1, "Desk", "120.00")));
        when(readRepo.findById(8)).thenReturn(Optional.empty());

        assertThat(cache.search("desk", BigDecimal.ZERO, new BigDecimal("200")).getTotal()).isEqualTo(1);
        assertThat(cache.findById(1).getName()).isEqualTo("Desk");
        assertThatThrownBy(() -> cache.findById(8)).isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void searchRejectsInvalidRange() {
        SearchProductsQueryHandler handler = new SearchProductsQueryHandler(new ProductQueryCache(readRepo));
        assertThatThrownBy(() -> handler.handle(
                new SearchProductsQuery(null, new BigDecimal("500"), new BigDecimal("100"))))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void getByIdDelegatesToCache() {
        when(readRepo.findById(6)).thenReturn(Optional.of(buildProduct(6, "Chair", "80.00")));
        GetProductByIdQueryHandler handler = new GetProductByIdQueryHandler(new ProductQueryCache(readRepo));
        assertThat(handler.handle(new GetProductByIdQuery(6)).join().getId()).isEqualTo(6);
    }
}

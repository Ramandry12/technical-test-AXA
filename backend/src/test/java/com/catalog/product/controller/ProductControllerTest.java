package com.catalog.product.controller;

import com.catalog.common.cqrs.CommandBus;
import com.catalog.common.cqrs.QueryBus;
import com.catalog.common.exception.ResourceNotFoundException;
import com.catalog.product.command.CreateProductCommand;
import com.catalog.product.command.DeleteProductCommand;
import com.catalog.product.command.UpdateProductCommand;
import com.catalog.product.dto.ProductListResponse;
import com.catalog.product.dto.ProductRequest;
import com.catalog.product.dto.ProductResponse;
import com.catalog.product.query.GetProductByIdQuery;
import com.catalog.product.query.SearchProductsQuery;
import com.catalog.security.JwtService;
import com.catalog.security.SecurityConfig;
import com.catalog.support.AsyncMvc;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProductController.class)
@Import(SecurityConfig.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper json;

    @MockitoBean
    private CommandBus commands;

    @MockitoBean
    private QueryBus queries;

    @MockitoBean
    private JwtService jwt;

    @MockitoBean
    private UserDetailsService users;

    private ProductResponse sample(int id) {
        return new ProductResponse(id, "Monitor", "4K display", new BigDecimal("399.00"), new Date());
    }

    @Test
    void listWithoutTokenReturnsUnauthorized() throws Exception {
        mvc.perform(get("/api/products"))
                .andExpect(status().isUnauthorized());
        verifyNoInteractions(queries);
    }

    @Test
    @WithMockUser
    void listAndSearchReturnProducts() throws Exception {
        doReturn(CompletableFuture.completedFuture(new ProductListResponse(List.of(sample(1)))))
                .when(queries).dispatch(any(SearchProductsQuery.class));

        AsyncMvc.perform(mvc, get("/api/products").param("name", "mon"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1));

        AsyncMvc.perform(mvc, get("/api/products/search").param("minPrice", "100").param("maxPrice", "500"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].name").value("Monitor"));
    }

    @Test
    @WithMockUser
    void getByIdReturnsProductOrNotFound() throws Exception {
        doReturn(CompletableFuture.completedFuture(sample(3)))
                .when(queries).dispatch(any(GetProductByIdQuery.class));

        AsyncMvc.perform(mvc, get("/api/products/3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(3));

        doReturn(CompletableFuture.failedFuture(new ResourceNotFoundException("Missing")))
                .when(queries).dispatch(any(GetProductByIdQuery.class));

        AsyncMvc.perform(mvc, get("/api/products/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    void createValidAndInvalidRequests() throws Exception {
        doReturn(CompletableFuture.completedFuture(sample(10)))
                .when(commands).dispatch(any(CreateProductCommand.class));

        ProductRequest valid = new ProductRequest("Monitor", "4K", new BigDecimal("399.00"));
        AsyncMvc.perform(mvc, post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(valid)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10));

        ProductRequest invalid = new ProductRequest("", null, new BigDecimal("0"));
        mvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.name").exists())
                .andExpect(jsonPath("$.validationErrors.price").exists());
    }

    @Test
    @WithMockUser
    void updateAndDeleteWork() throws Exception {
        doReturn(CompletableFuture.completedFuture(sample(5)))
                .when(commands).dispatch(any(UpdateProductCommand.class));

        ProductRequest body = new ProductRequest("Monitor Pro", "Updated", new BigDecimal("449.00"));
        AsyncMvc.perform(mvc, put("/api/products/5")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(body)))
                .andExpect(status().isOk());

        doReturn(CompletableFuture.completedFuture(null))
                .when(commands).dispatch(any(DeleteProductCommand.class));

        AsyncMvc.perform(mvc, delete("/api/products/5"))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser
    void unexpectedFailureReturns500() throws Exception {
        doReturn(CompletableFuture.failedFuture(new RuntimeException("unexpected")))
                .when(commands).dispatch(any(DeleteProductCommand.class));

        AsyncMvc.perform(mvc, delete("/api/products/5"))
                .andExpect(status().isInternalServerError());
    }
}

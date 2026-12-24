package com.catalog.product.dto;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Non-final wrapper DTO so Redis JSON caching preserves typed list deserialization cleanly.
 */
public class ProductListResponse implements Serializable {

    private List<ProductResponse> items = new ArrayList<>();
    private int total;

    public ProductListResponse() {
    }

    public ProductListResponse(List<ProductResponse> items) {
        // Always copy into a mutable ArrayList so Redis JSON (de)serialization is type-safe
        this.items = items != null ? new ArrayList<>(items) : new ArrayList<>();
        this.total = this.items.size();
    }

    public List<ProductResponse> getItems() {
        return items;
    }

    public void setItems(List<ProductResponse> items) {
        this.items = items != null ? new ArrayList<>(items) : new ArrayList<>();
        this.total = this.items.size();
    }

    public int getTotal() {
        return total;
    }

    public void setTotal(int total) {
        this.total = total;
    }
}


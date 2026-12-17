package com.antoninaolhovik.catalog.dto;

import com.antoninaolhovik.catalog.model.ProductState;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record ProductDto(String name,
                         String sku,
                         BigDecimal price,
                         BigDecimal specialPrice,
                         LocalDate specialFrom,
                         LocalDate specialTo,
                         ProductState state,
                         String brand,
                         List<String> categories,
                         String imageUrl) {

    public ProductDto {
        categories = categories == null ? List.of() : categories;
    }
}

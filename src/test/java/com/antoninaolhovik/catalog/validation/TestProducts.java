package com.antoninaolhovik.catalog.validation;

import com.antoninaolhovik.catalog.dto.ProductDto;
import com.antoninaolhovik.catalog.dto.ProductExportFileDto;
import com.antoninaolhovik.catalog.model.ProductState;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

final class TestProducts {

    static final Instant NOW = Instant.parse("2026-03-25T12:00:00Z");

    private TestProducts() {
    }

    static ProductDto product(String sku) {
        return product("Apple Fruit", sku, "100.00");
    }

    static ProductDto product(String name, String sku, String price) {
        return new ProductDto(name, sku, price == null ? null : new BigDecimal(price), null, null, null,
                ProductState.ACTIVE, "Shelf 3", List.of("Fruits"), "https://img.example.com/apple.jpg");
    }

    static ProductDto productWithImageUrl(String imageUrl) {
        return new ProductDto("Apple Fruit", "802999", new BigDecimal("100.00"), null, null, null,
                ProductState.ACTIVE, null, List.of(), imageUrl);
    }

    static ProductDto specialProduct(String price, String specialPrice, LocalDate from, LocalDate to) {
        return new ProductDto("Apple Fruit", "802999", price == null ? null : new BigDecimal(price),
                new BigDecimal(specialPrice), from, to, ProductState.ACTIVE, null, List.of(), null);
    }

    static ProductExportFileDto file(ProductDto... products) {
        return new ProductExportFileDto("PARTNER-A", NOW, Arrays.asList(products));
    }
}

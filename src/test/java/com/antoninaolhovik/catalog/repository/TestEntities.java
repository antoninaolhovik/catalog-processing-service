package com.antoninaolhovik.catalog.repository;

import com.antoninaolhovik.catalog.model.Product;
import com.antoninaolhovik.catalog.model.ProductState;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

final class TestEntities {

    private TestEntities() {
    }

    static Product createTestProduct(String sku, String partnerId) {
        Product product = new Product();
        product.setName("Apple Fruit");
        product.setSku(sku);
        product.setPrice(new BigDecimal("41238.00"));
        product.setSpecialPrice(new BigDecimal("35000.00"));
        product.setSpecialFrom(LocalDate.of(2026, 3, 1));
        product.setSpecialTo(LocalDate.of(2026, 4, 1));
        product.setState(ProductState.ACTIVE);
        product.setBrand("Shelf 3");
        product.setImageUrl("https://img.example.com/apple.jpg");
        product.setPartnerId(partnerId);
        product.setSourceFileName("products_" + partnerId + "_2026-03-23.json");
        product.setImportedAt(Instant.parse("2026-03-23T10:30:00Z"));
        return product;
    }
}

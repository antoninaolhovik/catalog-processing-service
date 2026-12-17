package com.antoninaolhovik.catalog.dto;

import com.antoninaolhovik.catalog.model.ProductState;

import org.hibernate.validator.constraints.URL;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ProductDto(@NotBlank String name,
                         @NotBlank String sku,
                         @NotNull @Positive @Digits(integer = 8, fraction = 2) BigDecimal price,
                         @Positive @Digits(integer = 8, fraction = 2) BigDecimal specialPrice,
                         LocalDate specialFrom,
                         LocalDate specialTo,
                         @NotNull ProductState state,
                         String brand,
                         List<String> categories,
                         @URL String imageUrl) {

    public ProductDto {
        categories = categories == null ? List.of() : categories;
    }
}

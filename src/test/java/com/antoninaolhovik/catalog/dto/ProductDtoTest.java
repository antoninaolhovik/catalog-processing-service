package com.antoninaolhovik.catalog.dto;

import com.antoninaolhovik.catalog.model.ProductState;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ProductDtoTest {

    @Test
    void shouldTurnNullCategoriesIntoEmptyList() {
        ProductDto product = productWithCategories(null);

        assertThat(product.categories()).isEmpty();
    }

    @Test
    void shouldKeepGivenCategories() {
        ProductDto product = productWithCategories(List.of("Fruits"));

        assertThat(product.categories()).containsExactly("Fruits");
    }

    private static ProductDto productWithCategories(List<String> categories) {
        return new ProductDto("Apple", "802999", new BigDecimal("10.00"), null, null, null,
                ProductState.ACTIVE, null, categories, null);
    }
}

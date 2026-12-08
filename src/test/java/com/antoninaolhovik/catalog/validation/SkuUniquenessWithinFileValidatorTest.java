package com.antoninaolhovik.catalog.validation;

import org.junit.jupiter.api.Test;

import static com.antoninaolhovik.catalog.validation.TestProducts.file;
import static com.antoninaolhovik.catalog.validation.TestProducts.product;
import static org.assertj.core.api.Assertions.assertThat;

class SkuUniquenessWithinFileValidatorTest {

    private final SkuUniquenessWithinFileValidator validator = new SkuUniquenessWithinFileValidator();

    @Test
    void shouldAcceptUniqueSkus() {
        assertThat(validator.validate(file(product("1"), product("2"), product("3"))).valid()).isTrue();
    }

    @Test
    void shouldReportDuplicateWithBothIndexes() {
        ValidationResult result = validator.validate(file(product("1"), product("2"), product("1")));

        assertThat(result.errors()).containsExactly("products[2].sku: duplicate of products[0].sku (1)");
    }

    @Test
    void shouldIgnoreBlankAndMissingSkus() {
        assertThat(validator.validate(file(product(" "), product(" "), product(null), product(null))).valid()).isTrue();
    }
}

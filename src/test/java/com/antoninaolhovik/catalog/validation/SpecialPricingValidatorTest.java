package com.antoninaolhovik.catalog.validation;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;

import static com.antoninaolhovik.catalog.validation.TestProducts.NOW;
import static com.antoninaolhovik.catalog.validation.TestProducts.file;
import static com.antoninaolhovik.catalog.validation.TestProducts.product;
import static com.antoninaolhovik.catalog.validation.TestProducts.specialProduct;
import static org.assertj.core.api.Assertions.assertThat;

class SpecialPricingValidatorTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 3, 25);
    private static final LocalDate FROM = LocalDate.of(2026, 3, 1);
    private static final LocalDate TO = LocalDate.of(2026, 4, 1);

    private final SpecialPricingValidator validator = new SpecialPricingValidator(Clock.fixed(NOW, ZoneOffset.UTC));

    @Test
    void shouldSkipProductWithoutSpecialPrice() {
        assertThat(validator.validate(file(product("802999"))).valid()).isTrue();
    }

    @Test
    void shouldAcceptValidSpecialPrice() {
        assertThat(validator.validate(file(specialProduct("100", "80", FROM, TO))).valid()).isTrue();
        assertThat(validator.validate(file(specialProduct("100", "80", FROM, TODAY))).valid()).isTrue();
    }

    @Test
    void shouldRequireBothDates() {
        ValidationResult result = validator.validate(file(specialProduct("100", "80", null, null)));

        assertThat(result.errors()).containsExactly(
                "products[0].specialFrom: required when specialPrice is set",
                "products[0].specialTo: required when specialPrice is set");
    }

    @Test
    void shouldRejectSpecialPriceNotLessThanPrice() {
        assertThat(validator.validate(file(specialProduct("100", "100", FROM, TO))).errors())
                .containsExactly("products[0].specialPrice: must be less than price");
        assertThat(validator.validate(file(specialProduct("100", "120", FROM, TO))).errors())
                .containsExactly("products[0].specialPrice: must be less than price");
    }

    @Test
    void shouldSkipPriceComparisonWhenPriceIsMissing() {
        assertThat(validator.validate(file(specialProduct(null, "80", FROM, TO))).valid()).isTrue();
    }

    @Test
    void shouldRejectFromNotBeforeTo() {
        ValidationResult result = validator.validate(file(specialProduct("100", "80", TO, TO)));

        assertThat(result.errors()).containsExactly("products[0].specialFrom: must be before specialTo");
    }

    @Test
    void shouldRejectSpecialToInThePast() {
        ValidationResult result = validator.validate(file(specialProduct("100", "80", FROM, TODAY.minusDays(1))));

        assertThat(result.errors()).containsExactly("products[0].specialTo: must not be in the past");
    }
}

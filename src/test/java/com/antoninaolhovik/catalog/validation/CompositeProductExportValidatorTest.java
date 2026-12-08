package com.antoninaolhovik.catalog.validation;

import com.antoninaolhovik.catalog.config.ValidatorConfig;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;

import jakarta.validation.ValidatorFactory;

import static com.antoninaolhovik.catalog.validation.TestProducts.NOW;
import static com.antoninaolhovik.catalog.validation.TestProducts.file;
import static com.antoninaolhovik.catalog.validation.TestProducts.product;
import static com.antoninaolhovik.catalog.validation.TestProducts.specialProduct;
import static org.assertj.core.api.Assertions.assertThat;

class CompositeProductExportValidatorTest {

    @Test
    void shouldRunAllRulesAndMergeErrorsInRuleOrder() {
        ProductExportValidator first = dto -> ValidationResult.invalid("first");
        ProductExportValidator passing = dto -> ValidationResult.ok();
        ProductExportValidator last = dto -> ValidationResult.invalid("last-1", "last-2");
        CompositeProductExportValidator composite = new CompositeProductExportValidator(List.of(first, passing, last));

        ValidationResult result = composite.validate(file(product("1")));

        assertThat(result.errors()).containsExactly("first", "last-1", "last-2");
    }

    @Test
    void shouldReturnOkWhenAllRulesPass() {
        ProductExportValidator passing = dto -> ValidationResult.ok();
        CompositeProductExportValidator composite = new CompositeProductExportValidator(List.of(passing, passing));

        assertThat(composite.validate(file(product("1")))).isSameAs(ValidationResult.ok());
    }

    @Test
    void shouldReportErrorsFromSeveralRealRulesInOnePass() {
        try (ValidatorFactory factory = new ValidatorConfig().validatorFactory()) {
            Clock clock = Clock.fixed(NOW, ZoneOffset.UTC);
            CompositeProductExportValidator composite = new CompositeProductExportValidator(List.of(
                    new BeanConstraintValidator(factory.getValidator()),
                    new SkuUniquenessWithinFileValidator(),
                    new SpecialPricingValidator(clock)));

            ValidationResult result = composite.validate(file(
                    product(" ", "1", "100"),
                    product("1"),
                    specialProduct("100", "150", LocalDate.of(2026, 3, 1), LocalDate.of(2026, 4, 1))));

            assertThat(result.errors()).containsExactly(
                    "products[0].name: must not be blank",
                    "products[1].sku: duplicate of products[0].sku (1)",
                    "products[2].specialPrice: must be less than price");
        }
    }
}

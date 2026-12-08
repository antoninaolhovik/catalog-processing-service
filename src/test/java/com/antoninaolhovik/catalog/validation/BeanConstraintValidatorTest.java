package com.antoninaolhovik.catalog.validation;

import com.antoninaolhovik.catalog.config.ValidatorConfig;
import com.antoninaolhovik.catalog.dto.ProductExportFileDto;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import jakarta.validation.ValidatorFactory;

import static com.antoninaolhovik.catalog.validation.TestProducts.NOW;
import static com.antoninaolhovik.catalog.validation.TestProducts.file;
import static com.antoninaolhovik.catalog.validation.TestProducts.product;
import static com.antoninaolhovik.catalog.validation.TestProducts.productWithImageUrl;
import static org.assertj.core.api.Assertions.assertThat;

class BeanConstraintValidatorTest {

    private static final ValidatorFactory FACTORY = new ValidatorConfig().validatorFactory();

    private final BeanConstraintValidator validator = new BeanConstraintValidator(FACTORY.getValidator());

    @AfterAll
    static void closeFactory() {
        FACTORY.close();
    }

    @Test
    void shouldAcceptValidFile() {
        assertThat(validator.validate(file(product("802999"))).valid()).isTrue();
    }

    @Test
    void shouldReportBlankNameAndNegativePriceWithProductIndex() {
        ValidationResult result = validator.validate(file(product("802999"), product(" ", "151855", "-1")));

        assertThat(result.errors()).containsExactly(
                "products[1].name: must not be blank",
                "products[1].price: must be greater than 0");
    }

    @Test
    void shouldReportMissingPrice() {
        ValidationResult result = validator.validate(file(product("Apple Fruit", "802999", null)));

        assertThat(result.errors()).containsExactly("products[0].price: must not be null");
    }

    @Test
    void shouldReportPriceThatDoesNotFitTheDatabaseColumn() {
        ValidationResult result = validator.validate(file(
                product("Apple Fruit", "1", "10.999"),
                product("Apple Fruit", "2", "123456789.00")));

        assertThat(result.errors()).hasSize(2)
                .allMatch(error -> error.contains("numeric value out of bounds"));
    }

    @Test
    void shouldReportInvalidImageUrl() {
        ValidationResult result = validator.validate(file(productWithImageUrl("not a url")));

        assertThat(result.errors()).containsExactly("products[0].imageUrl: must be a valid URL");
    }

    @Test
    void shouldReportFileLevelFields() {
        ValidationResult result = validator.validate(new ProductExportFileDto("", null, List.of()));

        assertThat(result.errors()).containsExactly(
                "exportDate: must not be null",
                "partnerId: must not be blank",
                "products: must not be empty");
    }

    @Test
    void shouldReportNullProduct() {
        ValidationResult result = validator.validate(new ProductExportFileDto("PARTNER-A", NOW, Arrays.asList(product("1"), null)));

        assertThat(result.errors()).containsExactly("products[1].<list element>: must not be null");
    }
}

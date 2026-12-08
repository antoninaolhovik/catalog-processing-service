package com.antoninaolhovik.catalog.validation;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ValidationResultTest {

    @Test
    void okShouldBeValidAndCached() {
        assertThat(ValidationResult.ok().valid()).isTrue();
        assertThat(ValidationResult.ok().errors()).isEmpty();
        assertThat(ValidationResult.ok()).isSameAs(ValidationResult.ok());
    }

    @Test
    void invalidWithoutErrorsShouldReturnOk() {
        assertThat(ValidationResult.invalid(List.of())).isSameAs(ValidationResult.ok());
    }

    @Test
    void invalidShouldKeepErrors() {
        ValidationResult result = ValidationResult.invalid("a", "b");

        assertThat(result.valid()).isFalse();
        assertThat(result.errors()).containsExactly("a", "b");
    }

    @Test
    void errorsShouldBeACopy() {
        List<String> errors = new ArrayList<>(List.of("a"));
        ValidationResult result = ValidationResult.invalid(errors);

        errors.add("b");

        assertThat(result.errors()).containsExactly("a");
    }

    @Test
    void mergeShouldKeepErrorsOfBothInOrder() {
        ValidationResult merged = ValidationResult.invalid("a").merge(ValidationResult.invalid("b", "c"));

        assertThat(merged.errors()).containsExactly("a", "b", "c");
    }

    @Test
    void mergeWithOkShouldReturnTheOtherResult() {
        ValidationResult invalid = ValidationResult.invalid("a");

        assertThat(invalid.merge(ValidationResult.ok())).isSameAs(invalid);
        assertThat(ValidationResult.ok().merge(invalid)).isSameAs(invalid);
        assertThat(ValidationResult.ok().merge(ValidationResult.ok())).isSameAs(ValidationResult.ok());
    }
}

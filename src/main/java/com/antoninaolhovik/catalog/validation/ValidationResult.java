package com.antoninaolhovik.catalog.validation;

import java.util.ArrayList;
import java.util.List;

public record ValidationResult(List<String> errors) {

    private static final ValidationResult OK = new ValidationResult(List.of());

    public ValidationResult {
        errors = List.copyOf(errors);
    }

    public static ValidationResult ok() {
        return OK;
    }

    public static ValidationResult invalid(String... errors) {
        return invalid(List.of(errors));
    }

    public static ValidationResult invalid(List<String> errors) {
        return errors.isEmpty() ? OK : new ValidationResult(errors);
    }

    public boolean valid() {
        return errors.isEmpty();
    }

    public ValidationResult merge(ValidationResult other) {
        if (other.valid()) {
            return this;
        }
        if (valid()) {
            return other;
        }
        List<String> all = new ArrayList<>(errors);
        all.addAll(other.errors);
        return new ValidationResult(all);
    }
}

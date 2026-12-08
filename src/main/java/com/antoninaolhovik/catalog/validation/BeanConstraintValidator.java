package com.antoninaolhovik.catalog.validation;

import com.antoninaolhovik.catalog.dto.ProductExportFileDto;

import org.springframework.stereotype.Component;

import java.util.List;

import jakarta.validation.Validator;

@Component
public class BeanConstraintValidator implements ProductExportValidator {

    private final Validator validator;

    public BeanConstraintValidator(Validator validator) {
        this.validator = validator;
    }

    @Override
    public ValidationResult validate(ProductExportFileDto dto) {
        List<String> errors = validator.validate(dto).stream()
                .map(violation -> violation.getPropertyPath() + ": " + violation.getMessage())
                .sorted()
                .toList();
        return ValidationResult.invalid(errors);
    }
}

package com.antoninaolhovik.catalog.validation;

import com.antoninaolhovik.catalog.dto.ProductDto;
import com.antoninaolhovik.catalog.dto.ProductExportFileDto;

import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Component
public class SpecialPricingValidator implements ProductExportValidator {

    private final Clock clock;

    public SpecialPricingValidator(Clock clock) {
        this.clock = clock;
    }

    @Override
    public ValidationResult validate(ProductExportFileDto dto) {
        if (dto.products() == null) {
            return ValidationResult.ok();
        }
        LocalDate today = LocalDate.now(clock);
        List<String> errors = new ArrayList<>();
        for (int i = 0; i < dto.products().size(); i++) {
            ProductDto product = dto.products().get(i);
            if (product != null && product.specialPrice() != null) {
                errors.addAll(validateProduct("products[" + i + "]", product, today));
            }
        }
        return ValidationResult.invalid(errors);
    }

    private static List<String> validateProduct(String path, ProductDto product, LocalDate today) {
        List<String> errors = new ArrayList<>();
        LocalDate from = product.specialFrom();
        LocalDate to = product.specialTo();
        if (from == null) {
            errors.add(path + ".specialFrom: required when specialPrice is set");
        }
        if (to == null) {
            errors.add(path + ".specialTo: required when specialPrice is set");
        }
        if (from != null && to != null && !from.isBefore(to)) {
            errors.add(path + ".specialFrom: must be before specialTo");
        }
        if (to != null && to.isBefore(today)) {
            errors.add(path + ".specialTo: must not be in the past");
        }
        if (product.price() != null && product.specialPrice().compareTo(product.price()) >= 0) {
            errors.add(path + ".specialPrice: must be less than price");
        }
        return errors;
    }
}

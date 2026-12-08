package com.antoninaolhovik.catalog.validation;

import com.antoninaolhovik.catalog.dto.ProductDto;
import com.antoninaolhovik.catalog.dto.ProductExportFileDto;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class SkuUniquenessWithinFileValidator implements ProductExportValidator {

    @Override
    public ValidationResult validate(ProductExportFileDto dto) {
        List<ProductDto> products = dto.products();
        if (products == null) {
            return ValidationResult.ok();
        }
        Map<String, Integer> firstIndexBySku = new HashMap<>();
        List<String> errors = new ArrayList<>();
        for (int i = 0; i < products.size(); i++) {
            ProductDto product = products.get(i);
            if (!hasSku(product)) {
                continue;
            }
            Integer firstIndex = firstIndexBySku.putIfAbsent(product.sku(), i);
            if (firstIndex != null) {
                errors.add("products[%d].sku: duplicate of products[%d].sku (%s)".formatted(i, firstIndex, product.sku()));
            }
        }
        return ValidationResult.invalid(errors);
    }

    private static boolean hasSku(ProductDto product) {
        return product != null && product.sku() != null && !product.sku().isBlank();
    }
}

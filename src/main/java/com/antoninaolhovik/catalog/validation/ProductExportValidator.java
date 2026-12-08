package com.antoninaolhovik.catalog.validation;

import com.antoninaolhovik.catalog.dto.ProductExportFileDto;

public interface ProductExportValidator {

    ValidationResult validate(ProductExportFileDto dto);
}

package com.antoninaolhovik.catalog.validation;

import com.antoninaolhovik.catalog.config.FileProcessingProperties;
import com.antoninaolhovik.catalog.dto.ProductExportFileDto;

import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

@Component
public class ExportDateRangeValidator implements ProductExportValidator {

    private final Clock clock;
    private final Duration maxAge;

    public ExportDateRangeValidator(Clock clock, FileProcessingProperties properties) {
        this.clock = clock;
        this.maxAge = Duration.ofDays(properties.getMaxExportAgeDays());
    }

    @Override
    public ValidationResult validate(ProductExportFileDto dto) {
        Instant exportDate = dto.exportDate();
        if (exportDate == null) {
            return ValidationResult.ok();
        }
        Instant now = Instant.now(clock);
        if (exportDate.isAfter(now)) {
            return ValidationResult.invalid("exportDate: must not be in the future");
        }
        if (exportDate.isBefore(now.minus(maxAge))) {
            return ValidationResult.invalid("exportDate: must not be older than %d days".formatted(maxAge.toDays()));
        }
        return ValidationResult.ok();
    }
}

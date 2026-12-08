package com.antoninaolhovik.catalog.validation;

import com.antoninaolhovik.catalog.config.FileProcessingProperties;
import com.antoninaolhovik.catalog.dto.ProductExportFileDto;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import static com.antoninaolhovik.catalog.validation.TestProducts.NOW;
import static com.antoninaolhovik.catalog.validation.TestProducts.product;
import static org.assertj.core.api.Assertions.assertThat;

class ExportDateRangeValidatorTest {

    private final ExportDateRangeValidator validator =
            new ExportDateRangeValidator(Clock.fixed(NOW, ZoneOffset.UTC), properties(30));

    @Test
    void shouldAcceptExportDateWithinRange() {
        assertThat(validator.validate(fileExportedAt(NOW.minus(Duration.ofDays(3)))).valid()).isTrue();
        assertThat(validator.validate(fileExportedAt(NOW)).valid()).isTrue();
        assertThat(validator.validate(fileExportedAt(NOW.minus(Duration.ofDays(30)))).valid()).isTrue();
    }

    @Test
    void shouldRejectExportDateInTheFuture() {
        ValidationResult result = validator.validate(fileExportedAt(NOW.plusSeconds(1)));

        assertThat(result.errors()).containsExactly("exportDate: must not be in the future");
    }

    @Test
    void shouldRejectExportDateOlderThanMaxAge() {
        ValidationResult result = validator.validate(fileExportedAt(NOW.minus(Duration.ofDays(30)).minusSeconds(1)));

        assertThat(result.errors()).containsExactly("exportDate: must not be older than 30 days");
    }

    @Test
    void shouldSkipMissingExportDate() {
        assertThat(validator.validate(fileExportedAt(null)).valid()).isTrue();
    }

    private static ProductExportFileDto fileExportedAt(Instant exportDate) {
        return new ProductExportFileDto("PARTNER-A", exportDate, List.of(product("802999")));
    }

    private static FileProcessingProperties properties(int maxExportAgeDays) {
        FileProcessingProperties properties = new FileProcessingProperties();
        properties.setMaxExportAgeDays(maxExportAgeDays);
        return properties;
    }
}

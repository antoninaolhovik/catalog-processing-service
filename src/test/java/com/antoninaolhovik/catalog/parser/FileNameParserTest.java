package com.antoninaolhovik.catalog.parser;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FileNameParserTest {

    private final FileNameParser parser = new FileNameParser();

    @Test
    void shouldParseValidFileName() {
        FileNameMetadata metadata = parser.parse("products_PARTNER-A_2026-03-23.csv");

        assertThat(metadata.partnerId()).isEqualTo("PARTNER-A");
        assertThat(metadata.exportDate()).isEqualTo(LocalDate.of(2026, 3, 23));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "catalog.csv",
            "products_PARTNER-A.csv",
            "products_PARTNER-A_23-03-2026.csv",
            "products_PARTNER-A_2026-03-23.json",
            "products__2026-03-23.csv"
    })
    void shouldRejectNameThatDoesNotMatchPattern(String fileName) {
        assertThatThrownBy(() -> parser.parse(fileName))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining(fileName);
    }

    @Test
    void shouldRejectInvalidDate() {
        assertThatThrownBy(() -> parser.parse("products_PARTNER-A_2026-02-30.csv"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("invalid date");
    }
}

package com.antoninaolhovik.catalog.parser;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class FileFormatTest {

    @Test
    void shouldExposeExtensionWithoutDot() {
        assertThat(FileFormat.JSON.extension()).isEqualTo("json");
        assertThat(FileFormat.CSV.extension()).isEqualTo("csv");
    }

    @Test
    void shouldMatchExtensionIgnoringCase() {
        assertThat(FileFormat.CSV.matches("csv")).isTrue();
        assertThat(FileFormat.CSV.matches("CSV")).isTrue();
        assertThat(FileFormat.CSV.matches("json")).isFalse();
        assertThat(FileFormat.CSV.matches("")).isFalse();
    }
}

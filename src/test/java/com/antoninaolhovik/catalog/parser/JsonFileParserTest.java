package com.antoninaolhovik.catalog.parser;

import com.antoninaolhovik.catalog.dto.ProductDto;
import com.antoninaolhovik.catalog.dto.ProductExportFileDto;
import com.antoninaolhovik.catalog.exception.JsonParsingException;
import com.antoninaolhovik.catalog.model.ProductState;

import org.junit.jupiter.api.Test;

import tools.jackson.databind.json.JsonMapper;

import java.math.BigDecimal;
import java.net.URISyntaxException;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JsonFileParserTest {

    private final JsonFileParser parser = new JsonFileParser(JsonMapper.builder().findAndAddModules().build());

    @Test
    void shouldParseAllFields() {
        ProductExportFileDto dto = parser.parse(resource("json/valid_all_fields.json"));

        assertThat(dto.partnerId()).isEqualTo("PARTNER-A");
        assertThat(dto.exportDate()).isEqualTo(Instant.parse("2026-03-23T10:30:00Z"));
        assertThat(dto.products()).singleElement().satisfies(product -> {
            assertThat(product.name()).isEqualTo("Apple Fruit");
            assertThat(product.sku()).isEqualTo("802999");
            assertThat(product.price()).isEqualByComparingTo("41238.0");
            assertThat(product.specialPrice()).isEqualByComparingTo("35000.0");
            assertThat(product.specialFrom()).isEqualTo(LocalDate.of(2026, 3, 1));
            assertThat(product.specialTo()).isEqualTo(LocalDate.of(2026, 4, 1));
            assertThat(product.state()).isEqualTo(ProductState.ACTIVE);
            assertThat(product.brand()).isEqualTo("Shelf 3");
            assertThat(product.categories()).isEqualTo(List.of("Golden apple Bundles"));
            assertThat(product.imageUrl()).isEqualTo("https://img.example.com/apple.jpg");
        });
    }

    @Test
    void shouldLeaveOptionalFieldsNullWhenMissing() {
        ProductExportFileDto dto = parser.parse(resource("json/valid_required_fields.json"));

        ProductDto product = dto.products().getFirst();
        assertThat(product.sku()).isEqualTo("000000001");
        assertThat(product.price()).isEqualByComparingTo(new BigDecimal("180.0"));
        assertThat(product.state()).isEqualTo(ProductState.INACTIVE);
        assertThat(product.specialPrice()).isNull();
        assertThat(product.specialFrom()).isNull();
        assertThat(product.specialTo()).isNull();
        assertThat(product.brand()).isNull();
        assertThat(product.categories()).isEmpty();
        assertThat(product.imageUrl()).isNull();
    }

    @Test
    void shouldThrowJsonParsingExceptionForMalformedJson() {
        assertThatThrownBy(() -> parser.parse(resource("json/malformed.json")))
                .isInstanceOf(JsonParsingException.class)
                .hasMessageContaining("malformed.json");
    }

    @Test
    void shouldThrowJsonParsingExceptionWhenContentIsNull() {
        assertThatThrownBy(() -> parser.parse(resource("json/null_content.json")))
                .isInstanceOf(JsonParsingException.class)
                .hasMessageContaining("null_content.json")
                .hasMessageContaining("no export object");
    }

    @Test
    void shouldThrowJsonParsingExceptionWhenFileIsMissing() {
        assertThatThrownBy(() -> parser.parse(Path.of("does-not-exist.json")))
                .isInstanceOf(JsonParsingException.class);
    }

    @Test
    void shouldSupportJsonExtensionOnly() {
        assertThat(parser.supports("json")).isTrue();
        assertThat(parser.supports("JSON")).isTrue();
        assertThat(parser.supports("csv")).isFalse();
    }

    static Path resource(String name) {
        try {
            return Path.of(Objects.requireNonNull(
                    JsonFileParserTest.class.getResource("/test-data/parser/" + name), name).toURI());
        } catch (URISyntaxException e) {
            throw new IllegalStateException(e);
        }
    }
}

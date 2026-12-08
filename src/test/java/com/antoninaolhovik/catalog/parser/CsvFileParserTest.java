package com.antoninaolhovik.catalog.parser;

import com.antoninaolhovik.catalog.config.JacksonConfig;
import com.antoninaolhovik.catalog.dto.ProductDto;
import com.antoninaolhovik.catalog.dto.ProductExportFileDto;
import com.antoninaolhovik.catalog.exception.CsvParsingException;
import com.antoninaolhovik.catalog.model.ProductState;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import static com.antoninaolhovik.catalog.parser.JsonFileParserTest.resource;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CsvFileParserTest {

    private static final String ALL_FIELDS = "csv/all-fields/products_PARTNER-A_2026-03-23.csv";
    private static final String MULTIPLE_ROWS = "csv/multiple-rows/products_PARTNER-A_2026-03-23.csv";
    private static final String EMPTY_OPTIONAL = "csv/empty-optional/products_PARTNER-B_2026-03-20.csv";
    private static final String REORDERED_COLUMNS = "csv/reordered-columns/products_PARTNER-A_2026-03-23.csv";
    private static final String WITH_BOM = "csv/bom/products_PARTNER-A_2026-03-23.csv";
    private static final String BAD_VALUE ="csv/bad-value/products_PARTNER-A_2026-03-23.csv";
    private static final String BAD_FILE_NAME = "csv/bad-file-name/catalog.csv";
    private static final String MISSPELLED_HEADER = "csv/misspelled-header/products_PARTNER-A_2026-03-23.csv";

    private final CsvFileParser parser =
            new CsvFileParser(new JacksonConfig().csvObjectMapper(), new FileNameParser());

    @Test
    void shouldParseAllFields() {
        ProductExportFileDto dto = parser.parse(resource(ALL_FIELDS));

        assertThat(dto.products()).singleElement().satisfies(apple -> {
            assertThat(apple.name()).isEqualTo("Apple Fruit");
            assertThat(apple.sku()).isEqualTo("802999");
            assertThat(apple.price()).isEqualByComparingTo("41238.0");
            assertThat(apple.specialPrice()).isEqualByComparingTo("35000.0");
            assertThat(apple.specialFrom()).isEqualTo(LocalDate.of(2026, 3, 1));
            assertThat(apple.specialTo()).isEqualTo(LocalDate.of(2026, 4, 1));
            assertThat(apple.state()).isEqualTo(ProductState.ACTIVE);
            assertThat(apple.brand()).isEqualTo("Shelf 3");
            assertThat(apple.categories()).isEqualTo(List.of("Golden apple Bundles"));
            assertThat(apple.imageUrl()).isEqualTo("https://img.example.com/apple.jpg");
        });
    }

    @Test
    void shouldTakePartnerIdAndExportDateFromFileName() {
        ProductExportFileDto dto = parser.parse(resource(ALL_FIELDS));

        assertThat(dto.partnerId()).isEqualTo("PARTNER-A");
        assertThat(dto.exportDate()).isEqualTo(Instant.parse("2026-03-23T00:00:00Z"));
    }

    @Test
    void shouldParseMultipleRowsInFileOrder() {
        ProductExportFileDto dto = parser.parse(resource(MULTIPLE_ROWS));

        assertThat(dto.products()).extracting(ProductDto::sku)
                .containsExactly("000000001", "802999", "151855", "966857");
        assertThat(dto.products()).extracting(ProductDto::categories)
                .containsExactly(List.of("Fruits"), List.of("Golden apple Bundles"), List.of("Red apples"), List.of());
    }

    @Test
    void shouldTurnEmptyCellsIntoNullAndBlankCategoryIntoEmptyList() {
        ProductExportFileDto dto = parser.parse(resource(EMPTY_OPTIONAL));

        ProductDto banana = dto.products().getFirst();
        assertThat(banana.specialPrice()).isNull();
        assertThat(banana.specialFrom()).isNull();
        assertThat(banana.specialTo()).isNull();
        assertThat(banana.brand()).isNull();
        assertThat(banana.imageUrl()).isNull();
        assertThat(banana.categories()).isEmpty();

        ProductDto watermelon = dto.products().get(1);
        assertThat(watermelon.categories()).as("a category of spaces only").isEmpty();
    }

    @Test
    void shouldMatchColumnsByHeaderNameNotByPosition() {
        ProductDto fromReordered = parser.parse(resource(REORDERED_COLUMNS)).products().getFirst();
        ProductDto fromOriginal = parser.parse(resource(ALL_FIELDS)).products().getFirst();

        assertThat(fromReordered).isEqualTo(fromOriginal);
    }

    @Test
    void shouldIgnoreUtf8BomBeforeHeader() {
        ProductDto fromBom = parser.parse(resource(WITH_BOM)).products().getFirst();
        ProductDto fromOriginal = parser.parse(resource(ALL_FIELDS)).products().getFirst();

        assertThat(fromBom.name()).isEqualTo("Apple Fruit");
        assertThat(fromBom).isEqualTo(fromOriginal);
    }

    @Test
    void shouldThrowCsvParsingExceptionForBadValue() {
        assertThatThrownBy(() -> parser.parse(resource(BAD_VALUE)))
                .isInstanceOf(CsvParsingException.class)
                .hasMessageContaining("products_PARTNER-A_2026-03-23.csv");
    }

    @Test
    void shouldThrowCsvParsingExceptionForUnknownHeader() {
        assertThatThrownBy(() -> parser.parse(resource(MISSPELLED_HEADER)))
                .isInstanceOf(CsvParsingException.class)
                .hasMessageContaining("Nmae");
    }

    @Test
    void shouldThrowCsvParsingExceptionForBadFileName() {
        assertThatThrownBy(() -> parser.parse(resource(BAD_FILE_NAME)))
                .isInstanceOf(CsvParsingException.class)
                .hasMessageContaining("catalog.csv")
                .hasCauseInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldSupportCsvExtensionOnly() {
        assertThat(parser.supports("csv")).isTrue();
        assertThat(parser.supports("CSV")).isTrue();
        assertThat(parser.supports("json")).isFalse();
    }
}

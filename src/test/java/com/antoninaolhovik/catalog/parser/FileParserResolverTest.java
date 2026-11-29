package com.antoninaolhovik.catalog.parser;

import com.antoninaolhovik.catalog.config.JacksonConfig;
import com.antoninaolhovik.catalog.exception.UnsupportedFileFormatException;

import org.junit.jupiter.api.Test;

import tools.jackson.databind.json.JsonMapper;

import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FileParserResolverTest {

    private final JsonFileParser jsonParser = new JsonFileParser(JsonMapper.builder().build());
    private final CsvFileParser csvParser =
            new CsvFileParser(new JacksonConfig().csvObjectMapper(), new FileNameParser());
    private final FileParserResolver resolver = new FileParserResolver(List.of(jsonParser, csvParser));

    @Test
    void shouldReturnParserByExtension() {
        assertThat(resolver.getParser("json")).isSameAs(jsonParser);
        assertThat(resolver.getParser("JSON")).isSameAs(jsonParser);
        assertThat(resolver.getParser("csv")).isSameAs(csvParser);
    }

    @Test
    void shouldReturnParserByFile() {
        assertThat(resolver.getParser(Path.of("data/products.json"))).isSameAs(jsonParser);
        assertThat(resolver.getParser(Path.of("products_PARTNER-A_2026-03-23.csv"))).isSameAs(csvParser);
    }

    @Test
    void shouldThrowForUnsupportedExtension() {
        assertThatThrownBy(() -> resolver.getParser("xml"))
                .isInstanceOf(UnsupportedFileFormatException.class)
                .hasMessageContaining("xml");
        assertThatThrownBy(() -> resolver.getParser(Path.of("README")))
                .isInstanceOf(UnsupportedFileFormatException.class);
    }
}

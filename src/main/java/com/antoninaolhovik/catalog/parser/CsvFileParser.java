package com.antoninaolhovik.catalog.parser;

import com.antoninaolhovik.catalog.dto.ProductDto;
import com.antoninaolhovik.catalog.dto.ProductExportFileDto;
import com.antoninaolhovik.catalog.exception.CsvParsingException;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.MappingIterator;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.ObjectReader;
import tools.jackson.dataformat.csv.CsvSchema;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class CsvFileParser implements FileParser {

    private static final CsvSchema SCHEMA = CsvSchema.emptySchema().withHeader();

    private final ObjectReader rowReader;
    private final FileNameParser fileNameParser;

    public CsvFileParser(@Qualifier("csvObjectMapper") ObjectMapper csvMapper, FileNameParser fileNameParser) {
        this.rowReader = csvMapper.readerFor(CsvProductRow.class)
                .with(SCHEMA)
                .with(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
        this.fileNameParser = fileNameParser;
    }

    @Override
    public ProductExportFileDto parse(Path file) {
        String fileName = file.getFileName().toString();
        log.debug("Parsing CSV file {}", fileName);
        try {
            FileNameMetadata metadata = fileNameParser.parse(fileName);
            List<ProductDto> products = readRows(file).stream()
                    .map(CsvFileParser::toProductDto)
                    .toList();
            Instant exportDate = metadata.exportDate().atStartOfDay(ZoneOffset.UTC).toInstant();
            log.debug("Parsed {} products from {} (partner {})", products.size(), fileName, metadata.partnerId());
            return new ProductExportFileDto(metadata.partnerId(), exportDate, products);
        } catch (IOException | JacksonException | IllegalArgumentException e) {
            throw new CsvParsingException(fileName, e);
        }
    }

    @Override
    public boolean supports(String extension) {
        return FileFormat.CSV.matches(extension);
    }

    private List<CsvProductRow> readRows(Path file) throws IOException {
        try (InputStream in = Files.newInputStream(file);
             MappingIterator<CsvProductRow> rows = rowReader.readValues(in)) {
            return rows.readAll();
        }
    }

    private static ProductDto toProductDto(CsvProductRow row) {
        String category = row.category() == null ? "" : row.category().strip();
        List<String> categories = category.isEmpty() ? List.of() : List.of(category);
        return new ProductDto(
                row.name(),
                row.sku(),
                row.price(),
                row.specialPrice(),
                row.specialFrom(),
                row.specialTo(),
                row.state(),
                row.brand(),
                categories,
                row.imageUrl());
    }
}

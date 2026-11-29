package com.antoninaolhovik.catalog.parser;

import com.antoninaolhovik.catalog.dto.ProductExportFileDto;
import com.antoninaolhovik.catalog.exception.JsonParsingException;

import org.springframework.stereotype.Component;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class JsonFileParser implements FileParser {

    private final JsonMapper jsonMapper;

    /**
     * Injects the JsonMapper type, not ObjectMapper: there are two ObjectMapper beans
     * (JSON and CSV), and asking for JsonMapper makes the choice explicit.
     */
    public JsonFileParser(JsonMapper jsonMapper) {
        this.jsonMapper = jsonMapper;
    }

    @Override
    public ProductExportFileDto parse(Path file) {
        log.debug("Parsing JSON file {}", file.getFileName());
        try {
            String content = Files.readString(file);
            ProductExportFileDto dto = jsonMapper.readValue(content, ProductExportFileDto.class);
            if (dto == null) {
                throw new JsonParsingException(file.getFileName().toString(),
                        new IllegalArgumentException("file contains no export object"));
            }
            log.debug("Parsed {} products from {} (partner {})",
                    dto.products() == null ? 0 : dto.products().size(), file.getFileName(), dto.partnerId());
            return dto;
        } catch (IOException | JacksonException e) {
            throw new JsonParsingException(file.getFileName().toString(), e);
        }
    }

    @Override
    public boolean supports(String extension) {
        return FileFormat.JSON.matches(extension);
    }
}

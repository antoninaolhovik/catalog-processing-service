package com.antoninaolhovik.catalog.parser;

import com.antoninaolhovik.catalog.dto.ProductExportFileDto;

import java.nio.file.Path;

public interface FileParser {

    ProductExportFileDto parse(Path file);

    boolean supports(String extension);
}

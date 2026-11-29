package com.antoninaolhovik.catalog.parser;

import com.antoninaolhovik.catalog.exception.UnsupportedFileFormatException;

import org.springframework.stereotype.Component;

import java.nio.file.Path;
import java.util.List;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class FileParserResolver {

    private final List<FileParser> parsers;

    public FileParserResolver(List<FileParser> parsers) {
        this.parsers = List.copyOf(parsers);
        log.info("Registered file parsers: {}",
                this.parsers.stream().map(parser -> parser.getClass().getSimpleName()).toList());
    }

    public FileParser getParser(String extension) {
        return parsers.stream()
                .filter(parser -> parser.supports(extension))
                .findFirst()
                .orElseThrow(() -> new UnsupportedFileFormatException(extension));
    }

    public FileParser getParser(Path file) {
        return getParser(extensionOf(file));
    }

    static String extensionOf(Path file) {
        String name = file.getFileName().toString();
        int dot = name.lastIndexOf('.');
        return dot < 0 ? "" : name.substring(dot + 1);
    }
}

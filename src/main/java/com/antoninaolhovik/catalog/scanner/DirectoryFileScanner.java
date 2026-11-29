package com.antoninaolhovik.catalog.scanner;

import com.antoninaolhovik.catalog.parser.FileFormat;

import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class DirectoryFileScanner implements FileScanner {

    static final String GLOB = Arrays.stream(FileFormat.values())
            .map(FileFormat::extension)
            .collect(Collectors.joining(",", "*.{", "}"));

    @Override
    public List<Path> scan(Path directory) throws IOException {
        List<Path> files = new ArrayList<>();
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(directory, GLOB)) {
            for (Path entry : stream) {
                if (Files.isRegularFile(entry)) {
                    files.add(entry);
                }
            }
        }
        files.sort(Comparator.naturalOrder());
        log.debug("Found {} file(s) in {}", files.size(), directory);
        return files;
    }
}

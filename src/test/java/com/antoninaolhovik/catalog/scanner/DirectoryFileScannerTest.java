package com.antoninaolhovik.catalog.scanner;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DirectoryFileScannerTest {

    private final DirectoryFileScanner scanner = new DirectoryFileScanner();

    @TempDir
    Path inputDir;

    @Test
    void shouldBuildGlobFromFileFormats() {
        assertThat(DirectoryFileScanner.GLOB).isEqualTo("*.{json,csv}");
    }

    @Test
    void shouldReturnOnlyJsonAndCsvFilesSortedByName() throws IOException {
        Files.createFile(inputDir.resolve("products_PARTNER-B_2026-03-20.csv"));
        Files.createFile(inputDir.resolve("b.json"));
        Files.createFile(inputDir.resolve("a.json"));
        Files.createFile(inputDir.resolve("notes.txt"));
        Files.createFile(inputDir.resolve("products.xml"));
        Files.createFile(inputDir.resolve("a.json.error"));

        List<Path> files = scanner.scan(inputDir);

        assertThat(files).extracting(file -> file.getFileName().toString())
                .containsExactly("a.json", "b.json", "products_PARTNER-B_2026-03-20.csv");
    }

    @Test
    void shouldIgnoreDirectoriesAndNestedFiles() throws IOException {
        Path subDir = Files.createDirectory(inputDir.resolve("archive.json"));
        Files.createFile(subDir.resolve("nested.json"));
        Files.createFile(inputDir.resolve("products.json"));

        List<Path> files = scanner.scan(inputDir);

        assertThat(files).containsExactly(inputDir.resolve("products.json"));
    }

    @Test
    void shouldReturnEmptyListForEmptyDirectory() throws IOException {
        assertThat(scanner.scan(inputDir)).isEmpty();
    }

    @Test
    void shouldThrowWhenDirectoryDoesNotExist() {
        Path missing = inputDir.resolve("missing");

        assertThatThrownBy(() -> scanner.scan(missing))
                .isInstanceOf(NoSuchFileException.class);
    }
}

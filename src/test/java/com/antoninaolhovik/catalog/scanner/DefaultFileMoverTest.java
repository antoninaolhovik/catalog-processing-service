package com.antoninaolhovik.catalog.scanner;

import com.antoninaolhovik.catalog.config.FileProcessingProperties;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DefaultFileMoverTest {

    @TempDir
    Path tempDir;

    private Path inputDir;
    private Path processedDir;
    private Path failedDir;
    private DefaultFileMover mover;

    @BeforeEach
    void setUp() throws IOException {
        inputDir = Files.createDirectory(tempDir.resolve("input"));
        processedDir = Files.createDirectory(tempDir.resolve("processed"));
        failedDir = Files.createDirectory(tempDir.resolve("failed"));

        FileProcessingProperties properties = new FileProcessingProperties();
        properties.setProcessedDir(processedDir.toString());
        properties.setFailedDir(failedDir.toString());
        mover = new DefaultFileMover(properties);
    }

    @Test
    void shouldMoveFileToProcessed() throws IOException {
        Path file = Files.writeString(inputDir.resolve("products.json"), "{}");

        Path moved = mover.moveToProcessed(file);

        assertThat(moved).isEqualTo(processedDir.resolve("products.json")).hasContent("{}");
        assertThat(file).doesNotExist();
    }

    @Test
    void shouldReplaceFileWithSameNameInProcessed() throws IOException {
        Files.writeString(processedDir.resolve("products.json"), "old");
        Path file = Files.writeString(inputDir.resolve("products.json"), "new");

        Path moved = mover.moveToProcessed(file);

        assertThat(moved).hasContent("new");
        assertThat(file).doesNotExist();
    }

    @Test
    void shouldMoveFileToFailedAndWriteErrorFile() throws IOException {
        Path file = Files.writeString(inputDir.resolve("products.csv"), "bad");

        Path moved = mover.moveToFailed(file, "Cannot parse file products.csv");

        assertThat(moved).isEqualTo(failedDir.resolve("products.csv")).hasContent("bad");
        assertThat(failedDir.resolve("products.csv.error")).hasContent("Cannot parse file products.csv");
        assertThat(file).doesNotExist();
    }

    @Test
    void shouldOverwriteOldErrorFileWhenSameFileFailsAgain() throws IOException {
        Files.writeString(failedDir.resolve("products.csv"), "old");
        Files.writeString(failedDir.resolve("products.csv.error"), "old error");
        Path file = Files.writeString(inputDir.resolve("products.csv"), "new");

        mover.moveToFailed(file, "new error");

        assertThat(failedDir.resolve("products.csv")).hasContent("new");
        assertThat(failedDir.resolve("products.csv.error")).hasContent("new error");
    }

    @Test
    void shouldThrowWhenFileDoesNotExist() {
        Path missing = inputDir.resolve("missing.json");

        assertThatThrownBy(() -> mover.moveToProcessed(missing))
                .isInstanceOf(NoSuchFileException.class);
    }
}

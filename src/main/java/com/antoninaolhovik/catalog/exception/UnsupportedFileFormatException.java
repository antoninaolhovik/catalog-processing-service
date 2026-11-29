package com.antoninaolhovik.catalog.exception;

public class UnsupportedFileFormatException extends RuntimeException {

    public UnsupportedFileFormatException(String extension) {
        super("Unsupported file format: '%s'".formatted(extension));
    }
}

package com.antoninaolhovik.catalog.exception;

import lombok.Getter;

@Getter
public class FileParsingException extends RuntimeException {

    private final String fileName;

    public FileParsingException(String fileName, String message, Throwable cause) {
        super("Cannot parse file %s: %s".formatted(fileName, message), cause);
        this.fileName = fileName;
    }
}

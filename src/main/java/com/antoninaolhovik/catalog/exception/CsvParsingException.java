package com.antoninaolhovik.catalog.exception;

public class CsvParsingException extends FileParsingException {

    public CsvParsingException(String fileName, Throwable cause) {
        super(fileName, cause.getMessage(), cause);
    }
}

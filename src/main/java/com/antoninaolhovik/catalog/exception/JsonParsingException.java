package com.antoninaolhovik.catalog.exception;

public class JsonParsingException extends FileParsingException {

    public JsonParsingException(String fileName, Throwable cause) {
        super(fileName, cause.getMessage(), cause);
    }
}

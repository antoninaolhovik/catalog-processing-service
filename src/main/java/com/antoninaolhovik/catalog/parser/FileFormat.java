package com.antoninaolhovik.catalog.parser;

public enum FileFormat {
    JSON("json"),
    CSV("csv");

    private final String extension;

    FileFormat(String extension) {
        this.extension = extension;
    }

    public String extension() {
        return extension;
    }

    public boolean matches(String extension) {
        return this.extension.equalsIgnoreCase(extension);
    }
}

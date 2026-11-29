package com.antoninaolhovik.catalog.parser;

import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Reads partnerId and exportDate from a file name such as products_PARTNER-A_2026-03-23.csv.
 */
@Component
public class FileNameParser {

    private static final Pattern FILE_NAME_PATTERN = Pattern.compile(
            "^products_(?<partnerId>[A-Za-z0-9-]+)_(?<date>\\d{4}-\\d{2}-\\d{2})\\.csv$",
            Pattern.CASE_INSENSITIVE);

    public FileNameMetadata parse(String fileName) {
        Matcher matcher = FILE_NAME_PATTERN.matcher(fileName);
        if (!matcher.matches()) {
            throw new IllegalArgumentException(
                    "File name '%s' does not match products_{partnerId}_{yyyy-MM-dd}.csv".formatted(fileName));
        }
        try {
            LocalDate exportDate = LocalDate.parse(matcher.group("date"));
            return new FileNameMetadata(matcher.group("partnerId"), exportDate);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(
                    "File name '%s' has an invalid date".formatted(fileName), e);
        }
    }
}

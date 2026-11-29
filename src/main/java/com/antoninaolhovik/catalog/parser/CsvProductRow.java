package com.antoninaolhovik.catalog.parser;

import com.antoninaolhovik.catalog.model.ProductState;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * The CSV row, mapped by header name. CSV has one Category cell,
 * which CsvFileParser wraps into a list.
 */
public record CsvProductRow(
        @JsonProperty("Name") String name,
        @JsonProperty("SKU") String sku,
        @JsonProperty("Price") BigDecimal price,
        @JsonProperty("Special Price") BigDecimal specialPrice,
        @JsonProperty("Special From") LocalDate specialFrom,
        @JsonProperty("Special To") LocalDate specialTo,
        @JsonProperty("State") ProductState state,
        @JsonProperty("Brand") String brand,
        @JsonProperty("Category") String category,
        @JsonProperty("Image URL") String imageUrl) {
}

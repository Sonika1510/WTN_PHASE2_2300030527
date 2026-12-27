package edu.capstone.productservice;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum ProductCategory {
    RICE,
    WHEAT,
    PULSES,
    VEGETABLES,
    FRUITS,
    SPICES;

    @JsonCreator
    public static ProductCategory parse(String value) {
        return ProductCategory.valueOf(value.trim().toUpperCase(java.util.Locale.ROOT));
    }

    @JsonValue
    public String label() {
        var lower = name().toLowerCase(java.util.Locale.ROOT);
        return lower.substring(0, 1).toUpperCase(java.util.Locale.ROOT) + lower.substring(1);
    }
}

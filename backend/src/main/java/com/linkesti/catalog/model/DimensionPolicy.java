package com.linkesti.catalog.model;

public enum DimensionPolicy {
    REQUIRED, OPTIONAL, FORBIDDEN;

    void validate(Object value, String dimension) {
        if (this == REQUIRED && value == null) {
            throw new IllegalArgumentException(dimension + " is required for this category");
        }
        if (this == FORBIDDEN && value != null) {
            throw new IllegalArgumentException(dimension + " is not applicable to this category");
        }
    }
}

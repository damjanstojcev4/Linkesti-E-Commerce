package com.linkesti.catalog.service;

import com.linkesti.shared.model.BaseEntity;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;

final class CatalogChecks {
    private CatalogChecks() {}

    static <T> T required(T value, String field) {
        if (value == null) throw new IllegalArgumentException(field + " is required");
        return value;
    }

    static <T> T found(Optional<T> value, String type) {
        return value.orElseThrow(() -> new NoSuchElementException(type + " not found"));
    }

    static UUID idOf(BaseEntity entity) {
        return entity == null ? null : entity.getId();
    }
}

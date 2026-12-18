package com.linkesti.shared.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;

public final class DomainValues {
    private DomainValues() {}

    public static String requiredText(String value, int maxLength, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " is required");
        }
        String normalized = value.strip();
        if (normalized.length() > maxLength) {
            throw new IllegalArgumentException(field + " exceeds " + maxLength + " characters");
        }
        return normalized;
    }

    public static String optionalText(String value, int maxLength, String field) {
        return value == null || value.isBlank() ? null : requiredText(value, maxLength, field);
    }

    public static String code(String value, int maxLength, String field) {
        String normalized = requiredText(value, maxLength, field).toUpperCase(Locale.ROOT);
        if (!normalized.matches("[A-Z0-9][A-Z0-9._/-]*") || normalized.length() > maxLength) {
            throw new IllegalArgumentException(field + " contains invalid characters");
        }
        return normalized;
    }

    public static BigDecimal mkd(BigDecimal value) {
        if (value == null || value.signum() < 0) {
            throw new IllegalArgumentException("Price must be non-negative");
        }
        BigDecimal normalized;
        try {
            normalized = value.setScale(2, RoundingMode.UNNECESSARY);
        } catch (ArithmeticException ex) {
            throw new IllegalArgumentException("Price has more than two decimal places", ex);
        }
        if (normalized.precision() > 14) {
            throw new IllegalArgumentException("Price exceeds supported precision");
        }
        return normalized;
    }
}

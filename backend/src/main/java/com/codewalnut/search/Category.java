package com.codewalnut.search;

public enum Category {
    TOOLS,
    OFFICE,
    ELECTRONICS;

    public static Category parseOptional(String raw) {
        if (raw == null) {
            return null;
        }
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        for (Category value : values()) {
            if (value.name().equals(trimmed)) {
                return value;
            }
        }
        throw new IllegalArgumentException("Invalid category: " + trimmed);
    }
}

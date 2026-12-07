package com.todo.model;

public enum Priority {
    LOW,
    MEDIUM,
    HIGH;

    public static Priority fromString(String value) {
        if (value == null || value.isBlank()) {
            return MEDIUM;
        }
        return switch (value.trim().toUpperCase()) {
            case "1", "L", "LOW" -> LOW;
            case "2", "M", "MED", "MEDIUM" -> MEDIUM;
            case "3", "H", "HIGH" -> HIGH;
            default -> throw new IllegalArgumentException("Invalid priority: " + value + " (use LOW, MEDIUM, or HIGH)");
        };
    }
}

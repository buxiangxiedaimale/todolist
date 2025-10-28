package com.todo.models;

public enum Priority {
    HIGH("高", "#FF5252"),
    MEDIUM("中", "#FFC107"),
    LOW("低", "#4CAF50");

    private final String displayName;
    private final String color;

    Priority(String displayName, String color) {
        this.displayName = displayName;
        this.color = color;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getColor() {
        return color;
    }

    @Override
    public String toString() {
        return displayName;
    }
}


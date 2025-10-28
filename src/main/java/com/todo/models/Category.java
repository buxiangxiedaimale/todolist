package com.todo.models;

import javafx.beans.property.*;

public class Category {
    private final IntegerProperty id;
    private final StringProperty name;
    private final StringProperty color;

    public Category(int id, String name, String color) {
        this.id = new SimpleIntegerProperty(id);
        this.name = new SimpleStringProperty(name);
        this.color = new SimpleStringProperty(color);
    }

    // ID
    public int getId() { return id.get(); }
    public void setId(int id) { this.id.set(id); }
    public IntegerProperty idProperty() { return id; }

    // Name
    public String getName() { return name.get(); }
    public void setName(String name) { this.name.set(name); }
    public StringProperty nameProperty() { return name; }

    // Color
    public String getColor() { return color.get(); }
    public void setColor(String color) { this.color.set(color); }
    public StringProperty colorProperty() { return color; }

    @Override
    public String toString() {
        return name.get();
    }
}


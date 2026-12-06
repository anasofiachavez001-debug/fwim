package com.fwim.model;

import java.time.LocalDate;

public class FoodItem {
    private int id;
    private String name;
    private String category;
    private int quantity;
    private LocalDate expirationDate;
    private String notes;

    // Constructor for creating a new item (before SQLite assigns an ID)
    public FoodItem(String name, String category, int quantity, LocalDate expirationDate, String notes) {
        this.name = name;
        this.category = category;
        this.quantity = quantity;
        this.expirationDate = expirationDate;
        this.notes = notes == null ? "" : notes;
    }

    // Constructor for loading an existing item from SQLite
    public FoodItem(int id, String name, String category, int quantity, LocalDate expirationDate, String notes) {
        this(name, category, quantity, expirationDate, notes);
        this.id = id;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public LocalDate getExpirationDate() { return expirationDate; }
    public void setExpirationDate(LocalDate expirationDate) { this.expirationDate = expirationDate; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes == null ? "" : notes; }

    public int getExpirationYear() {
        return expirationDate.getYear();
    }

    @Override
    public String toString() {
        return name + " (Qty: " + quantity + ") - Exp: " + expirationDate;
    }
}

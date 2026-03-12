package model;

import java.io.Serializable;

/**
 * Product.java
 * 
 * Represents a grocery product in inventory.
 * Now includes both costPrice (purchase price) and sellingPrice
 * for profit/loss calculation.
 * 
 * Implements Serializable so products can be saved to disk.
 */
public class Product implements Serializable {

    private static final long serialVersionUID = 1L;

    // ---- Fields ----
    private String id;            // Unique product identifier
    private String name;          // Product display name
    private double costPrice;     // Price at which shop bought the product
    private double sellingPrice;  // Price at which shop sells the product
    private int quantity;         // Stock quantity available

    // ---- Constructor ----

    /**
     * Creates a new Product with all details.
     *
     * @param id           unique product ID
     * @param name         product name
     * @param costPrice    buying/cost price
     * @param sellingPrice selling price to customer
     * @param quantity     stock quantity
     */
    public Product(String id, String name, double costPrice, double sellingPrice, int quantity) {
        this.id = id;
        this.name = name;
        this.costPrice = costPrice;
        this.sellingPrice = sellingPrice;
        this.quantity = quantity;
    }

    // ---- Getters ----

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getCostPrice() {
        return costPrice;
    }

    public double getSellingPrice() {
        return sellingPrice;
    }

    public int getQuantity() {
        return quantity;
    }

    /**
     * Returns the total stock value at selling price.
     */
    public double getStockValue() {
        return sellingPrice * quantity;
    }

    // ---- Setters ----

    public void setId(String id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setCostPrice(double costPrice) {
        this.costPrice = costPrice;
    }

    public void setSellingPrice(double sellingPrice) {
        this.sellingPrice = sellingPrice;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    /**
     * Reduces stock quantity when a sale is made.
     *
     * @param qty number of units sold
     */
    public void reduceStock(int qty) {
        this.quantity -= qty;
        if (this.quantity < 0) this.quantity = 0;
    }

    @Override
    public String toString() {
        return id + " - " + name;
    }
}

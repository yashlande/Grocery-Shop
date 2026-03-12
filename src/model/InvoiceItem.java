package model;

import java.io.Serializable;

/**
 * InvoiceItem.java
 * 
 * Represents a single line item on an invoice.
 * Stores a snapshot of the product details at the time of sale,
 * so the invoice remains accurate even if the product is later
 * updated or deleted from inventory.
 */
public class InvoiceItem implements Serializable {

    private static final long serialVersionUID = 1L;

    // ---- Fields ----
    private String productId;      // ID of the product sold
    private String productName;    // Name of the product (snapshot)
    private double costPrice;      // Cost price at time of sale
    private double sellingPrice;   // Selling price at time of sale
    private int quantity;          // Number of units sold
    private double total;          // sellingPrice * quantity
    private double profit;         // (sellingPrice - costPrice) * quantity

    // ---- Constructor ----

    /**
     * Creates a new InvoiceItem. Automatically calculates total and profit.
     *
     * @param productId    product identifier
     * @param productName  product name snapshot
     * @param costPrice    buying price per unit
     * @param sellingPrice selling price per unit
     * @param quantity     number of units sold
     */
    public InvoiceItem(String productId, String productName,
                       double costPrice, double sellingPrice, int quantity) {
        this.productId = productId;
        this.productName = productName;
        this.costPrice = costPrice;
        this.sellingPrice = sellingPrice;
        this.quantity = quantity;
        this.total = sellingPrice * quantity;                    // Revenue from this item
        this.profit = (sellingPrice - costPrice) * quantity;     // Profit from this item
    }

    // ---- Getters ----

    public String getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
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

    public double getTotal() {
        return total;
    }

    public double getProfit() {
        return profit;
    }

    /**
     * Returns the total cost for this item (costPrice * quantity).
     */
    public double getTotalCost() {
        return costPrice * quantity;
    }
}

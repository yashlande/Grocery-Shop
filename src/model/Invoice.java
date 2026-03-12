package model;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Invoice.java
 * 
 * Represents a complete sales invoice/bill.
 * Contains customer info, all items sold, totals,
 * and the date/time of the transaction.
 * 
 * Implements Serializable for saving to disk.
 */
public class Invoice implements Serializable {

    private static final long serialVersionUID = 1L;

    // ---- Fields ----
    private int invoiceId;                     // Unique invoice number
    private Date date;                         // Date and time of sale
    private Customer customer;                 // Customer details
    private List<InvoiceItem> items;           // List of items sold
    private double grandTotal;                 // Total revenue (sum of item totals)
    private double totalProfit;                // Total profit from this invoice

    // ---- Constructor ----

    /**
     * Creates a new Invoice with the given details.
     * Grand total and profit are calculated from the items list.
     *
     * @param invoiceId unique invoice number
     * @param customer  customer details
     * @param items     list of items sold
     */
    public Invoice(int invoiceId, Customer customer, List<InvoiceItem> items) {
        this.invoiceId = invoiceId;
        this.date = new Date(); // current date and time
        this.customer = customer;
        this.items = new ArrayList<>(items); // defensive copy

        // Calculate totals from items
        this.grandTotal = 0;
        this.totalProfit = 0;
        for (InvoiceItem item : this.items) {
            this.grandTotal += item.getTotal();
            this.totalProfit += item.getProfit();
        }
    }

    // ---- Getters ----

    public int getInvoiceId() {
        return invoiceId;
    }

    public Date getDate() {
        return date;
    }

    /**
     * Returns the date formatted as "dd-MM-yyyy HH:mm".
     */
    public String getFormattedDate() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy HH:mm");
        return sdf.format(date);
    }

    public Customer getCustomer() {
        return customer;
    }

    public List<InvoiceItem> getItems() {
        return items;
    }

    public double getGrandTotal() {
        return grandTotal;
    }

    public double getTotalProfit() {
        return totalProfit;
    }

    /**
     * Returns the total cost for this invoice (sum of costPrice * qty for each item).
     */
    public double getTotalCost() {
        double cost = 0;
        for (InvoiceItem item : items) {
            cost += item.getTotalCost();
        }
        return cost;
    }

    /**
     * Returns the number of items in this invoice.
     */
    public int getItemCount() {
        return items.size();
    }
}

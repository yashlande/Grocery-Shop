package manager;

import model.Invoice;
import model.InvoiceItem;

import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * InvoiceManager.java
 * 
 * Handles saving, loading, and querying invoices.
 * Invoices are persisted to "data/invoices.dat" using
 * Java Serialization so records survive app restarts.
 * 
 * Also provides methods for Profit & Loss calculations:
 *   - Total revenue, total cost, total profit
 *   - Product-wise breakdown of sales and profit
 */
public class InvoiceManager {

    // ---- Data Store ----
    private final List<Invoice> invoiceList;

    // ---- File path for persistence ----
    private static final String DATA_DIR = "data";
    private static final String DATA_FILE = DATA_DIR + File.separator + "invoices.dat";

    // ---- Counter for auto-incrementing invoice IDs ----
    private int nextInvoiceId;

    // ---- Constructor ----
    public InvoiceManager() {
        invoiceList = new ArrayList<>();
        nextInvoiceId = 1;
        loadFromFile(); // Load saved invoices on startup
    }

    // ============================================================
    //                    INVOICE OPERATIONS
    // ============================================================

    /**
     * Saves a new invoice and persists it to disk.
     * Returns the saved invoice with its auto-generated ID.
     *
     * @param invoice the invoice to save
     * @return the saved invoice
     */
    public Invoice saveInvoice(Invoice invoice) {
        invoiceList.add(invoice);
        saveToFile();
        return invoice;
    }

    /**
     * Returns the next available invoice ID and increments the counter.
     *
     * @return next invoice ID
     */
    public int getNextInvoiceId() {
        return nextInvoiceId++;
    }

    /**
     * Returns all saved invoices.
     */
    public List<Invoice> getAllInvoices() {
        return invoiceList;
    }

    /**
     * Returns the total number of invoices.
     */
    public int getInvoiceCount() {
        return invoiceList.size();
    }

    // ============================================================
    //              PROFIT & LOSS CALCULATIONS
    // ============================================================

    /**
     * Returns the total revenue across all invoices.
     * Revenue = sum of (sellingPrice * quantity) for all items.
     */
    public double getTotalRevenue() {
        double revenue = 0;
        for (Invoice inv : invoiceList) {
            revenue += inv.getGrandTotal();
        }
        return revenue;
    }

    /**
     * Returns the total cost across all invoices.
     * Cost = sum of (costPrice * quantity) for all items.
     */
    public double getTotalCost() {
        double cost = 0;
        for (Invoice inv : invoiceList) {
            cost += inv.getTotalCost();
        }
        return cost;
    }

    /**
     * Returns the total profit across all invoices.
     * Profit = Total Revenue - Total Cost.
     */
    public double getTotalProfit() {
        return getTotalRevenue() - getTotalCost();
    }

    /**
     * Returns a product-wise breakdown of sales for P&L reporting.
     * Map key = "ProductID|ProductName", value = {qtySold, revenue, cost, profit}
     */
    public Map<String, double[]> getProductWiseBreakdown() {
        // Key: "ID|Name"  Value: [qtySold, revenue, cost, profit]
        Map<String, double[]> breakdown = new HashMap<>();

        for (Invoice inv : invoiceList) {
            for (InvoiceItem item : inv.getItems()) {
                String key = item.getProductId() + "|" + item.getProductName();
                double[] values = breakdown.getOrDefault(key, new double[4]);
                values[0] += item.getQuantity();        // Qty Sold
                values[1] += item.getTotal();            // Revenue
                values[2] += item.getTotalCost();        // Cost
                values[3] += item.getProfit();           // Profit
                breakdown.put(key, values);
            }
        }

        return breakdown;
    }

    // ============================================================
    //                   FILE PERSISTENCE
    // ============================================================

    /**
     * Saves the invoice list to disk using Java Serialization.
     */
    private void saveToFile() {
        try {
            File dir = new File(DATA_DIR);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            ObjectOutputStream oos = new ObjectOutputStream(
                    new FileOutputStream(DATA_FILE));
            oos.writeObject(invoiceList);
            oos.writeInt(nextInvoiceId); // Save the counter too
            oos.close();
        } catch (IOException e) {
            System.err.println("Error saving invoices: " + e.getMessage());
        }
    }

    /**
     * Loads the invoice list from disk.
     * If the file doesn't exist, starts with an empty list.
     */
    @SuppressWarnings("unchecked")
    private void loadFromFile() {
        File file = new File(DATA_FILE);
        if (!file.exists()) {
            return; // No saved data
        }

        try {
            ObjectInputStream ois = new ObjectInputStream(
                    new FileInputStream(DATA_FILE));
            List<Invoice> loaded = (List<Invoice>) ois.readObject();
            nextInvoiceId = ois.readInt(); // Restore the counter
            ois.close();
            invoiceList.addAll(loaded);
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Error loading invoices: " + e.getMessage());
        }
    }
}

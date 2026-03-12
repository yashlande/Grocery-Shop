package manager;

import model.Product;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * ProductManager.java
 * 
 * Handles all business logic for managing products (inventory):
 *   - Add, update, delete products
 *   - Save/load products to/from disk using Java Serialization
 *   - Find products by ID
 * 
 * Products are stored in an ArrayList and persisted to
 * "data/products.dat" so inventory survives app restarts.
 */
public class ProductManager {

    // ---- Data Store ----
    private final List<Product> productList;

    // ---- File path for persistence ----
    private static final String DATA_DIR = "data";
    private static final String DATA_FILE = DATA_DIR + File.separator + "products.dat";

    // ---- Constructor ----
    public ProductManager() {
        productList = new ArrayList<>();
        loadFromFile(); // Load saved products on startup
    }

    // ============================================================
    //                    CRUD OPERATIONS
    // ============================================================

    /**
     * Adds a new product. Returns false if a product with
     * the same ID already exists.
     *
     * @param product the product to add
     * @return true if added successfully, false if duplicate ID
     */
    public boolean addProduct(Product product) {
        for (Product p : productList) {
            if (p.getId().equalsIgnoreCase(product.getId())) {
                return false; // duplicate ID
            }
        }
        productList.add(product);
        saveToFile(); // persist after change
        return true;
    }

    /**
     * Updates the product at the given index.
     *
     * @param index        position in the list (0-based)
     * @param name         new name
     * @param costPrice    new cost price
     * @param sellingPrice new selling price
     * @param quantity     new stock quantity
     */
    public void updateProduct(int index, String name, double costPrice,
                              double sellingPrice, int quantity) {
        if (index >= 0 && index < productList.size()) {
            Product p = productList.get(index);
            p.setName(name);
            p.setCostPrice(costPrice);
            p.setSellingPrice(sellingPrice);
            p.setQuantity(quantity);
            saveToFile(); // persist after change
        }
    }

    /**
     * Deletes the product at the given index.
     *
     * @param index position in the list (0-based)
     */
    public void deleteProduct(int index) {
        if (index >= 0 && index < productList.size()) {
            productList.remove(index);
            saveToFile(); // persist after change
        }
    }

    // ============================================================
    //                    QUERY METHODS
    // ============================================================

    /**
     * Returns the full list of products.
     */
    public List<Product> getProducts() {
        return productList;
    }

    /**
     * Finds a product by its ID. Returns null if not found.
     *
     * @param id product ID to search for
     * @return the matching product, or null
     */
    public Product findById(String id) {
        for (Product p : productList) {
            if (p.getId().equalsIgnoreCase(id)) {
                return p;
            }
        }
        return null;
    }

    /**
     * Returns the number of products in inventory.
     */
    public int getProductCount() {
        return productList.size();
    }

    /**
     * Saves products after a sale (stock reduction).
     * Called by BillingPanel after an invoice is generated.
     */
    public void saveAfterSale() {
        saveToFile();
    }

    // ============================================================
    //                   FILE PERSISTENCE
    // ============================================================

    /**
     * Saves the product list to disk using Java Serialization.
     * Creates the data directory if it doesn't exist.
     */
    @SuppressWarnings("unchecked")
    private void saveToFile() {
        try {
            // Create data directory if needed
            File dir = new File(DATA_DIR);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            // Write the ArrayList to file
            ObjectOutputStream oos = new ObjectOutputStream(
                    new FileOutputStream(DATA_FILE));
            oos.writeObject(productList);
            oos.close();
        } catch (IOException e) {
            System.err.println("Error saving products: " + e.getMessage());
        }
    }

    /**
     * Loads the product list from disk.
     * If the file doesn't exist, starts with an empty list.
     */
    @SuppressWarnings("unchecked")
    private void loadFromFile() {
        File file = new File(DATA_FILE);
        if (!file.exists()) {
            return; // No saved data, start fresh
        }

        try {
            ObjectInputStream ois = new ObjectInputStream(
                    new FileInputStream(DATA_FILE));
            List<Product> loaded = (List<Product>) ois.readObject();
            ois.close();
            productList.addAll(loaded);
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Error loading products: " + e.getMessage());
        }
    }
}

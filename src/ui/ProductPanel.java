package ui;

import manager.ProductManager;
import model.Product;
import util.ThemeConstants;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * ProductPanel.java
 * 
 * The "Inventory" tab of the application.
 * Allows the shop owner to manage the product catalog:
 *   - Add new products (with cost price and selling price)
 *   - Update existing products
 *   - Delete products
 *   - View all products in a table
 * 
 * Products are saved to disk automatically after every change.
 */
public class ProductPanel extends JPanel {

    // ---- Input Fields ----
    private JTextField txtId, txtName, txtCostPrice, txtSellingPrice, txtQuantity;

    // ---- Table ----
    private JTable productTable;
    private DefaultTableModel tableModel;

    // ---- Manager ----
    private final ProductManager productManager;

    // ---- Constructor ----

    /**
     * Builds the inventory management panel.
     *
     * @param productManager shared product manager instance
     */
    public ProductPanel(ProductManager productManager) {
        this.productManager = productManager;
        setLayout(new BorderLayout(10, 10));
        setBackground(ThemeConstants.BG_DARK);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        buildUI();
        refreshTable();
    }

    // ---- Build UI ----

    private void buildUI() {
        add(createInputPanel(), BorderLayout.WEST);
        add(createTablePanel(), BorderLayout.CENTER);
    }

    // ---- Input Panel (Left) ----

    private JPanel createInputPanel() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(ThemeConstants.BG_DARK);
        wrapper.setPreferredSize(new Dimension(310, 0));

        JPanel card = ThemeConstants.createCardPanel();

        // Section header
        card.add(ThemeConstants.createSectionHeader("Product Details", ThemeConstants.ACCENT_BLUE));
        card.add(Box.createVerticalStrut(15));

        // Create input fields
        txtId           = ThemeConstants.createStyledTextField();
        txtName         = ThemeConstants.createStyledTextField();
        txtCostPrice    = ThemeConstants.createStyledTextField();
        txtSellingPrice = ThemeConstants.createStyledTextField();
        txtQuantity     = ThemeConstants.createStyledTextField();

        card.add(ThemeConstants.createFieldGroup("Product ID", txtId));
        card.add(Box.createVerticalStrut(8));
        card.add(ThemeConstants.createFieldGroup("Product Name", txtName));
        card.add(Box.createVerticalStrut(8));
        card.add(ThemeConstants.createFieldGroup("Cost Price", txtCostPrice));
        card.add(Box.createVerticalStrut(8));
        card.add(ThemeConstants.createFieldGroup("Selling Price", txtSellingPrice));
        card.add(Box.createVerticalStrut(8));
        card.add(ThemeConstants.createFieldGroup("Stock Quantity", txtQuantity));
        card.add(Box.createVerticalStrut(18));

        // Buttons
        JPanel btnPanel = new JPanel(new GridLayout(2, 2, 8, 8));
        btnPanel.setBackground(ThemeConstants.BG_PANEL);
        btnPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));

        JButton btnAdd    = ThemeConstants.createStyledButton("Add Product",    ThemeConstants.ACCENT_GREEN);
        JButton btnUpdate = ThemeConstants.createStyledButton("Update Product", ThemeConstants.ACCENT_BLUE);
        JButton btnDelete = ThemeConstants.createStyledButton("Delete Product", ThemeConstants.ACCENT_RED);
        JButton btnClear  = ThemeConstants.createStyledButton("Clear Fields",   ThemeConstants.ACCENT_ORANGE);

        btnAdd.addActionListener(e -> addProduct());
        btnUpdate.addActionListener(e -> updateProduct());
        btnDelete.addActionListener(e -> deleteProduct());
        btnClear.addActionListener(e -> clearFields());

        btnPanel.add(btnAdd);
        btnPanel.add(btnUpdate);
        btnPanel.add(btnDelete);
        btnPanel.add(btnClear);

        card.add(btnPanel);

        wrapper.add(card, BorderLayout.NORTH);
        return wrapper;
    }

    // ---- Table Panel (Right) ----

    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(ThemeConstants.BG_DARK);

        // Table title
        JLabel title = ThemeConstants.createSectionHeader(
                "  Product Inventory", ThemeConstants.ACCENT_BLUE);
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        panel.add(title, BorderLayout.NORTH);

        // Column names
        String[] columns = {"ID", "Name", "Cost Price", "Selling Price", "Stock", "Stock Value"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Read-only; use buttons to edit
            }
        };

        productTable = new JTable(tableModel);
        ThemeConstants.styleTable(productTable, ThemeConstants.ACCENT_BLUE);

        // Row click -> populate fields
        productTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) populateFields();
        });

        panel.add(ThemeConstants.createStyledScrollPane(productTable), BorderLayout.CENTER);

        // Footer hint
        JLabel hint = new JLabel("  Click a row to select it for editing");
        hint.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        hint.setForeground(ThemeConstants.TEXT_SECONDARY);
        hint.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        panel.add(hint, BorderLayout.SOUTH);

        return panel;
    }

    // ============================================================
    //                    ACTION HANDLERS
    // ============================================================

    /**
     * Validates input and adds a new product to inventory.
     */
    private void addProduct() {
        if (!validateFields()) return;

        String id   = txtId.getText().trim();
        String name = txtName.getText().trim();
        double costPrice, sellingPrice;
        int quantity;

        try {
            costPrice    = Double.parseDouble(txtCostPrice.getText().trim());
            sellingPrice = Double.parseDouble(txtSellingPrice.getText().trim());
            quantity     = Integer.parseInt(txtQuantity.getText().trim());
        } catch (NumberFormatException ex) {
            showError("Cost Price and Selling Price must be valid numbers.\nQuantity must be a whole number.");
            return;
        }

        if (costPrice <= 0 || sellingPrice <= 0 || quantity <= 0) {
            showError("All numeric values must be greater than zero.");
            return;
        }

        Product product = new Product(id, name, costPrice, sellingPrice, quantity);
        if (!productManager.addProduct(product)) {
            showError("Product ID \"" + id + "\" already exists!");
            return;
        }

        refreshTable();
        clearFields();
        showSuccess("Product \"" + name + "\" added successfully!");
    }

    /**
     * Updates the selected product with new values.
     */
    private void updateProduct() {
        int row = productTable.getSelectedRow();
        if (row == -1) {
            showError("Please select a product from the table to update.");
            return;
        }
        if (!validateFields()) return;

        String name = txtName.getText().trim();
        double costPrice, sellingPrice;
        int quantity;

        try {
            costPrice    = Double.parseDouble(txtCostPrice.getText().trim());
            sellingPrice = Double.parseDouble(txtSellingPrice.getText().trim());
            quantity     = Integer.parseInt(txtQuantity.getText().trim());
        } catch (NumberFormatException ex) {
            showError("Cost Price and Selling Price must be valid numbers.\nQuantity must be a whole number.");
            return;
        }

        if (costPrice <= 0 || sellingPrice <= 0 || quantity <= 0) {
            showError("All numeric values must be greater than zero.");
            return;
        }

        productManager.updateProduct(row, name, costPrice, sellingPrice, quantity);
        refreshTable();
        clearFields();
        showSuccess("Product updated successfully!");
    }

    /**
     * Deletes the selected product after confirmation.
     */
    private void deleteProduct() {
        int row = productTable.getSelectedRow();
        if (row == -1) {
            showError("Please select a product from the table to delete.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete this product?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            productManager.deleteProduct(row);
            refreshTable();
            clearFields();
            showSuccess("Product deleted successfully!");
        }
    }

    /**
     * Clears all input fields and table selection.
     */
    private void clearFields() {
        txtId.setText("");
        txtName.setText("");
        txtCostPrice.setText("");
        txtSellingPrice.setText("");
        txtQuantity.setText("");
        productTable.clearSelection();
        txtId.requestFocus();
    }

    // ============================================================
    //                    UTILITY METHODS
    // ============================================================

    /**
     * Refreshes the table from the ProductManager's data.
     * Called externally when tabs change.
     */
    public void refreshTable() {
        tableModel.setRowCount(0);
        for (Product p : productManager.getProducts()) {
            tableModel.addRow(new Object[]{
                    p.getId(),
                    p.getName(),
                    String.format("%.2f", p.getCostPrice()),
                    String.format("%.2f", p.getSellingPrice()),
                    p.getQuantity(),
                    String.format("%.2f", p.getStockValue())
            });
        }
    }

    /**
     * Populates input fields from the selected table row.
     */
    private void populateFields() {
        int row = productTable.getSelectedRow();
        if (row >= 0) {
            txtId.setText(tableModel.getValueAt(row, 0).toString());
            txtName.setText(tableModel.getValueAt(row, 1).toString());
            txtCostPrice.setText(tableModel.getValueAt(row, 2).toString());
            txtSellingPrice.setText(tableModel.getValueAt(row, 3).toString());
            txtQuantity.setText(tableModel.getValueAt(row, 4).toString());
        }
    }

    /**
     * Validates that no fields are empty.
     */
    private boolean validateFields() {
        if (txtId.getText().trim().isEmpty()
                || txtName.getText().trim().isEmpty()
                || txtCostPrice.getText().trim().isEmpty()
                || txtSellingPrice.getText().trim().isEmpty()
                || txtQuantity.getText().trim().isEmpty()) {
            showError("All fields are required. Please fill in every field.");
            return false;
        }
        return true;
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void showSuccess(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Success", JOptionPane.INFORMATION_MESSAGE);
    }
}

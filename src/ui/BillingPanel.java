package ui;

import manager.InvoiceManager;
import manager.ProductManager;
import model.*;
import util.ThemeConstants;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * BillingPanel.java
 * 
 * The "Billing" tab of the application.
 * This is where the shop owner sells products to customers:
 * 
 * Workflow:
 * 1. Enter customer name and phone
 * 2. Select a product from the dropdown
 * 3. Enter quantity to sell
 * 4. Click "Add to Cart" (repeatable)
 * 5. Click "Generate Invoice" to finalize
 * 6. Invoice is saved, stock is reduced, receipt is shown
 */
public class BillingPanel extends JPanel {

    // ---- Customer Fields ----
    private JTextField txtCustName, txtCustPhone;

    // ---- Product Selection ----
    private JComboBox<String> cmbProducts;
    private JTextField txtSellQty;

    // ---- Cart ----
    private JTable cartTable;
    private DefaultTableModel cartModel;
    private final List<InvoiceItem> cartItems;

    // ---- Grand Total Label ----
    private JLabel lblGrandTotal;

    // ---- Managers ----
    private final ProductManager productManager;
    private final InvoiceManager invoiceManager;

    // ---- Constructor ----

    public BillingPanel(ProductManager productManager, InvoiceManager invoiceManager) {
        this.productManager = productManager;
        this.invoiceManager = invoiceManager;
        this.cartItems = new ArrayList<>();

        setLayout(new BorderLayout(10, 10));
        setBackground(ThemeConstants.BG_DARK);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        buildUI();
    }

    // ---- Build UI ----

    private void buildUI() {
        add(createLeftPanel(), BorderLayout.WEST);
        add(createCartPanel(), BorderLayout.CENTER);
    }

    // ================================================================
    // LEFT PANEL: Customer + Product Selection
    // ================================================================

    private JPanel createLeftPanel() {
        JPanel wrapper = new JPanel(new BorderLayout(0, 10));
        wrapper.setBackground(ThemeConstants.BG_DARK);
        wrapper.setPreferredSize(new Dimension(310, 0));

        // ---- Customer Details Card ----
        JPanel custCard = ThemeConstants.createCardPanel();
        custCard.add(ThemeConstants.createSectionHeader("Customer Details", ThemeConstants.ACCENT_GREEN));
        custCard.add(Box.createVerticalStrut(12));

        txtCustName = ThemeConstants.createStyledTextField();
        txtCustPhone = ThemeConstants.createStyledTextField();

        custCard.add(ThemeConstants.createFieldGroup("Customer Name *", txtCustName));
        custCard.add(Box.createVerticalStrut(8));
        custCard.add(ThemeConstants.createFieldGroup("Phone Number *", txtCustPhone));

        // ---- Product Selection Card ----
        JPanel prodCard = ThemeConstants.createCardPanel();
        prodCard.add(ThemeConstants.createSectionHeader("Add Product to Cart", ThemeConstants.ACCENT_CYAN));
        prodCard.add(Box.createVerticalStrut(12));

        // Product dropdown
        cmbProducts = new JComboBox<>();
        cmbProducts.setUI(new javax.swing.plaf.basic.BasicComboBoxUI()); // Force custom drawing to respect dark theme
        cmbProducts.setFont(ThemeConstants.FONT_INPUT);
        cmbProducts.setBackground(ThemeConstants.BG_INPUT);
        cmbProducts.setForeground(Color.BLACK);  // The closed-state selected text color
        cmbProducts.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        cmbProducts.setAlignmentX(Component.LEFT_ALIGNMENT);

        // The closed-state display is an internal editor component (JTextField).
        // We must style it directly, otherwise it inherits the system's white background.
        Component editorComp = cmbProducts.getEditor().getEditorComponent();
        if (editorComp instanceof JTextField) {
            JTextField editorField = (JTextField) editorComp;
            editorField.setBackground(ThemeConstants.BG_INPUT);
            editorField.setForeground(Color.BLACK);
            editorField.setFont(ThemeConstants.FONT_INPUT);
            editorField.setOpaque(true);
        }

        // Custom renderer for the dropdown menu items
        cmbProducts.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected,
                    boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected,
                        cellHasFocus);
                label.setOpaque(true); // Force background drawing!
                if (isSelected) {
                    label.setBackground(ThemeConstants.ACCENT_CYAN.darker());
                    label.setForeground(Color.BLACK);
                } else {
                    label.setBackground(ThemeConstants.BG_INPUT);
                    label.setForeground(ThemeConstants.TEXT_PRIMARY);
                }
                label.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10)); // Add some padding
                return label;
            }
        });

        JPanel cmbGroup = new JPanel();
        cmbGroup.setLayout(new BoxLayout(cmbGroup, BoxLayout.Y_AXIS));
        cmbGroup.setBackground(ThemeConstants.BG_PANEL);
        cmbGroup.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel lblProd = new JLabel("Select Product");
        lblProd.setFont(ThemeConstants.FONT_LABEL);
        lblProd.setForeground(ThemeConstants.TEXT_SECONDARY);
        lblProd.setAlignmentX(Component.LEFT_ALIGNMENT);
        cmbGroup.add(lblProd);
        cmbGroup.add(Box.createVerticalStrut(4));
        cmbGroup.add(cmbProducts);

        prodCard.add(cmbGroup);
        prodCard.add(Box.createVerticalStrut(8));

        txtSellQty = ThemeConstants.createStyledTextField();
        prodCard.add(ThemeConstants.createFieldGroup("Quantity", txtSellQty));
        prodCard.add(Box.createVerticalStrut(14));

        // Buttons
        JPanel btnPanel = new JPanel(new GridLayout(1, 2, 8, 8));
        btnPanel.setBackground(ThemeConstants.BG_PANEL);
        btnPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

        JButton btnAddCart = ThemeConstants.createStyledButton("Add to Cart", ThemeConstants.ACCENT_CYAN);
        JButton btnRemove = ThemeConstants.createStyledButton("Remove Item", ThemeConstants.ACCENT_RED);

        btnAddCart.addActionListener(e -> addToCart());
        btnRemove.addActionListener(e -> removeFromCart());

        btnPanel.add(btnAddCart);
        btnPanel.add(btnRemove);
        prodCard.add(btnPanel);

        // Assemble left panel
        wrapper.add(custCard, BorderLayout.NORTH);
        wrapper.add(prodCard, BorderLayout.CENTER);

        return wrapper;
    }

    // ================================================================
    // RIGHT PANEL: Cart Table + Invoice Button
    // ================================================================

    private JPanel createCartPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(ThemeConstants.BG_DARK);

        // Title
        JLabel title = ThemeConstants.createSectionHeader(
                "  Shopping Cart", ThemeConstants.ACCENT_GREEN);
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 5, 0));
        panel.add(title, BorderLayout.NORTH);

        // Cart table
        String[] columns = { "Product ID", "Product Name", "Price", "Qty", "Total" };
        cartModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        cartTable = new JTable(cartModel);
        ThemeConstants.styleTable(cartTable, ThemeConstants.ACCENT_GREEN);
        panel.add(ThemeConstants.createStyledScrollPane(cartTable), BorderLayout.CENTER);

        // Bottom: Grand total + Generate Invoice
        JPanel bottomPanel = new JPanel(new BorderLayout(10, 0));
        bottomPanel.setBackground(ThemeConstants.BG_DARK);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        lblGrandTotal = new JLabel("Grand Total:  Rs. 0.00");
        lblGrandTotal.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblGrandTotal.setForeground(ThemeConstants.ACCENT_GREEN);
        bottomPanel.add(lblGrandTotal, BorderLayout.WEST);

        JPanel actionBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actionBtns.setBackground(ThemeConstants.BG_DARK);

        JButton btnClearCart = ThemeConstants.createStyledButton("Clear Cart", ThemeConstants.ACCENT_ORANGE);
        JButton btnInvoice = ThemeConstants.createStyledButton("Generate Invoice", ThemeConstants.ACCENT_GREEN);

        btnClearCart.addActionListener(e -> clearCart());
        btnInvoice.addActionListener(e -> generateInvoice());

        actionBtns.add(btnClearCart);
        actionBtns.add(btnInvoice);
        bottomPanel.add(actionBtns, BorderLayout.EAST);

        panel.add(bottomPanel, BorderLayout.SOUTH);

        return panel;
    }

    // ============================================================
    // ACTION HANDLERS
    // ============================================================

    /**
     * Adds the selected product to the shopping cart.
     * Validates stock availability.
     */
    private void addToCart() {
        // Check product selection
        int selectedIndex = cmbProducts.getSelectedIndex();
        if (selectedIndex < 0) {
            showError("Please select a product from the dropdown.");
            return;
        }

        // Parse and validate quantity
        String qtyText = txtSellQty.getText().trim();
        if (qtyText.isEmpty()) {
            showError("Please enter the quantity.");
            return;
        }

        int qty;
        try {
            qty = Integer.parseInt(qtyText);
        } catch (NumberFormatException ex) {
            showError("Quantity must be a whole number.");
            return;
        }

        if (qty <= 0) {
            showError("Quantity must be greater than zero.");
            return;
        }

        // Get the selected product
        Product product = productManager.getProducts().get(selectedIndex);

        // Check available stock (subtract items already in cart for this product)
        int alreadyInCart = 0;
        for (InvoiceItem item : cartItems) {
            if (item.getProductId().equalsIgnoreCase(product.getId())) {
                alreadyInCart += item.getQuantity();
            }
        }

        int availableStock = product.getQuantity() - alreadyInCart;
        if (qty > availableStock) {
            showError("Insufficient stock!\nAvailable: " + availableStock
                    + " (Total stock: " + product.getQuantity()
                    + ", Already in cart: " + alreadyInCart + ")");
            return;
        }

        // Create invoice item and add to cart
        InvoiceItem item = new InvoiceItem(
                product.getId(),
                product.getName(),
                product.getCostPrice(),
                product.getSellingPrice(),
                qty);
        cartItems.add(item);
        refreshCart();
        txtSellQty.setText("");
        txtSellQty.requestFocus();
    }

    /**
     * Removes the selected item from the cart.
     */
    private void removeFromCart() {
        int row = cartTable.getSelectedRow();
        if (row == -1) {
            showError("Please select an item from the cart to remove.");
            return;
        }
        cartItems.remove(row);
        refreshCart();
    }

    /**
     * Clears the entire cart and customer fields.
     */
    private void clearCart() {
        cartItems.clear();
        txtCustName.setText("");
        txtCustPhone.setText("");
        txtSellQty.setText("");
        refreshCart();
        txtCustName.requestFocus();
    }

    /**
     * Generates the invoice:
     * 1. Validates customer details
     * 2. Creates the invoice
     * 3. Reduces stock for each item
     * 4. Saves the invoice
     * 5. Shows the receipt
     * 6. Clears the cart
     */
    private void generateInvoice() {
        // Validate customer
        String custName = txtCustName.getText().trim();
        String custPhone = txtCustPhone.getText().trim();

        if (custName.isEmpty() || custPhone.isEmpty()) {
            showError("Please enter customer name and phone number.");
            return;
        }

        // Validate cart
        if (cartItems.isEmpty()) {
            showError("Cart is empty! Please add products before generating an invoice.");
            return;
        }

        // Create customer and invoice
        Customer customer = new Customer(custName, custPhone);
        int invoiceId = invoiceManager.getNextInvoiceId();
        Invoice invoice = new Invoice(invoiceId, customer, cartItems);

        // Reduce stock for each item sold
        for (InvoiceItem item : cartItems) {
            Product product = productManager.findById(item.getProductId());
            if (product != null) {
                product.reduceStock(item.getQuantity());
            }
        }
        productManager.saveAfterSale(); // persist stock changes

        // Save the invoice
        invoiceManager.saveInvoice(invoice);

        // Show the receipt
        showReceipt(invoice);

        // Clear cart for next customer
        clearCart();
    }

    // ============================================================
    // RECEIPT DIALOG
    // ============================================================

    /**
     * Displays a formatted invoice receipt in a dialog.
     */
    private void showReceipt(Invoice invoice) {
        StringBuilder sb = new StringBuilder();
        sb.append("================================================================\n");
        sb.append("                     GROCERY SHOP INVOICE                        \n");
        sb.append("================================================================\n\n");
        sb.append(String.format("  Invoice #:  %d%n", invoice.getInvoiceId()));
        sb.append(String.format("  Date:       %s%n", invoice.getFormattedDate()));
        sb.append(String.format("  Customer:   %s%n", invoice.getCustomer().getName()));
        sb.append(String.format("  Phone:      %s%n", invoice.getCustomer().getPhone()));
        sb.append("\n  --------------------------------------------------------------\n");
        sb.append(String.format("  %-8s %-16s %9s %5s %10s%n",
                "ID", "Product", "Price", "Qty", "Total"));
        sb.append("  --------------------------------------------------------------\n");

        for (InvoiceItem item : invoice.getItems()) {
            sb.append(String.format("  %-8s %-16s %,9.2f %5d %,10.2f%n",
                    item.getProductId(),
                    truncate(item.getProductName(), 16),
                    item.getSellingPrice(),
                    item.getQuantity(),
                    item.getTotal()));
        }

        sb.append("  --------------------------------------------------------------\n");
        sb.append(String.format("  GRAND TOTAL: %44s%n",
                String.format("Rs. %,.2f", invoice.getGrandTotal())));
        sb.append("================================================================\n");
        sb.append("              Thank you for shopping with us!                    \n");

        JTextArea textArea = new JTextArea(sb.toString());
        textArea.setFont(ThemeConstants.FONT_MONO);
        textArea.setForeground(ThemeConstants.TEXT_PRIMARY);
        textArea.setBackground(ThemeConstants.BG_DARK);
        textArea.setEditable(false);
        textArea.setCaretPosition(0);

        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(560, 400));

        JOptionPane.showMessageDialog(this, scrollPane,
                "Invoice #" + invoice.getInvoiceId() + " - Saved Successfully",
                JOptionPane.PLAIN_MESSAGE);
    }

    // ============================================================
    // UTILITY METHODS
    // ============================================================

    /**
     * Refreshes the cart table and grand total label.
     */
    private void refreshCart() {
        cartModel.setRowCount(0);
        double grandTotal = 0;

        for (InvoiceItem item : cartItems) {
            cartModel.addRow(new Object[] {
                    item.getProductId(),
                    item.getProductName(),
                    String.format("%.2f", item.getSellingPrice()),
                    item.getQuantity(),
                    String.format("%.2f", item.getTotal())
            });
            grandTotal += item.getTotal();
        }

        lblGrandTotal.setText(String.format("Grand Total:  Rs. %,.2f", grandTotal));
    }

    /**
     * Refreshes the product dropdown from inventory.
     * Called when this tab becomes visible.
     */
    public void refreshProductDropdown() {
        cmbProducts.removeAllItems();
        List<Product> products = productManager.getProducts();
        for (Product p : products) {
            String display = p.getId() + " - " + p.getName()
                    + " (Stock: " + p.getQuantity()
                    + ", Rs." + String.format("%.2f", p.getSellingPrice()) + ")";
            cmbProducts.addItem(display);
        }
    }

    /**
     * Truncates a string to the given max length with "..." if needed.
     */
    private String truncate(String text, int maxLen) {
        if (text.length() <= maxLen)
            return text;
        return text.substring(0, maxLen - 3) + "...";
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
}

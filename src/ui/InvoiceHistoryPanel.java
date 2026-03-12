package ui;

import manager.InvoiceManager;
import model.Invoice;
import model.InvoiceItem;
import util.ThemeConstants;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * InvoiceHistoryPanel.java
 * 
 * The "Invoice History" tab of the application.
 * Displays all saved invoices in a table and lets the
 * shop owner view the full details of any past invoice.
 */
public class InvoiceHistoryPanel extends JPanel {

    // ---- Table ----
    private JTable invoiceTable;
    private DefaultTableModel tableModel;

    // ---- Manager ----
    private final InvoiceManager invoiceManager;

    // ---- Constructor ----

    public InvoiceHistoryPanel(InvoiceManager invoiceManager) {
        this.invoiceManager = invoiceManager;
        setLayout(new BorderLayout(10, 10));
        setBackground(ThemeConstants.BG_DARK);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        buildUI();
    }

    // ---- Build UI ----

    private void buildUI() {
        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(ThemeConstants.BG_DARK);

        JLabel title = ThemeConstants.createSectionHeader(
                "  Invoice History", ThemeConstants.ACCENT_PURPLE);
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        headerPanel.add(title, BorderLayout.WEST);

        // View Details button
        JButton btnView = ThemeConstants.createStyledButton(
                "View Invoice Details", ThemeConstants.ACCENT_PURPLE);
        btnView.addActionListener(e -> viewInvoiceDetails());

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnPanel.setBackground(ThemeConstants.BG_DARK);
        btnPanel.add(btnView);
        headerPanel.add(btnPanel, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);

        // Table
        String[] columns = {"Invoice #", "Date", "Customer", "Phone", "Items", "Grand Total"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        invoiceTable = new JTable(tableModel);
        ThemeConstants.styleTable(invoiceTable, ThemeConstants.ACCENT_PURPLE);
        add(ThemeConstants.createStyledScrollPane(invoiceTable), BorderLayout.CENTER);

        // Footer with total count
        JLabel footer = new JLabel("  Double-click or select a row and click 'View Invoice Details'");
        footer.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        footer.setForeground(ThemeConstants.TEXT_SECONDARY);
        footer.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        add(footer, BorderLayout.SOUTH);

        // Double-click to view details
        invoiceTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    viewInvoiceDetails();
                }
            }
        });
    }

    // ============================================================
    //                    ACTION HANDLERS
    // ============================================================

    /**
     * Shows the full details of the selected invoice in a dialog.
     */
    private void viewInvoiceDetails() {
        int row = invoiceTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select an invoice from the table.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Get the invoice (table row corresponds to list index)
        Invoice invoice = invoiceManager.getAllInvoices().get(row);

        // Build detailed view
        StringBuilder sb = new StringBuilder();
        sb.append("================================================================\n");
        sb.append("                    INVOICE DETAILS                              \n");
        sb.append("================================================================\n\n");
        sb.append(String.format("  Invoice #:  %d%n", invoice.getInvoiceId()));
        sb.append(String.format("  Date:       %s%n", invoice.getFormattedDate()));
        sb.append(String.format("  Customer:   %s%n", invoice.getCustomer().getName()));
        sb.append(String.format("  Phone:      %s%n", invoice.getCustomer().getPhone()));
        sb.append("\n  --------------------------------------------------------------\n");
        sb.append(String.format("  %-8s %-16s %9s %9s %5s %10s%n",
                "ID", "Product", "Cost", "Price", "Qty", "Total"));
        sb.append("  --------------------------------------------------------------\n");

        for (InvoiceItem item : invoice.getItems()) {
            sb.append(String.format("  %-8s %-16s %,9.2f %,9.2f %5d %,10.2f%n",
                    item.getProductId(),
                    truncate(item.getProductName(), 16),
                    item.getCostPrice(),
                    item.getSellingPrice(),
                    item.getQuantity(),
                    item.getTotal()));
        }

        sb.append("  --------------------------------------------------------------\n");
        sb.append(String.format("  Total Revenue:  %40s%n", String.format("Rs. %,.2f", invoice.getGrandTotal())));
        sb.append(String.format("  Total Cost:     %40s%n", String.format("Rs. %,.2f", invoice.getTotalCost())));
        sb.append(String.format("  Profit:         %40s%n", String.format("Rs. %,.2f", invoice.getTotalProfit())));
        sb.append("================================================================\n");

        JTextArea textArea = new JTextArea(sb.toString());
        textArea.setFont(ThemeConstants.FONT_MONO);
        textArea.setForeground(ThemeConstants.TEXT_PRIMARY);
        textArea.setBackground(ThemeConstants.BG_DARK);
        textArea.setEditable(false);
        textArea.setCaretPosition(0);

        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(600, 420));

        JOptionPane.showMessageDialog(this, scrollPane,
                "Invoice #" + invoice.getInvoiceId(),
                JOptionPane.PLAIN_MESSAGE);
    }

    // ============================================================
    //                    UTILITY METHODS
    // ============================================================

    /**
     * Refreshes the invoice table from saved invoices.
     * Called when this tab becomes visible.
     */
    public void refreshTable() {
        tableModel.setRowCount(0);
        List<Invoice> invoices = invoiceManager.getAllInvoices();

        for (Invoice inv : invoices) {
            tableModel.addRow(new Object[]{
                    inv.getInvoiceId(),
                    inv.getFormattedDate(),
                    inv.getCustomer().getName(),
                    inv.getCustomer().getPhone(),
                    inv.getItemCount(),
                    String.format("Rs. %,.2f", inv.getGrandTotal())
            });
        }
    }

    /**
     * Truncates a string to max length with "...".
     */
    private String truncate(String text, int maxLen) {
        if (text.length() <= maxLen) return text;
        return text.substring(0, maxLen - 3) + "...";
    }
}

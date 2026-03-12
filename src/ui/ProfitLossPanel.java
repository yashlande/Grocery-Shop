package ui;

import manager.InvoiceManager;
import util.ThemeConstants;

import javax.swing.*;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Map;

/**
 * ProfitLossPanel.java
 * 
 * The "Profit & Loss" tab of the application.
 * Shows a dashboard with:
 *   - Summary cards (Total Revenue, Total Cost, Net Profit/Loss)
 *   - Product-wise breakdown table
 * 
 * All data is calculated from saved invoice records.
 */
public class ProfitLossPanel extends JPanel {

    // ---- Summary Labels ----
    private JLabel lblRevenue, lblCost, lblProfit, lblInvoiceCount;

    // ---- Breakdown Table ----
    private JTable breakdownTable;
    private DefaultTableModel breakdownModel;

    // ---- Manager ----
    private final InvoiceManager invoiceManager;

    // ---- Constructor ----

    public ProfitLossPanel(InvoiceManager invoiceManager) {
        this.invoiceManager = invoiceManager;
        setLayout(new BorderLayout(10, 10));
        setBackground(ThemeConstants.BG_DARK);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        buildUI();
    }

    // ---- Build UI ----

    private void buildUI() {
        add(createHeaderPanel(), BorderLayout.NORTH);
        add(createBreakdownPanel(), BorderLayout.CENTER);
    }

    // ================================================================
    //              HEADER: Summary Cards
    // ================================================================

    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout(0, 10));
        header.setBackground(ThemeConstants.BG_DARK);

        // Title row
        JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.setBackground(ThemeConstants.BG_DARK);

        JLabel title = ThemeConstants.createSectionHeader(
                "  Profit & Loss Report", ThemeConstants.ACCENT_ORANGE);
        titleRow.add(title, BorderLayout.WEST);

        JButton btnRefresh = ThemeConstants.createStyledButton(
                "Refresh", ThemeConstants.ACCENT_ORANGE);
        btnRefresh.addActionListener(e -> refreshData());
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnPanel.setBackground(ThemeConstants.BG_DARK);
        btnPanel.add(btnRefresh);
        titleRow.add(btnPanel, BorderLayout.EAST);

        header.add(titleRow, BorderLayout.NORTH);

        // Summary cards row
        JPanel cardsRow = new JPanel(new GridLayout(1, 4, 12, 0));
        cardsRow.setBackground(ThemeConstants.BG_DARK);
        cardsRow.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        // Initialize labels
        lblInvoiceCount = new JLabel("0");
        lblRevenue = new JLabel("Rs. 0.00");
        lblCost    = new JLabel("Rs. 0.00");
        lblProfit  = new JLabel("Rs. 0.00");

        cardsRow.add(createSummaryCard("Total Invoices", lblInvoiceCount, ThemeConstants.ACCENT_BLUE));
        cardsRow.add(createSummaryCard("Total Revenue",  lblRevenue,      ThemeConstants.ACCENT_GREEN));
        cardsRow.add(createSummaryCard("Total Cost",     lblCost,         ThemeConstants.ACCENT_RED));
        cardsRow.add(createSummaryCard("Net Profit/Loss", lblProfit,      ThemeConstants.ACCENT_ORANGE));

        header.add(cardsRow, BorderLayout.CENTER);

        return header;
    }

    /**
     * Creates a styled summary card with a title and value label.
     */
    private JPanel createSummaryCard(String titleText, JLabel valueLabel, Color accent) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(ThemeConstants.BG_PANEL);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(accent.darker(), 1, true),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)
        ));

        JLabel titleLabel = new JLabel(titleText);
        titleLabel.setFont(ThemeConstants.FONT_LABEL);
        titleLabel.setForeground(ThemeConstants.TEXT_SECONDARY);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        valueLabel.setForeground(accent);
        valueLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(titleLabel);
        card.add(Box.createVerticalStrut(8));
        card.add(valueLabel);

        return card;
    }

    // ================================================================
    //             BREAKDOWN TABLE: Product-wise P&L
    // ================================================================

    private JPanel createBreakdownPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(ThemeConstants.BG_DARK);

        JLabel subtitle = ThemeConstants.createSectionHeader(
                "  Product-wise Breakdown", ThemeConstants.ACCENT_ORANGE);
        subtitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        panel.add(subtitle, BorderLayout.NORTH);

        // Table columns
        String[] columns = {"Product ID", "Product Name", "Qty Sold",
                "Revenue", "Cost", "Profit/Loss"};
        breakdownModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        breakdownTable = new JTable(breakdownModel);
        ThemeConstants.styleTable(breakdownTable, ThemeConstants.ACCENT_ORANGE);

        panel.add(ThemeConstants.createStyledScrollPane(breakdownTable), BorderLayout.CENTER);

        return panel;
    }

    // ============================================================
    //                    REFRESH DATA
    // ============================================================

    /**
     * Refreshes all summary values and the breakdown table.
     * Called when this tab becomes visible or "Refresh" is clicked.
     */
    public void refreshData() {
        // Update summary cards
        double revenue = invoiceManager.getTotalRevenue();
        double cost    = invoiceManager.getTotalCost();
        double profit  = invoiceManager.getTotalProfit();
        int count      = invoiceManager.getInvoiceCount();

        lblInvoiceCount.setText(String.valueOf(count));
        lblRevenue.setText(String.format("Rs. %,.2f", revenue));
        lblCost.setText(String.format("Rs. %,.2f", cost));
        lblProfit.setText(String.format("Rs. %,.2f", profit));

        // Color the profit label: green for profit, red for loss
        if (profit >= 0) {
            lblProfit.setForeground(ThemeConstants.ACCENT_GREEN);
        } else {
            lblProfit.setForeground(ThemeConstants.ACCENT_RED);
        }

        // Update breakdown table
        breakdownModel.setRowCount(0);
        Map<String, double[]> breakdown = invoiceManager.getProductWiseBreakdown();

        for (Map.Entry<String, double[]> entry : breakdown.entrySet()) {
            String[] idName = entry.getKey().split("\\|", 2);
            double[] values = entry.getValue();

            String productId   = idName[0];
            String productName = idName.length > 1 ? idName[1] : "";
            int    qtySold     = (int) values[0];
            double rev         = values[1];
            double cst         = values[2];
            double prf         = values[3];

            breakdownModel.addRow(new Object[]{
                    productId,
                    productName,
                    qtySold,
                    String.format("Rs. %,.2f", rev),
                    String.format("Rs. %,.2f", cst),
                    String.format("Rs. %,.2f", prf)
            });
        }
    }
}

package ui;

import manager.InvoiceManager;
import manager.ProductManager;
import util.ThemeConstants;

import javax.swing.*;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import java.awt.*;

/**
 * MainFrame.java
 * 
 * The top-level JFrame for the Grocery Management System.
 * Contains a JTabbedPane with four tabs:
 * 
 *   1. Product Inventory  - Manage products (add/update/delete)
 *   2. Billing            - Sell products to customers
 *   3. Invoice History    - View past invoices
 *   4. Profit & Loss      - Revenue, cost, and profit reports
 * 
 * All tabs share the same ProductManager and InvoiceManager
 * so data stays consistent across the application.
 */
public class MainFrame extends JFrame {

    // ---- Shared Managers ----
    private final ProductManager productManager;
    private final InvoiceManager invoiceManager;

    // ---- Tab Panels ----
    private ProductPanel productPanel;
    private BillingPanel billingPanel;
    private InvoiceHistoryPanel invoiceHistoryPanel;
    private ProfitLossPanel profitLossPanel;

    // ---- Constructor ----

    public MainFrame() {
        // Initialize shared managers
        productManager = new ProductManager();
        invoiceManager = new InvoiceManager();

        initializeFrame();
        buildTabbedPane();
    }

    // ---- Frame Setup ----

    private void initializeFrame() {
        setTitle("Grocery Management System");
        setSize(1100, 700);
        setMinimumSize(new Dimension(950, 600));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // center on screen
        getContentPane().setBackground(ThemeConstants.BG_DARK);
    }

    // ---- Build Tabbed Pane ----

    private void buildTabbedPane() {
        // Create the four tab panels
        productPanel        = new ProductPanel(productManager);
        billingPanel        = new BillingPanel(productManager, invoiceManager);
        invoiceHistoryPanel = new InvoiceHistoryPanel(invoiceManager);
        profitLossPanel     = new ProfitLossPanel(invoiceManager);

        // Create the tabbed pane
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tabbedPane.setBackground(ThemeConstants.BG_PANEL);
        tabbedPane.setForeground(ThemeConstants.TEXT_PRIMARY);

        // Add tabs with descriptive titles
        tabbedPane.addTab("  Product Inventory  ", productPanel);
        tabbedPane.addTab("  Billing  ",           billingPanel);
        tabbedPane.addTab("  Invoice History  ",   invoiceHistoryPanel);
        tabbedPane.addTab("  Profit & Loss  ",     profitLossPanel);

        // Refresh data when a tab is selected
        tabbedPane.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                int selectedTab = tabbedPane.getSelectedIndex();
                switch (selectedTab) {
                    case 0: // Product Inventory
                        productPanel.refreshTable();
                        break;
                    case 1: // Billing
                        billingPanel.refreshProductDropdown();
                        break;
                    case 2: // Invoice History
                        invoiceHistoryPanel.refreshTable();
                        break;
                    case 3: // Profit & Loss
                        profitLossPanel.refreshData();
                        break;
                }
            }
        });

        // Title banner at the top
        JPanel titlePanel = new JPanel();
        titlePanel.setBackground(ThemeConstants.BG_PANEL);
        titlePanel.setBorder(BorderFactory.createEmptyBorder(14, 0, 14, 0));

        JLabel titleLabel = new JLabel("Grocery Management System");
        titleLabel.setFont(ThemeConstants.FONT_TITLE);
        titleLabel.setForeground(ThemeConstants.TEXT_PRIMARY);
        titlePanel.add(titleLabel);

        // Layout: title on top, tabs below
        setLayout(new BorderLayout());
        add(titlePanel, BorderLayout.NORTH);
        add(tabbedPane, BorderLayout.CENTER);
    }
}

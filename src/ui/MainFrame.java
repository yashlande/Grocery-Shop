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

        // Override UIManager defaults so tabs look correct on our dark theme.
        // The system L&F normally uses dark text which is invisible on dark backgrounds.
        UIManager.put("TabbedPane.selected",           ThemeConstants.BG_DARK);
        UIManager.put("TabbedPane.background",         new Color(50, 52, 70));
        UIManager.put("TabbedPane.foreground",         Color.WHITE);
        UIManager.put("TabbedPane.highlight",          new Color(70, 73, 95));
        UIManager.put("TabbedPane.light",              new Color(60, 62, 80));
        UIManager.put("TabbedPane.shadow",             new Color(40, 42, 58));
        UIManager.put("TabbedPane.darkShadow",         new Color(30, 30, 46));
        UIManager.put("TabbedPane.contentAreaColor",   ThemeConstants.BG_DARK);
        UIManager.put("TabbedPane.selectHighlight",    new Color(70, 73, 95));

        // Create the tabbed pane
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tabbedPane.setBackground(new Color(50, 52, 70));
        tabbedPane.setForeground(Color.WHITE);
        tabbedPane.setOpaque(true);

        // Add tabs (labels set below via custom tab components)
        tabbedPane.addTab(null, productPanel);
        tabbedPane.addTab(null, billingPanel);
        tabbedPane.addTab(null, invoiceHistoryPanel);
        tabbedPane.addTab(null, profitLossPanel);

        // Use custom JLabel components for each tab so we have
        // full control over text color regardless of the L&F.
        tabbedPane.setTabComponentAt(0, createTabLabel("Product Inventory",  ThemeConstants.ACCENT_BLUE));
        tabbedPane.setTabComponentAt(1, createTabLabel("Billing",            ThemeConstants.ACCENT_GREEN));
        tabbedPane.setTabComponentAt(2, createTabLabel("Invoice History",    ThemeConstants.ACCENT_PURPLE));
        tabbedPane.setTabComponentAt(3, createTabLabel("Profit & Loss",      ThemeConstants.ACCENT_ORANGE));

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

    /**
     * Creates a custom JLabel for use as a tab component.
     * This gives us full control over the text color,
     * bypassing the system Look & Feel's default coloring.
     *
     * @param title tab display text
     * @param color accent color for the tab label
     * @return styled JLabel
     */
    private JLabel createTabLabel(String title, Color color) {
        JLabel label = new JLabel("  " + title + "  ");
        label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        label.setForeground(color);
        label.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return label;
    }
}

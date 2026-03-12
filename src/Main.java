import ui.MainFrame;
import javax.swing.*;

/**
 * Main.java
 * 
 * Entry point for the Grocery Management System.
 * 
 * Sets the system Look & Feel and launches the MainFrame
 * on the Event Dispatch Thread (EDT) for thread safety.
 * 
 * The MainFrame contains a JTabbedPane with four tabs:
 *   1. Product Inventory
 *   2. Billing (Customer Sales)
 *   3. Invoice History
 *   4. Profit & Loss Report
 */
public class Main {

    public static void main(String[] args) {
        // Set system Look & Feel for native appearance
        try {
            UIManager.setLookAndFeel(
                    UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.out.println("Could not set system Look & Feel: " + e.getMessage());
        }

        // Launch the GUI on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}

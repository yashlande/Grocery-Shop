package util;

import javax.swing.*;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * ThemeConstants.java
 * 
 * Central place for all colors, fonts, and UI helper methods.
 * Every panel in the app uses these constants to maintain
 * a consistent dark-themed look and feel.
 */
public class ThemeConstants {

    // ============================================================
    //                     COLOR PALETTE
    // ============================================================

    // Background colors
    public static final Color BG_DARK       = new Color(30, 30, 46);
    public static final Color BG_PANEL      = new Color(40, 42, 58);
    public static final Color BG_INPUT      = new Color(55, 58, 78);
    public static final Color BG_CARD       = new Color(45, 48, 65);

    // Accent colors
    public static final Color ACCENT_BLUE   = new Color(100, 149, 237);
    public static final Color ACCENT_GREEN  = new Color(80, 200, 120);
    public static final Color ACCENT_RED    = new Color(235, 87, 87);
    public static final Color ACCENT_ORANGE = new Color(255, 165, 0);
    public static final Color ACCENT_PURPLE = new Color(160, 120, 240);
    public static final Color ACCENT_CYAN   = new Color(80, 200, 220);

    // Text colors
    public static final Color TEXT_PRIMARY   = new Color(230, 230, 250);
    public static final Color TEXT_SECONDARY = new Color(160, 165, 190);

    // Table colors
    public static final Color TABLE_ROW_ALT  = new Color(45, 48, 65);
    public static final Color TABLE_HEADER   = new Color(35, 36, 50);
    public static final Color TABLE_BORDER   = new Color(60, 62, 80);

    // ============================================================
    //                       FONTS
    // ============================================================

    public static final Font FONT_TITLE    = new Font("Segoe UI", Font.BOLD, 26);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font FONT_LABEL    = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_INPUT    = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_BUTTON   = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_TABLE    = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_TABLE_H  = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_MONO     = new Font("Consolas", Font.PLAIN, 13);

    // ============================================================
    //               REUSABLE UI HELPER METHODS
    // ============================================================

    /**
     * Creates a consistently styled JTextField with dark background,
     * rounded border, and proper colors.
     */
    public static JTextField createStyledTextField() {
        JTextField field = new JTextField();
        field.setFont(FONT_INPUT);
        field.setForeground(TEXT_PRIMARY);
        field.setBackground(BG_INPUT);
        field.setCaretColor(ACCENT_BLUE);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        field.setPreferredSize(new Dimension(250, 34));
        field.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(70, 73, 95), 1, true),
                BorderFactory.createEmptyBorder(4, 10, 4, 10)
        ));
        return field;
    }

    /**
     * Creates a styled JButton with hover effect.
     *
     * @param text  button label
     * @param color accent color for the button
     * @return styled JButton
     */
    public static JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(FONT_BUTTON);
        button.setForeground(Color.WHITE);
        button.setBackground(color.darker());
        button.setFocusPainted(false);
        
        // Fix for Windows System L&F overriding the button background color
        button.setContentAreaFilled(false);
        button.setOpaque(true);
        
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(color.darker().darker(), 1, true),
                BorderFactory.createEmptyBorder(8, 14, 8, 14)
        ));

        // Hover effect
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(color);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(color.darker());
            }
        });

        return button;
    }

    /**
     * Creates a label + text field pair wrapped in a panel.
     *
     * @param labelText display text for the label
     * @param textField the text field to wrap
     * @return a panel containing label and field
     */
    public static JPanel createFieldGroup(String labelText, JTextField textField) {
        JPanel group = new JPanel();
        group.setLayout(new BoxLayout(group, BoxLayout.Y_AXIS));
        group.setBackground(BG_PANEL);
        group.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel label = new JLabel(labelText);
        label.setFont(FONT_LABEL);
        label.setForeground(TEXT_SECONDARY);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        textField.setAlignmentX(Component.LEFT_ALIGNMENT);

        group.add(label);
        group.add(Box.createVerticalStrut(4));
        group.add(textField);
        return group;
    }

    /**
     * Applies dark-themed styling to a JTable with alternating
     * row colors, custom header, and grid lines.
     *
     * @param table       the JTable to style
     * @param accentColor accent color for header text
     */
    public static void styleTable(JTable table, Color accentColor) {
        // General table appearance
        table.setFont(FONT_TABLE);
        table.setForeground(TEXT_PRIMARY);
        table.setBackground(BG_DARK);
        table.setSelectionBackground(accentColor.darker());
        table.setSelectionForeground(Color.WHITE);
        table.setRowHeight(32);
        table.setGridColor(new Color(55, 58, 78));
        table.setShowGrid(true);
        table.setIntercellSpacing(new Dimension(1, 1));

        // Style header
        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_TABLE_H);
        header.setBackground(TABLE_HEADER);
        header.setForeground(accentColor);
        header.setPreferredSize(new Dimension(header.getWidth(), 38));
        header.setBorder(new LineBorder(new Color(50, 52, 70)));
        header.setReorderingAllowed(false);
        
        // Force the header colors (fixes Windows native L&F overriding the background)
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, column);
                c.setBackground(TABLE_HEADER);
                c.setForeground(accentColor);
                c.setFont(FONT_TABLE_H);
                ((JLabel) c).setOpaque(true); // <--- FORCE SOLID BACKGROUND
                ((JLabel) c).setBorder(BorderFactory.createCompoundBorder(
                        new LineBorder(TABLE_BORDER, 1),
                        BorderFactory.createEmptyBorder(0, 8, 0, 8)
                ));
                return c;
            }
        });

        // Alternating row renderer
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable t, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {

                Component c = super.getTableCellRendererComponent(
                        t, value, isSelected, hasFocus, row, column);

                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? BG_DARK : TABLE_ROW_ALT);
                    c.setForeground(TEXT_PRIMARY);
                }
                ((JLabel) c).setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                return c;
            }
        });
    }

    /**
     * Creates a section header label with accent color.
     */
    public static JLabel createSectionHeader(String text, Color accentColor) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_SUBTITLE);
        label.setForeground(accentColor);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    /**
     * Creates a styled card panel with border and padding.
     */
    public static JPanel createCardPanel() {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(BG_PANEL);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(TABLE_BORDER, 1, true),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        return card;
    }

    /**
     * Creates a styled JScrollPane for a table.
     */
    public static JScrollPane createStyledScrollPane(JTable table) {
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(new LineBorder(TABLE_BORDER, 1, true));
        scrollPane.getViewport().setBackground(BG_DARK);
        return scrollPane;
    }
}

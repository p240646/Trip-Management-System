package gui;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;

public class UIUtils {

    // ─── Deep Space Neon Color Palette ───────────────────────────────────────
    public static final Color BG_DARK        = new Color(8, 10, 18);       // Deep space black
    public static final Color BG_PANEL       = new Color(14, 17, 30);      // Dark navy
    public static final Color BG_SIDEBAR     = new Color(11, 13, 24);      // Near-black sidebar
    public static final Color BG_CARD        = new Color(20, 24, 40);      // Card background
    public static final Color BG_ROW_ALT     = new Color(18, 22, 38);      // Alternating row

    public static final Color NEON_CYAN      = new Color(0, 212, 255);     // Primary neon accent
    public static final Color NEON_MAGENTA   = new Color(190, 0, 255);     // Secondary accent
    public static final Color NEON_TEAL      = new Color(0, 255, 180);     // Success/approved
    public static final Color NEON_RED       = new Color(255, 60, 90);     // Error/rejected
    public static final Color NEON_GOLD      = new Color(255, 210, 0);     // Warning/pending

    public static final Color TEXT_PRIMARY   = new Color(230, 240, 255);   // Primary white-blue
    public static final Color TEXT_SECONDARY = new Color(120, 140, 180);   // Muted secondary text
    public static final Color TEXT_ACCENT    = NEON_CYAN;

    public static final Color BTN_PRIMARY    = Color.BLACK;
    public static final Color BTN_PRIMARY_HV = Color.WHITE;
    public static final Color BTN_SIDEBAR    = Color.BLACK;
    public static final Color BTN_SIDEBAR_HV = Color.WHITE;
    public static final Color BORDER_GLOW    = new Color(0, 212, 255, 60);

    // ─── Frame Theming ────────────────────────────────────────────────────────
    public static void applyDarkTheme(JFrame frame) {
        frame.getContentPane().setBackground(BG_DARK);
    }

    // ─── Panel Styling ────────────────────────────────────────────────────────
    public static void styleSidebarPanel(JPanel panel) {
        panel.setBackground(BG_SIDEBAR);
        panel.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(0, 212, 255, 30)));
    }

    public static void styleMainPanel(JPanel panel) {
        panel.setBackground(BG_PANEL);
    }

    // ─── Label Styling ────────────────────────────────────────────────────────
    public static void styleLabel(JLabel label, int size, boolean isBold) {
        label.setForeground(TEXT_PRIMARY);
        label.setFont(new Font("Segoe UI", isBold ? Font.BOLD : Font.PLAIN, size));
    }

    public static void styleHeaderLabel(JLabel label) {
        label.setForeground(NEON_CYAN);
        label.setFont(new Font("Segoe UI", Font.BOLD, 22));
        label.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));
    }

    // ─── Button Styling (with micro-animation) ────────────────────────────────
    public static void styleButton(JButton btn, boolean isSidebar) {
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setForeground(new Color(0, 120, 255));
        btn.setBackground(Color.BLACK);
        btn.setFocusPainted(false);
        btn.setBorderPainted(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setOpaque(true);

        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0, 212, 255, 60), 1),
            BorderFactory.createEmptyBorder(8, isSidebar ? 12 : 18, 8, isSidebar ? 12 : 18)
        ));

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setForeground(Color.BLACK);
                btn.setBackground(Color.WHITE);
                btn.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Color.WHITE, 1),
                    BorderFactory.createEmptyBorder(8, isSidebar ? 12 : 18, 8, isSidebar ? 12 : 18)
                ));
            }
            @Override
            public void mouseExited(MouseEvent e) {
                btn.setForeground(new Color(0, 120, 255));
                btn.setBackground(Color.BLACK);
                btn.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(0, 212, 255, 60), 1),
                    BorderFactory.createEmptyBorder(8, isSidebar ? 12 : 18, 8, isSidebar ? 12 : 18)
                ));
            }
        });
    }

    // ─── Table Styling ────────────────────────────────────────────────────────
    public static void styleTable(JTable table) {
        table.setBackground(BG_CARD);
        table.setForeground(TEXT_PRIMARY);
        table.setGridColor(new Color(30, 40, 70));
        table.setRowHeight(36);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setSelectionBackground(new Color(0, 212, 255, 50));
        table.setSelectionForeground(NEON_CYAN);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));

        // Header
        JTableHeader header = table.getTableHeader();
        header.setBackground(new Color(10, 14, 26));
        header.setForeground(NEON_CYAN);
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(0, 212, 255, 80)));
        header.setReorderingAllowed(false);

        // Alternating row + center align renderer
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value,
                    boolean isSelected, boolean hasFocus, int row, int col) {
                super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, col);
                setHorizontalAlignment(JLabel.CENTER);
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                if (!isSelected) {
                    setBackground(row % 2 == 0 ? BG_CARD : BG_ROW_ALT);
                    setForeground(TEXT_PRIMARY);
                } else {
                    setBackground(new Color(0, 212, 255, 50));
                    setForeground(NEON_CYAN);
                }
                // Color-code status column values
                if (value != null) {
                    String val = value.toString();
                    if (val.contains("APPROVED") || val.contains("UPCOMING") || val.contains("COMPLETED")) {
                        setForeground(NEON_TEAL);
                    } else if (val.contains("REJECTED") || val.contains("CANCELLED")) {
                        setForeground(NEON_RED);
                    } else if (val.contains("PENDING") || val.contains("DRAFT")) {
                        setForeground(NEON_GOLD);
                    }
                }
                return this;
            }
        };
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }
    }

    // ─── Styled TextField ─────────────────────────────────────────────────────
    public static JTextField createStyledTextField() {
        JTextField field = new JTextField();
        field.setBackground(new Color(20, 25, 45));
        field.setForeground(TEXT_PRIMARY);
        field.setCaretColor(NEON_CYAN);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0, 212, 255, 60), 1),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        field.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(NEON_CYAN, 1),
                    BorderFactory.createEmptyBorder(6, 10, 6, 10)
                ));
            }
            @Override public void focusLost(FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(0, 212, 255, 60), 1),
                    BorderFactory.createEmptyBorder(6, 10, 6, 10)
                ));
            }
        });
        return field;
    }

    public static JPasswordField createStyledPasswordField() {
        JPasswordField field = new JPasswordField();
        field.setBackground(new Color(20, 25, 45));
        field.setForeground(TEXT_PRIMARY);
        field.setCaretColor(NEON_CYAN);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0, 212, 255, 60), 1),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        field.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(NEON_CYAN, 1),
                    BorderFactory.createEmptyBorder(6, 10, 6, 10)
                ));
            }
            @Override public void focusLost(FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(0, 212, 255, 60), 1),
                    BorderFactory.createEmptyBorder(6, 10, 6, 10)
                ));
            }
        });
        return field;
    }

    // ─── Stylized Dialogs ─────────────────────────────────────────────────────
    public static void showSuccess(Component parent, String message) {
        UIManager.put("OptionPane.background", BG_PANEL);
        UIManager.put("Panel.background", BG_PANEL);
        UIManager.put("OptionPane.messageForeground", NEON_TEAL);
        JOptionPane.showMessageDialog(parent, message, "✔  Success", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void showError(Component parent, String message) {
        UIManager.put("OptionPane.background", BG_PANEL);
        UIManager.put("Panel.background", BG_PANEL);
        UIManager.put("OptionPane.messageForeground", NEON_RED);
        JOptionPane.showMessageDialog(parent, message, "✖  Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void showWarning(Component parent, String message) {
        UIManager.put("OptionPane.background", BG_PANEL);
        UIManager.put("Panel.background", BG_PANEL);
        UIManager.put("OptionPane.messageForeground", NEON_GOLD);
        JOptionPane.showMessageDialog(parent, message, "⚠  Warning", JOptionPane.WARNING_MESSAGE);
    }

    // ─── Stat Card Panel ──────────────────────────────────────────────────────
    public static JPanel createStatCard(String title, String value, Color accentColor) {
        JPanel card = new JPanel(new BorderLayout(0, 6));
        card.setBackground(BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 3, 0, 0, accentColor),
            BorderFactory.createEmptyBorder(14, 16, 14, 16)
        ));
        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        titleLbl.setForeground(TEXT_SECONDARY);
        JLabel valueLbl = new JLabel(value);
        valueLbl.setFont(new Font("Segoe UI", Font.BOLD, 26));
        valueLbl.setForeground(accentColor);
        card.add(titleLbl, BorderLayout.NORTH);
        card.add(valueLbl, BorderLayout.CENTER);
        return card;
    }

    // ─── Sidebar Role Badge ───────────────────────────────────────────────────
    public static JLabel createRoleBadge(String role) {
        JLabel badge = new JLabel("  " + role + "  ", JLabel.CENTER);
        badge.setFont(new Font("Segoe UI", Font.BOLD, 11));
        badge.setForeground(BG_DARK);
        badge.setBackground(NEON_CYAN);
        badge.setOpaque(true);
        badge.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        return badge;
    }

    // ─── Scrollpane Styling ───────────────────────────────────────────────────
    public static JScrollPane createStyledScrollPane(JTable table) {
        JScrollPane sp = new JScrollPane(table);
        sp.getViewport().setBackground(BG_CARD);
        sp.setBackground(BG_CARD);
        sp.setBorder(BorderFactory.createLineBorder(new Color(0, 212, 255, 30), 1));
        sp.getVerticalScrollBar().setBackground(BG_CARD);
        return sp;
    }
}

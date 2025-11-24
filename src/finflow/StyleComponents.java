/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package finflow;

/**
 *
 * @author MyBook Hype AMD
 */
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;

public class StyleComponents {
    // Palet Warna
    public static final Color PRIMARY_BLUE = new Color(30, 60, 180);
    public static final Color BG_GREY = new Color(240, 242, 245);
    public static final Color ACCENT_RED = new Color(220, 20, 60);
    public static final Color GREEN_INCOME = new Color(34, 139, 34);

    // --- Custom Rounded Panel ---
    public static class RoundedPanel extends JPanel {
        private int radius;
        private Color bgColor;
        public RoundedPanel(int radius, Color bgColor) {
            this.radius = radius;
            this.bgColor = bgColor;
            setOpaque(false);
        }
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bgColor);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
        }
    }

    // --- Custom Rounded Button ---
    public static class RoundedButton extends JButton {
        private Color color;
        public RoundedButton(String text, Color color) {
            super(text);
            this.color = color;
            setOpaque(false);
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setForeground(Color.WHITE);
            setFont(new Font("SansSerif", Font.BOLD, 14));
            setCursor(new Cursor(Cursor.HAND_CURSOR));
        }
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);
            super.paintComponent(g);
        }
    }

    // --- Custom Rounded TextField ---
    public static class RoundedTextField extends JTextField {
        public RoundedTextField(int cols) { super(cols); setOpaque(false); setBorder(new EmptyBorder(5,10,5,10)); }
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(230, 235, 255));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
            super.paintComponent(g2);
        }
    }

    // --- Custom Rounded PasswordField ---
    public static class RoundedPasswordField extends JPasswordField {
        public RoundedPasswordField(int cols) { super(cols); setOpaque(false); setBorder(new EmptyBorder(5,10,5,10)); }
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(230, 235, 255));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
            super.paintComponent(g2);
        }
    }

    // --- NEW: Custom Table Renderer (Agar Tabel Rapi) ---
    public static class CustomTableRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            
            // Padding cell
            setBorder(new EmptyBorder(5, 10, 5, 10));
            
            // Warna selang-seling (Zebra striping halus)
            if (!isSelected) {
                c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(245, 248, 255));
            }
            
            // Warna Text Khusus Kolom Amount (Income Hijau, Expense Merah)
            if (column == 4) { // Kolom Amount
                String val = value.toString();
                if (val.contains("-") || val.contains("Expense")) {
                    setForeground(ACCENT_RED);
                } else {
                    setForeground(GREEN_INCOME);
                }
                setFont(new Font("SansSerif", Font.BOLD, 12));
            } else {
                setForeground(Color.DARK_GRAY);
                setFont(new Font("SansSerif", Font.PLAIN, 12));
            }
            return c;
        }
    }
}
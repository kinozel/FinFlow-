/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package finflow;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class TransactionForm extends JFrame {
    
    private String type; // "Income" atau "Expense"
    private String selectedCategory = ""; // Untuk menyimpan kategori yang dipilih
    private JTextField txtAmount, txtTitle, txtDesc;
    private JLabel lblDate, lblTime;

    // Warna dari desain (Gradient Blue)
    private final Color COL_GRADIENT_START = new Color(20, 40, 160); // Biru terang atas
    private final Color COL_GRADIENT_END = new Color(10, 20, 100);   // Biru gelap bawah
    private final Color COL_TEXT_FIELD = Color.WHITE;
    
    public TransactionForm(String type) {
        this.type = type;
        
        setTitle("Add " + type);
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        // Custom ContentPane untuk Gradient Background
        setContentPane(new GradientPanel());
        setLayout(null);

        // --- 1. Header (Tombol Back & Judul) ---
        JLabel btnBack = new JLabel("<");
        btnBack.setFont(new Font("SansSerif", Font.BOLD, 30));
        btnBack.setForeground(Color.WHITE);
        btnBack.setBounds(30, 30, 30, 30);
        btnBack.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnBack.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { backToDashboard(); }
        });
        add(btnBack);

        JLabel lblTitle = new JLabel("Add " + type);
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 24));
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setBounds(70, 30, 200, 30);
        add(lblTitle);

        // --- 2. Date & Time Row ---
        // Date (Otomatis hari ini)
        String todayDate = LocalDate.now().format(DateTimeFormatter.ofPattern("EEE, dd MMM yyyy"));
        lblDate = createRoundedLabel(todayDate, 50, 100, 300, 45);
        add(lblDate);

        // Time (Otomatis jam sekarang)
        String nowTime = LocalTime.now().format(DateTimeFormatter.ofPattern("HH.mm"));
        lblTime = createRoundedLabel(nowTime, 370, 100, 100, 45);
        add(lblTime);

        // --- 3. Input Fields ---
        // Amount
        txtAmount = createRoundedTextField("Enter the amount (Rp)", 50, 160, 420, 45);
        add(txtAmount);

        // Title
        txtTitle = createRoundedTextField("Type here for new title", 50, 220, 420, 45);
        add(txtTitle);

        // --- 4. Category Chips (Tombol Kapsul) ---
        JLabel lblCatTitle = new JLabel("Select Category:");
        lblCatTitle.setForeground(Color.WHITE);
        lblCatTitle.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblCatTitle.setBounds(55, 275, 200, 20);
        add(lblCatTitle);

        JPanel categoryPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        categoryPanel.setOpaque(false);
        categoryPanel.setBounds(45, 295, 430, 100);

        String[] categories = type.equals("Income") ? 
            new String[]{"Gaji Bulanan", "Jualan", "Freelance", "Investasi"} : 
            new String[]{"Makanan", "Listrik", "Belanja", "Jajan", "Bensin", "Pulsa"};

        for (String cat : categories) {
            categoryPanel.add(createCategoryChip(cat));
        }
        add(categoryPanel);

        // --- 5. Custom Category Input ---
        JTextField txtNewCat = createRoundedTextField("Type here for new category", 50, 390, 420, 45);
        add(txtNewCat);

        // --- 6. Description ---
        txtDesc = createRoundedTextField("Description (optional)", 50, 450, 420, 45);
        add(txtDesc);

        // --- 7. Save Button ---
        JButton btnSave = new JButton("Save");
        btnSave.setBounds(750, 500, 100, 40);
        btnSave.setBackground(Color.WHITE);
        btnSave.setForeground(COL_GRADIENT_START);
        btnSave.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnSave.setFocusPainted(false);
        btnSave.setBorder(BorderFactory.createEmptyBorder());
        btnSave.addActionListener(e -> {
            String finalCat = txtNewCat.getText().equals("Type here for new category") || txtNewCat.getText().isEmpty() 
                              ? selectedCategory : txtNewCat.getText();
            saveToDatabase(finalCat);
        });
        add(btnSave);

        // --- 8. Wallet Icon Decoration (Kanan) ---
        // Ini hanya dekorasi visual sederhana menggantikan gambar dompet
        JPanel walletDeco = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 255, 255, 50)); // Putih transparan
                g2.drawRoundRect(0, 0, 140, 100, 20, 20);
                g2.fillRoundRect(0, 0, 140, 100, 20, 20);
                g2.setColor(new Color(255, 255, 255, 100));
                g2.fillOval(100, 40, 20, 20); // Tombol dompet
            }
        };
        walletDeco.setOpaque(false);
        walletDeco.setBounds(650, 200, 150, 110);
        add(walletDeco);
    }

    // --- Helper UI Components ---

    private JLabel createRoundedLabel(String text, int x, int y, int w, int h) {
        JLabel l = new JLabel(text, SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
                super.paintComponent(g);
            }
        };
        l.setBounds(x, y, w, h);
        l.setForeground(COL_GRADIENT_START);
        l.setFont(new Font("SansSerif", Font.BOLD, 14));
        return l;
    }

    private JTextField createRoundedTextField(String placeholder, int x, int y, int w, int h) {
        JTextField tf = new JTextField(placeholder) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
                super.paintComponent(g);
            }
        };
        tf.setBounds(x, y, w, h);
        tf.setOpaque(false);
        tf.setBorder(new EmptyBorder(0, 15, 0, 15)); // Padding teks
        tf.setForeground(Color.GRAY);
        
        // Placeholder Logic
        tf.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                if (tf.getText().equals(placeholder)) {
                    tf.setText("");
                    tf.setForeground(Color.BLACK);
                }
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                if (tf.getText().isEmpty()) {
                    tf.setText(placeholder);
                    tf.setForeground(Color.GRAY);
                }
            }
        });
        return tf;
    }

    private JLabel createCategoryChip(String text) {
        JLabel chip = new JLabel(text, SwingConstants.CENTER);
        chip.setPreferredSize(new Dimension(text.length() * 10 + 20, 30));
        chip.setOpaque(false);
        chip.setForeground(Color.WHITE);
        chip.setFont(new Font("SansSerif", Font.PLAIN, 12));
        chip.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Border Rounded
        chip.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.WHITE, 1, true), // Fallback
            new EmptyBorder(5, 10, 5, 10)
        ));

        // Event Click Logic
        chip.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                // Reset semua chip lain (visual logic sederhana)
                Container parent = chip.getParent();
                for (Component c : parent.getComponents()) {
                    if (c instanceof JLabel) {
                        ((JLabel) c).setForeground(Color.WHITE);
                        ((JLabel) c).setOpaque(false);
                        c.repaint();
                    }
                }
                // Set chip ini aktif
                selectedCategory = text;
                chip.setOpaque(true);
                chip.setBackground(Color.WHITE);
                chip.setForeground(COL_GRADIENT_START);
            }
        });
        
        return chip;
    }

    // --- Panel Gradient Background ---
    class GradientPanel extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            int w = getWidth();
            int h = getHeight();
            GradientPaint gp = new GradientPaint(0, 0, COL_GRADIENT_START, w, h, COL_GRADIENT_END);
            g2d.setPaint(gp);
            g2d.fillRect(0, 0, w, h);
        }
    }

    // --- Database Logic ---
    private void saveToDatabase(String category) {
        String amountStr = txtAmount.getText().replace("Enter the amount (Rp)", "");
        String title = txtTitle.getText().replace("Type here for new title", "");
        
        if (amountStr.isEmpty() || category.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Amount and Category are required!");
            return;
        }

        try {
            double amount = Double.parseDouble(amountStr);
            Connection conn = DatabaseConfig.getConnection();
            
            String sql = "INSERT INTO transactions (user_id, transaction_date, description, category, type, amount) VALUES (?, ?, ?, ?, ?, ?)";
            PreparedStatement p = conn.prepareStatement(sql);
            
            // PERUBAHAN PENTING: Gunakan ID dari Session
            p.setInt(1, UserSession.getUserId()); 
            
            p.setDate(2, Date.valueOf(LocalDate.now()));
            p.setString(3, title.isEmpty() ? category : title);
            p.setString(4, category);
            p.setString(5, this.type);
            p.setDouble(6, amount);
            p.executeUpdate();
            conn.close();
            
            JOptionPane.showMessageDialog(this, "Data Saved Successfully!");
            backToDashboard();
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void backToDashboard() {
        new DashboardFrame().setVisible(true);
        this.dispose();
    }
}
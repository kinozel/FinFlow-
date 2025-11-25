package finflow;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class TransactionForm extends JFrame {
    
    private String type; // "Income" atau "Expense"
    private String selectedCategory = ""; 
    private JTextField txtAmount, txtTitle, txtDesc, txtNewCat;
    private JLabel lblDate, lblTime;

    // Warna dari desain
    private final Color COL_GRADIENT_START = new Color(20, 40, 160); 
    private final Color COL_GRADIENT_END = new Color(10, 20, 100);   
    
    public TransactionForm(String type) {
        this.type = type;
        
        setTitle("Add " + type);
        setExtendedState(JFrame.MAXIMIZED_BOTH); // Full Screen
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        // Gunakan Custom Panel Gradient dengan GridBagLayout sebagai container utama
        GradientPanel mainPanel = new GradientPanel();
        mainPanel.setLayout(new GridBagLayout());
        setContentPane(mainPanel);

        // --- GridBagConstraints Setup ---
        GridBagConstraints gbc = new GridBagConstraints();
        
        // =========================================
        // 1. HEADER (BACK BUTTON & TITLE) - Top Left
        // =========================================
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 0));
        headerPanel.setOpaque(false);
        
        JLabel btnBack = new JLabel("<");
        btnBack.setFont(new Font("SansSerif", Font.BOLD, 30));
        btnBack.setForeground(Color.WHITE);
        btnBack.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnBack.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { backToDashboard(); }
        });
        
        JLabel lblTitle = new JLabel("Add " + type);
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 28));
        lblTitle.setForeground(Color.WHITE);
        
        headerPanel.add(btnBack);
        headerPanel.add(lblTitle);

        gbc.gridx = 0; 
        gbc.gridy = 0;
        gbc.weightx = 1.0; 
        gbc.weighty = 0.0; // Jangan ambil ruang vertikal berlebih
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        gbc.insets = new Insets(30, 30, 0, 0); // Margin atas kiri
        mainPanel.add(headerPanel, gbc);

        // =========================================
        // 2. FORM CONTAINER (CENTER)
        // =========================================
        // Panel transparan untuk menampung inputan agar rapi di tengah
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        
        GridBagConstraints fGbc = new GridBagConstraints();
        fGbc.insets = new Insets(10, 0, 10, 0); // Jarak antar elemen form
        fGbc.fill = GridBagConstraints.HORIZONTAL;
        fGbc.gridx = 0;

        // --- Date & Time Row ---
        JPanel dateTimePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        dateTimePanel.setOpaque(false);
        
        String todayDate = LocalDate.now().format(DateTimeFormatter.ofPattern("EEE, dd MMM yyyy"));
        lblDate = createRoundedLabel(todayDate, 300, 45);
        
        String nowTime = LocalTime.now().format(DateTimeFormatter.ofPattern("HH.mm"));
        lblTime = createRoundedLabel(nowTime, 100, 45);
        
        dateTimePanel.add(lblDate);
        dateTimePanel.add(lblTime);
        
        fGbc.gridy = 0;
        formPanel.add(dateTimePanel, fGbc);

        // --- Input: Amount ---
        txtAmount = createRoundedTextField("Enter the amount (Rp)", 420, 45);
        fGbc.gridy++;
        formPanel.add(txtAmount, fGbc);

        // --- Input: Title ---
        txtTitle = createRoundedTextField("Type here for new title", 420, 45);
        fGbc.gridy++;
        formPanel.add(txtTitle, fGbc);

        // --- Category Label ---
        JLabel lblCatTitle = new JLabel("Select Category:");
        lblCatTitle.setForeground(Color.WHITE);
        lblCatTitle.setFont(new Font("SansSerif", Font.PLAIN, 14));
        fGbc.gridy++;
        fGbc.insets = new Insets(20, 10, 5, 0); // Sedikit jarak extra
        formPanel.add(lblCatTitle, fGbc);

        // --- Category Chips ---
        JPanel categoryPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        categoryPanel.setOpaque(false);
        categoryPanel.setPreferredSize(new Dimension(420, 100)); // Batasi lebar agar wrap

        String[] categories = type.equals("Income") ? 
            new String[]{"Gaji Bulanan", "Jualan", "Freelance", "Investasi"} : 
            new String[]{"Makanan", "Listrik", "Belanja", "Jajan", "Bensin", "Pulsa"};

        for (String cat : categories) {
            categoryPanel.add(createCategoryChip(cat));
        }
        
        fGbc.gridy++;
        fGbc.insets = new Insets(0, 0, 10, 0);
        formPanel.add(categoryPanel, fGbc);

        // --- Input: Custom Category ---
        txtNewCat = createRoundedTextField("Type here for new category", 420, 45);
        fGbc.gridy++;
        formPanel.add(txtNewCat, fGbc);

        // --- Input: Description ---
        txtDesc = createRoundedTextField("Description (optional)", 420, 45);
        fGbc.gridy++;
        formPanel.add(txtDesc, fGbc);

        // --- Save Button ---
        JButton btnSave = new JButton("Save Data");
        btnSave.setPreferredSize(new Dimension(150, 45));
        btnSave.setBackground(Color.WHITE);
        btnSave.setForeground(COL_GRADIENT_START);
        btnSave.setFont(new Font("SansSerif", Font.BOLD, 16));
        btnSave.setFocusPainted(false);
        btnSave.setBorder(BorderFactory.createEmptyBorder());
        btnSave.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnSave.addActionListener(e -> {
            String finalCat = txtNewCat.getText().equals("Type here for new category") || txtNewCat.getText().isEmpty() 
                              ? selectedCategory : txtNewCat.getText();
            saveToDatabase(finalCat);
        });

        // Panel tombol agar bisa ditaruh di kanan/tengah
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnPanel.setOpaque(false);
        btnPanel.add(btnSave);
        
        fGbc.gridy++;
        fGbc.insets = new Insets(20, 0, 0, 0);
        formPanel.add(btnPanel, fGbc);

        // =========================================
        // ADD FORM TO MAIN PANEL (CENTERED)
        // =========================================
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0; // Ambil sisa ruang vertikal agar ke tengah
        gbc.fill = GridBagConstraints.NONE; // Jangan stretch panel formnya
        gbc.anchor = GridBagConstraints.CENTER; // Taruh di tengah layar
        gbc.insets = new Insets(0, 0, 0, 0);
        
        // Dekorasi Wallet (Opsional, ditaruh di panel samping form jika mau, 
        // tapi untuk responsif lebih aman digabung atau disederhanakan)
        JPanel contentContainer = new JPanel(new FlowLayout(FlowLayout.CENTER, 50, 0));
        contentContainer.setOpaque(false);
        contentContainer.add(formPanel);
        
        // Tambahkan Wallet Deco di sebelah kanan form
        contentContainer.add(createWalletDeco());

        mainPanel.add(contentContainer, gbc);
    }

    // --- Helper UI Components ---

    private JPanel createWalletDeco() {
        JPanel walletDeco = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 255, 255, 50)); // Putih transparan
                g2.fillRoundRect(0, 0, 140, 100, 20, 20);
                g2.setColor(new Color(255, 255, 255, 100));
                g2.fillOval(100, 40, 20, 20); 
            }
        };
        walletDeco.setOpaque(false);
        walletDeco.setPreferredSize(new Dimension(150, 110));
        return walletDeco;
    }

    private JLabel createRoundedLabel(String text, int w, int h) {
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
        l.setPreferredSize(new Dimension(w, h)); // Gunakan PreferredSize
        l.setForeground(COL_GRADIENT_START);
        l.setFont(new Font("SansSerif", Font.BOLD, 14));
        return l;
    }

    private JTextField createRoundedTextField(String placeholder, int w, int h) {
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
        tf.setPreferredSize(new Dimension(w, h)); // Gunakan PreferredSize
        tf.setOpaque(false);
        tf.setBorder(new EmptyBorder(0, 15, 0, 15)); 
        tf.setForeground(Color.GRAY);
        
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
        // Ukuran dinamis berdasarkan panjang teks
        chip.setPreferredSize(new Dimension(text.length() * 10 + 30, 35));
        chip.setOpaque(false);
        chip.setForeground(Color.WHITE);
        chip.setFont(new Font("SansSerif", Font.PLAIN, 12));
        chip.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        chip.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.WHITE, 1, true), 
            new EmptyBorder(5, 10, 5, 10)
        ));

        chip.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                Container parent = chip.getParent();
                for (Component c : parent.getComponents()) {
                    if (c instanceof JLabel) {
                        ((JLabel) c).setForeground(Color.WHITE);
                        ((JLabel) c).setOpaque(false);
                        c.repaint();
                    }
                }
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
            
            // PERBAIKAN: Gunakan UserSession agar dinamis sesuai user login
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
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void backToDashboard() {
        new DashboardFrame().setVisible(true);
        this.dispose();
    }
}
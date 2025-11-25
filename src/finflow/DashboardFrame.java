package finflow;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.sql.*;

public class DashboardFrame extends JFrame {
    
    private DefaultTableModel model;
    private JLabel lblTotalBalance, lblTotalIncome, lblTotalExpense, lblSummaryBalance;
    private JPanel mainContentPanel; 
    
    // Komponen FAB
    private JButton btnFab, btnIncomeOpt, btnExpenseOpt;
    private boolean isFabOpen = false;

    public DashboardFrame() {
        setTitle("FinFlow Dashboard");
        setExtendedState(JFrame.MAXIMIZED_BOTH); // Fullscreen
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        
        // Gunakan BorderLayout untuk Frame utama
        setLayout(new BorderLayout()); 
        getContentPane().setBackground(StyleComponents.PRIMARY_BLUE);

        // 1. Init Sidebar (Kiri)
        initSidebar();

        // 2. Init Main Content (Tengah - Kanan)
        initMainContent();

        // 3. Init Floating Buttons (Layer paling atas)
        initFloatingButtons();

        // Listener agar posisi FAB selalu update saat window di-resize
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                updateFabPosition();
            }
        });

        // Load Data
        refreshData();
    }

    // ==========================================
    // 1. SIDEBAR (Full Height di Kiri)
    // ==========================================
    private void initSidebar() {
        StyleComponents.RoundedPanel sidebar = new StyleComponents.RoundedPanel(20, Color.WHITE);
        // Sidebar lebar fix 260px, tinggi mengikuti layar
        sidebar.setPreferredSize(new Dimension(260, 0)); 
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(30, 20, 30, 20)); // Margin dalam

        JLabel menuLabel = new JLabel("Main Menu");
        menuLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        menuLabel.setForeground(Color.GRAY);
        menuLabel.setAlignmentX(Component.LEFT_ALIGNMENT); 
        sidebar.add(menuLabel);
        sidebar.add(Box.createVerticalStrut(30)); // Spasi

        // Tombol Navigasi
        addSidebarButton(sidebar, "Saving Goal", StyleComponents.PRIMARY_BLUE, e -> {
            new SavingsFrame().setVisible(true);
            dispose();
        });
        
        addSidebarButton(sidebar, "Monthly Report", StyleComponents.PRIMARY_BLUE, e -> {
            new FinFlowReports().setVisible(true);
            dispose();
        });

        sidebar.add(Box.createVerticalGlue()); // Spacer ke bawah

        addSidebarButton(sidebar, "Log Out", StyleComponents.ACCENT_RED, e -> {
            int confirm = JOptionPane.showConfirmDialog(this, "Yakin ingin keluar?", "Logout", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                UserSession.clear(); // Hapus sesi
                new LoginFrame().setVisible(true);
                dispose();
            }
        });

        // Container sidebar agar ada jarak dari tepi kiri
        JPanel sidebarContainer = new JPanel(new BorderLayout());
        sidebarContainer.setOpaque(false);
        sidebarContainer.setBorder(new EmptyBorder(20, 20, 20, 10)); 
        sidebarContainer.add(sidebar, BorderLayout.CENTER);
        
        add(sidebarContainer, BorderLayout.WEST);
    }

    private void addSidebarButton(JPanel panel, String text, Color color, java.awt.event.ActionListener action) {
        JButton btn = new StyleComponents.RoundedButton(text, color);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45)); 
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.addActionListener(action);
        panel.add(btn);
        panel.add(Box.createVerticalStrut(15)); 
    }

    // ==========================================
    // 2. MAIN CONTENT (Balance, Table, Summary)
    // ==========================================
    private void initMainContent() {
        mainContentPanel = new JPanel(new GridBagLayout());
        mainContentPanel.setOpaque(false);
        
        // PENTING: Margin bawah (bottom) diset 90px agar ada ruang kosong untuk tombol FAB
        mainContentPanel.setBorder(new EmptyBorder(20, 10, 90, 20)); 

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH; 
        gbc.insets = new Insets(0, 0, 15, 0); 
        gbc.gridx = 0; 
        gbc.weightx = 1.0; 

        // --- A. TITLE HEADER ---
        gbc.gridy = 0;
        gbc.weighty = 0; 
        JLabel dashTitle = new JLabel("Dashboard");
        dashTitle.setForeground(Color.WHITE);
        dashTitle.setFont(new Font("SansSerif", Font.BOLD, 28));
        dashTitle.setBorder(new EmptyBorder(0, 5, 10, 0));
        mainContentPanel.add(dashTitle, gbc);

        // --- B. BALANCE CARD (Top) ---
        gbc.gridy = 1;
        gbc.weighty = 0; 
        mainContentPanel.add(createBalanceCard(), gbc);

        // --- C. TABLE CARD (Middle - Expandable) ---
        gbc.gridy = 2;
        gbc.weighty = 1.0; // Tabel mengisi sisa ruang
        mainContentPanel.add(createTableCard(), gbc);

        // --- D. SUMMARY CARD (Bottom) ---
        gbc.gridy = 3;
        gbc.weighty = 0; 
        gbc.insets = new Insets(0, 0, 0, 0); 
        mainContentPanel.add(createSummaryCard(), gbc);

        add(mainContentPanel, BorderLayout.CENTER);
    }

    private JPanel createBalanceCard() {
        StyleComponents.RoundedPanel p = new StyleComponents.RoundedPanel(20, Color.WHITE);
        p.setLayout(new BorderLayout());
        p.setBorder(new EmptyBorder(20, 30, 20, 30));
        p.setPreferredSize(new Dimension(0, 100)); 

        JLabel lblBalTitle = new JLabel("Total Balance Available");
        lblBalTitle.setFont(new Font("SansSerif", Font.PLAIN, 18));
        lblBalTitle.setForeground(Color.GRAY);
        
        lblTotalBalance = new JLabel("Rp 0");
        lblTotalBalance.setFont(new Font("SansSerif", Font.BOLD, 36));
        lblTotalBalance.setForeground(StyleComponents.PRIMARY_BLUE);
        lblTotalBalance.setHorizontalAlignment(SwingConstants.RIGHT);

        p.add(lblBalTitle, BorderLayout.WEST);
        p.add(lblTotalBalance, BorderLayout.EAST);
        return p;
    }

    private JPanel createTableCard() {
        StyleComponents.RoundedPanel p = new StyleComponents.RoundedPanel(20, Color.WHITE);
        p.setLayout(new BorderLayout());
        p.setBorder(new EmptyBorder(10, 20, 10, 20));

        JLabel lblTableTitle = new JLabel("Recent Transactions");
        lblTableTitle.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblTableTitle.setForeground(StyleComponents.PRIMARY_BLUE);
        lblTableTitle.setBorder(new EmptyBorder(10, 0, 10, 0));
        p.add(lblTableTitle, BorderLayout.NORTH);

        String[] columns = {"Date", "Description", "Category", "Type", "Amount"};
        model = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        
        JTable table = new JTable(model);
        table.setRowHeight(40);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 14));
        table.getTableHeader().setBackground(Color.WHITE);
        table.getTableHeader().setForeground(Color.GRAY);
        table.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(230,230,230)));
        table.setDefaultRenderer(Object.class, new StyleComponents.CustomTableRenderer());
        
        table.setFillsViewportHeight(true); 

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(Color.WHITE);
        
        p.add(scrollPane, BorderLayout.CENTER);
        return p;
    }

    private JPanel createSummaryCard() {
        StyleComponents.RoundedPanel p = new StyleComponents.RoundedPanel(20, Color.WHITE);
        p.setLayout(new GridLayout(1, 3, 20, 0)); 
        p.setBorder(new EmptyBorder(15, 0, 15, 0)); 
        p.setPreferredSize(new Dimension(0, 100)); // Tinggi fix 100px

        lblTotalIncome = new JLabel("0");
        lblTotalExpense = new JLabel("0");
        lblSummaryBalance = new JLabel("0");

        p.add(createSummaryItem("Income", lblTotalIncome, StyleComponents.GREEN_INCOME));
        p.add(createSummaryItem("Expenses", lblTotalExpense, StyleComponents.ACCENT_RED));
        p.add(createSummaryItem("Balance", lblSummaryBalance, StyleComponents.PRIMARY_BLUE));
        return p;
    }

    private JPanel createSummaryItem(String title, JLabel labelVal, Color color) {
        JPanel p = new JPanel(new GridLayout(2, 1));
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(5, 30, 5, 0)); 
        
        JLabel t = new JLabel(title);
        t.setFont(new Font("SansSerif", Font.PLAIN, 14));
        t.setForeground(Color.GRAY);
        
        labelVal.setFont(new Font("SansSerif", Font.BOLD, 22));
        labelVal.setForeground(color);
        
        p.add(t); p.add(labelVal);
        return p;
    }

    // ==========================================
    // 3. FLOATING ACTION BUTTON (FAB)
    // ==========================================
    private void initFloatingButtons() {
        int optW = 160;
        int optH = 40;

        // --- Tombol Opsi: Expense (Merah) ---
        btnExpenseOpt = new StyleComponents.RoundedButton("Expense (-)", StyleComponents.ACCENT_RED);
        btnExpenseOpt.setSize(optW, optH);
        btnExpenseOpt.setVisible(false);
        btnExpenseOpt.addActionListener(e -> {
            new TransactionForm("Expense").setVisible(true);
            dispose();
        });
        getLayeredPane().add(btnExpenseOpt, JLayeredPane.PALETTE_LAYER);

        // --- Tombol Opsi: Income (Hijau) ---
        btnIncomeOpt = new StyleComponents.RoundedButton("Income (+)", StyleComponents.GREEN_INCOME);
        btnIncomeOpt.setSize(optW, optH);
        btnIncomeOpt.setVisible(false);
        btnIncomeOpt.addActionListener(e -> {
            new TransactionForm("Income").setVisible(true);
            dispose();
        });
        getLayeredPane().add(btnIncomeOpt, JLayeredPane.PALETTE_LAYER);

        // --- Tombol Utama (+) ---
        // Warna biru muda sesuai gambar: (100, 180, 255)
        btnFab = new StyleComponents.RoundedButton("+", new Color(100, 180, 255));
        btnFab.setFont(new Font("SansSerif", Font.BOLD, 30));
        btnFab.setSize(60, 60);
        btnFab.addActionListener(e -> toggleFab());
        getLayeredPane().add(btnFab, JLayeredPane.PALETTE_LAYER);
    }

    // Hitung ulang posisi FAB saat layar di-resize
    private void updateFabPosition() {
        int frameWidth = getWidth();
        int frameHeight = getHeight();
        int sidebarWidth = 260; // Ukuran sidebar fix

        // 1. Hitung Posisi X (Horizontal)
        // Agar FAB ada di TENGAH area konten (bukan tengah layar total)
        int fabWidth = 60;
        int contentCenter = sidebarWidth + ((frameWidth - sidebarWidth) / 2);
        int fabX = contentCenter - (fabWidth / 2);

        // 2. Hitung Posisi Y (Vertikal)
        // Letakkan di area footer biru (bawah summary card).
        // Karena margin bawah konten tadi 90px, kita taruh tombol di sekitar 85px dari bawah.
        int fabY = frameHeight - 110; 

        // Set Lokasi
        if(btnFab != null) btnFab.setLocation(fabX, fabY);
        
        // Atur posisi tombol overlay relatif terhadap FAB
        int optWidth = 160; 
        int optX = contentCenter - (optWidth / 2); // Center terhadap konten

        if(btnIncomeOpt != null) btnIncomeOpt.setLocation(optX, fabY - 50);
        if(btnExpenseOpt != null) btnExpenseOpt.setLocation(optX, fabY - 100);
    }

    private void toggleFab() {
        isFabOpen = !isFabOpen;
        btnIncomeOpt.setVisible(isFabOpen);
        btnExpenseOpt.setVisible(isFabOpen);
        if(isFabOpen) btnFab.setText("x");
        else btnFab.setText("+");
    }

    // ==========================================
    // DATA LOADING
    // ==========================================
    private void refreshData() {
        model.setRowCount(0);
        double totalBal = 0;
        double totalInc = 0;
        double totalExp = 0;

        try {
            Connection conn = DatabaseConfig.getConnection();
            String sql = "SELECT * FROM transactions WHERE user_id = ? ORDER BY transaction_date DESC";
            PreparedStatement p = conn.prepareStatement(sql);
            p.setInt(1, UserSession.getUserId());
            
            ResultSet rs = p.executeQuery();
            while(rs.next()) {
                String type = rs.getString("type");
                double amt = rs.getDouble("amount");
                
                if(type.equals("Income")) {
                    totalBal += amt;
                    totalInc += amt;
                } else {
                    totalBal -= amt;
                    totalExp += amt;
                }

                model.addRow(new Object[]{
                    rs.getDate("transaction_date"),
                    rs.getString("description"),
                    rs.getString("category"),
                    type,
                    (type.equals("Expense") ? "- " : "+ ") + String.format("%,.0f", amt)
                });
            }
            
            lblTotalBalance.setText("Rp " + String.format("%,.0f", totalBal));
            lblTotalIncome.setText(String.format("%,.0f", totalInc));
            lblTotalExpense.setText(String.format("%,.0f", totalExp));
            lblSummaryBalance.setText(String.format("%,.0f", totalBal));

            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
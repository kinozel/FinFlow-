package finflow;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;

public class DashboardFrame extends JFrame {
    
    private DefaultTableModel model;
    // Tambahkan lblSummaryBalance untuk bagian bawah
    private JLabel lblTotalBalance, lblTotalIncome, lblTotalExpense, lblSummaryBalance;
    
    // Komponen FAB (Floating Action Button)
    private JButton btnFab, btnIncomeOpt, btnExpenseOpt;
    private boolean isFabOpen = false;

    public DashboardFrame() {
        setTitle("FinFlow Dashboard");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        getContentPane().setBackground(StyleComponents.PRIMARY_BLUE);
        setLayout(null); 

        initSidebar();
        initBalanceCard();
        initTableCard();
        initSummaryCard();
        initFloatingButtons(); // Setup tombol plus dan overlay

        // Header Title
        JLabel dashTitle = new JLabel("Dashboard");
        dashTitle.setForeground(Color.WHITE);
        dashTitle.setFont(new Font("SansSerif", Font.BOLD, 24));
        dashTitle.setBounds(40, 30, 200, 30);
        add(dashTitle);
        
        // Refresh Data Awal
        refreshData();
    }

    private void initSidebar() {
        StyleComponents.RoundedPanel sidebar = new StyleComponents.RoundedPanel(20, Color.WHITE);
        sidebar.setBounds(30, 80, 250, 600);
        sidebar.setLayout(null);

        JLabel menuLabel = new JLabel("Main Menu");
        menuLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        menuLabel.setForeground(Color.GRAY);
        menuLabel.setBounds(30, 30, 150, 30);
        sidebar.add(menuLabel);

        JButton btnSaving = new StyleComponents.RoundedButton("Saving Goal", StyleComponents.PRIMARY_BLUE);
        btnSaving.setBounds(25, 80, 200, 40);
        btnSaving.addActionListener(e -> {
            new SavingsFrame().setVisible(true);
            dispose(); 
        });
        sidebar.add(btnSaving);

        JButton btnReport = new StyleComponents.RoundedButton("Monthly Report", StyleComponents.PRIMARY_BLUE);
        btnReport.setBounds(25, 130, 200, 40);
        btnReport.addActionListener(e -> {
             new FinFlowReports().setVisible(true); 
             dispose(); 
        });
        sidebar.add(btnReport);

        JButton btnExit = new StyleComponents.RoundedButton("Log Out", StyleComponents.ACCENT_RED);
        btnExit.setBounds(25, 530, 200, 40);
        btnExit.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this, "Yakin ingin keluar?", "Logout", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                new LoginFrame().setVisible(true);
                dispose();
            }
        });
        sidebar.add(btnExit);

        add(sidebar);
    }

    private void initBalanceCard() {
        StyleComponents.RoundedPanel balanceCard = new StyleComponents.RoundedPanel(20, Color.WHITE);
        balanceCard.setBounds(310, 80, 950, 80);
        balanceCard.setLayout(new BorderLayout());
        
        JLabel lblBalTitle = new JLabel("  Total Balance Available");
        lblBalTitle.setFont(new Font("SansSerif", Font.PLAIN, 16));
        lblBalTitle.setForeground(Color.GRAY);
        
        lblTotalBalance = new JLabel("Rp 0  ");
        lblTotalBalance.setFont(new Font("SansSerif", Font.BOLD, 32));
        lblTotalBalance.setForeground(StyleComponents.PRIMARY_BLUE);

        balanceCard.add(lblBalTitle, BorderLayout.WEST);
        balanceCard.add(lblTotalBalance, BorderLayout.EAST);
        add(balanceCard);
    }

    private void initTableCard() {
        StyleComponents.RoundedPanel tableCard = new StyleComponents.RoundedPanel(20, Color.WHITE);
        tableCard.setBounds(310, 180, 950, 400);
        tableCard.setLayout(new BorderLayout());

        JLabel lblTableTitle = new JLabel(" Recent Transactions");
        lblTableTitle.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblTableTitle.setForeground(StyleComponents.PRIMARY_BLUE);
        lblTableTitle.setBorder(new EmptyBorder(15, 15, 10, 10));
        tableCard.add(lblTableTitle, BorderLayout.NORTH);

        // Setup Tabel
        String[] columns = {"Date", "Description", "Category", "Type", "Amount"};
        model = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) { return false; } // Readonly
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

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(Color.WHITE);
        tableCard.add(scrollPane, BorderLayout.CENTER);
        
        add(tableCard);
    }

    // --- BAGIAN YANG DIUBAH: Financial Health -> Balance ---
    private void initSummaryCard() {
        StyleComponents.RoundedPanel summaryCard = new StyleComponents.RoundedPanel(20, Color.WHITE);
        summaryCard.setBounds(310, 600, 950, 100); 
        summaryCard.setLayout(new GridLayout(1, 3));

        lblTotalIncome = new JLabel("0");
        lblTotalExpense = new JLabel("0");
        lblSummaryBalance = new JLabel("0"); // Label baru untuk Balance di bawah

        summaryCard.add(createSummaryPanel("Income This Month", lblTotalIncome, StyleComponents.GREEN_INCOME));
        summaryCard.add(createSummaryPanel("Expense This Month", lblTotalExpense, StyleComponents.ACCENT_RED));
        // Ganti Health dengan Balance, pakai warna Biru Utama
        summaryCard.add(createSummaryPanel("Ending Balance", lblSummaryBalance, StyleComponents.PRIMARY_BLUE));

        add(summaryCard);
    }

    private JPanel createSummaryPanel(String title, JLabel labelVal, Color color) {
        JPanel p = new JPanel(new GridLayout(2, 1));
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(20, 30, 10, 0));
        
        JLabel t = new JLabel(title);
        t.setFont(new Font("SansSerif", Font.PLAIN, 14));
        t.setForeground(Color.GRAY);
        
        labelVal.setFont(new Font("SansSerif", Font.BOLD, 22));
        labelVal.setForeground(color);
        
        p.add(t); p.add(labelVal);
        return p;
    }

    // ==========================================
    // LOGIKA FAB
    // ==========================================
    private void initFloatingButtons() {
        // --- Tombol Opsi: Expense (Merah) ---
        btnExpenseOpt = new StyleComponents.RoundedButton("Expense (-)", StyleComponents.ACCENT_RED);
        btnExpenseOpt.setBounds(700, 600, 160, 40); 
        btnExpenseOpt.setVisible(false);
        btnExpenseOpt.addActionListener(e -> {
            new TransactionForm("Expense").setVisible(true); 
            this.dispose(); 
        });
        
        getLayeredPane().add(btnExpenseOpt, JLayeredPane.PALETTE_LAYER); 

        // --- Tombol Opsi: Income (Hijau) ---
        btnIncomeOpt = new StyleComponents.RoundedButton("Income (+)", StyleComponents.GREEN_INCOME);
        btnIncomeOpt.setBounds(700, 650, 160, 40); 
        btnIncomeOpt.setVisible(false);
        btnIncomeOpt.addActionListener(e -> {
            new TransactionForm("Income").setVisible(true); 
            this.dispose(); 
        });
        
        getLayeredPane().add(btnIncomeOpt, JLayeredPane.PALETTE_LAYER);

        // --- Tombol Utama (+) ---
        btnFab = new StyleComponents.RoundedButton("+", new Color(100, 149, 237));
        btnFab.setFont(new Font("SansSerif", Font.BOLD, 30));
        btnFab.setBounds(750, 700, 60, 60); 
        btnFab.addActionListener(e -> toggleFab());
        
        getLayeredPane().add(btnFab, JLayeredPane.PALETTE_LAYER);
    }
    
    private void toggleFab() {
        isFabOpen = !isFabOpen;
        btnIncomeOpt.setVisible(isFabOpen);
        btnExpenseOpt.setVisible(isFabOpen);
        
        if(isFabOpen) btnFab.setText("x");
        else btnFab.setText("+");
    }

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
            
            // Update Label UI
            lblTotalBalance.setText("Rp " + String.format("%,.0f", totalBal));
            
            // Bagian Bawah:
            lblTotalIncome.setText(String.format("%,.0f", totalInc));
            lblTotalExpense.setText(String.format("%,.0f", totalExp));
            
            // Update Balance di Summary Card Bawah juga
            lblSummaryBalance.setText(String.format("%,.0f", totalBal)); 

            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
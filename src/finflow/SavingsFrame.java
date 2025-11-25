package finflow;

import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;

public class SavingsFrame extends JFrame {

    // --- Konstanta ---
    private static final String FONT_FAMILY = "Calibri";
    private static final Color PRIMARY_BG_COLOR = new Color(39, 9, 193); 
    private static final Color SECONDARY_BG_COLOR = new Color(50, 20, 200);
    private static final Color TABLE_HEADER_COLOR = new Color(30, 10, 150); // Warna header tabel sedikit lebih gelap

    // Komponen UI Global
    private JLabel balanceLabel;
    private JTable transactionTable; // Ganti Panel List dengan Tabel
    private DefaultTableModel tableModel;

    // --- Custom Rounded Button (Tetap Sama) ---
    private class RoundedButton extends JButton {
        public RoundedButton(String text) {
            super(text);
            setContentAreaFilled(false);
            setFocusPainted(false);
            setPreferredSize(new Dimension(60, 60)); 
            setForeground(Color.WHITE); 
            setFont(new Font(FONT_FAMILY, Font.BOLD, 36)); 
            setVerticalAlignment(SwingConstants.CENTER);
            setHorizontalAlignment(SwingConstants.CENTER);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (getModel().isArmed()) {
                g2.setColor(new Color(255, 255, 255, 120)); 
            } else {
                g2.setColor(new Color(255, 255, 255, 80)); 
            }
            g2.fillOval(0, 0, getSize().width - 1, getSize().height - 1);
            g2.dispose();
            super.paintComponent(g);
        }

        Shape shape;
        @Override
        public boolean contains(int x, int y) {
            if (shape == null || !shape.getBounds().equals(getBounds())) {
                shape = new Ellipse2D.Float(0, 0, getWidth(), getHeight());
            }
            return shape.contains(x, y);
        }
    }

    // --- Konstruktor Utama ---
    public SavingsFrame() {
        setTitle("Pocket Detail");
        setExtendedState(JFrame.MAXIMIZED_BOTH); 
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout()); 
        getContentPane().setBackground(PRIMARY_BG_COLOR); 

        // 1. Header (Tombol Back & Judul)
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 10));
        headerPanel.setBackground(PRIMARY_BG_COLOR);
        
        JLabel backLabel = new JLabel("<");
        backLabel.setForeground(Color.WHITE);
        backLabel.setFont(new Font(FONT_FAMILY, Font.BOLD, 30));
        backLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backLabel.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                new DashboardFrame().setVisible(true);
                dispose();
            }
        });
        
        JLabel pocketDetailLabel = new JLabel("Pocket Detail");
        pocketDetailLabel.setForeground(Color.WHITE);
        pocketDetailLabel.setFont(new Font(FONT_FAMILY, Font.BOLD, 20));
        
        headerPanel.add(backLabel);
        headerPanel.add(pocketDetailLabel);
        add(headerPanel, BorderLayout.NORTH);
        
        // --- Scroll Pane Konten Utama ---
        JPanel mainContentPanel = new JPanel();
        mainContentPanel.setBackground(PRIMARY_BG_COLOR);
        mainContentPanel.setLayout(new BoxLayout(mainContentPanel, BoxLayout.Y_AXIS)); 
        
        // --- Bagian Detail Saldo ---
        JPanel savingsDetailPanel = new JPanel();
        savingsDetailPanel.setBackground(PRIMARY_BG_COLOR); 
        savingsDetailPanel.setLayout(new GridBagLayout()); 
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 0, 5, 0);

        // Icon Tas Uang
        JLabel bagIconLabel = new JLabel("<html><font size='+8'>&#36;</font></html>"); 
        bagIconLabel.setForeground(Color.WHITE);
        bagIconLabel.setFont(new Font(FONT_FAMILY, Font.BOLD, 60)); 
        gbc.gridx = 0; gbc.gridy = 0;
        savingsDetailPanel.add(bagIconLabel, gbc);

        // Nama Pocket
        JLabel pocketNameLabel = new JLabel("My Savings");
        pocketNameLabel.setForeground(Color.WHITE);
        pocketNameLabel.setFont(new Font(FONT_FAMILY, Font.PLAIN, 28)); 
        gbc.gridy = 1; 
        savingsDetailPanel.add(pocketNameLabel, gbc);

        // Label Saldo (Dinamis)
        balanceLabel = new JLabel("Rp 0");
        balanceLabel.setForeground(Color.WHITE);
        balanceLabel.setFont(new Font(FONT_FAMILY, Font.BOLD, 50)); 
        gbc.gridy = 2; 
        savingsDetailPanel.add(balanceLabel, gbc);
        
        // Tombol Add Money Bulat
        RoundedButton addMoneyButton = new RoundedButton("+"); 
        JPanel addMoneyContainer = new JPanel();
        addMoneyContainer.setOpaque(false);
        addMoneyContainer.setLayout(new BoxLayout(addMoneyContainer, BoxLayout.Y_AXIS));
        
        addMoneyButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        addMoneyContainer.add(addMoneyButton);
        
        JLabel addMoneyText = new JLabel("Add Money", SwingConstants.CENTER);
        addMoneyText.setForeground(Color.WHITE);
        addMoneyText.setFont(new Font(FONT_FAMILY, Font.PLAIN, 14)); 
        addMoneyText.setAlignmentX(Component.CENTER_ALIGNMENT);
        addMoneyContainer.add(addMoneyText);
        
        gbc.gridy = 3; 
        gbc.insets = new Insets(40, 0, 0, 0); 
        savingsDetailPanel.add(addMoneyContainer, gbc); 

        savingsDetailPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainContentPanel.add(Box.createVerticalGlue()); 
        mainContentPanel.add(savingsDetailPanel);
        mainContentPanel.add(Box.createVerticalStrut(30)); 

        // --- Bagian Riwayat Transaksi (TABEL) ---
        JPanel historyHeaderPanel = new JPanel(new BorderLayout());
        historyHeaderPanel.setBackground(PRIMARY_BG_COLOR);
        historyHeaderPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        
        JLabel riwayatTransaksiLabel = new JLabel("Riwayat Transaksi", SwingConstants.LEFT);
        riwayatTransaksiLabel.setForeground(Color.WHITE);
        riwayatTransaksiLabel.setFont(new Font(FONT_FAMILY, Font.BOLD, 18)); 
        historyHeaderPanel.add(riwayatTransaksiLabel, BorderLayout.WEST);
        historyHeaderPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        historyHeaderPanel.setMaximumSize(new Dimension(1000, 40)); // Batasi lebar agar rapi
        mainContentPanel.add(historyHeaderPanel);

        // --- SETUP JTABLE ---
        String[] columnNames = {"Keterangan", "Tanggal", "Jumlah"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Agar tabel tidak bisa diedit user
            }
        };
        
        transactionTable = new JTable(tableModel);
        setupTableStyling(); // Panggil method styling khusus

        JScrollPane tableScrollPane = new JScrollPane(transactionTable);
        tableScrollPane.getViewport().setBackground(SECONDARY_BG_COLOR);
        tableScrollPane.setBorder(BorderFactory.createEmptyBorder());
        tableScrollPane.setMaximumSize(new Dimension(1000, 400)); // Batasi ukuran tabel agar tidak terlalu lebar
        tableScrollPane.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Wrapper agar ada padding di kiri kanan tabel
        JPanel tableWrapper = new JPanel();
        tableWrapper.setLayout(new BoxLayout(tableWrapper, BoxLayout.Y_AXIS));
        tableWrapper.setBackground(PRIMARY_BG_COLOR);
        tableWrapper.setBorder(BorderFactory.createEmptyBorder(0, 20, 20, 20));
        tableWrapper.add(tableScrollPane);
        
        mainContentPanel.add(tableWrapper);
        mainContentPanel.add(Box.createVerticalGlue()); 
        
        add(mainContentPanel, BorderLayout.CENTER); 

        // --- Event Listener Tombol Add Money ---
        addMoneyButton.addActionListener(e -> {
            new AddMoneyDialog(SavingsFrame.this).setVisible(true);
        });
        
        // Load data pertama kali saat dibuka
        loadDataFromDB();
        
        setVisible(true);
    }
    
    // --- METHOD CUSTOM STYLING TABEL ---
    private void setupTableStyling() {
        transactionTable.setBackground(SECONDARY_BG_COLOR);
        transactionTable.setForeground(Color.WHITE);
        transactionTable.setFont(new Font(FONT_FAMILY, Font.PLAIN, 14));
        transactionTable.setRowHeight(40); // Tinggi baris agar lega
        transactionTable.setShowGrid(false); // Hilangkan garis grid agar modern
        transactionTable.setIntercellSpacing(new Dimension(0, 0));
        transactionTable.setFillsViewportHeight(true);

        // Style Header Tabel
        JTableHeader header = transactionTable.getTableHeader();
        header.setBackground(TABLE_HEADER_COLOR);
        header.setForeground(Color.WHITE);
        header.setFont(new Font(FONT_FAMILY, Font.BOLD, 14));
        header.setBorder(BorderFactory.createEmptyBorder());
        
        // Custom Renderer untuk Warna & Alignment
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        
        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(JLabel.RIGHT);

        // Renderer Khusus Kolom Jumlah (Agar warna Hijau/Merah)
        DefaultTableCellRenderer amountRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                String text = (String) value;
                
                if (text.startsWith("+")) {
                    setForeground(new Color(100, 255, 100)); // Hijau cerah
                } else {
                    setForeground(Color.RED); // Merah
                }
                setHorizontalAlignment(JLabel.RIGHT);
                return c;
            }
        };

        // Terapkan Renderer ke Kolom
        transactionTable.getColumnModel().getColumn(0).setCellRenderer(new PaddingRenderer(10)); // Keterangan (Padding kiri)
        transactionTable.getColumnModel().getColumn(1).setCellRenderer(centerRenderer); // Tanggal (Tengah)
        transactionTable.getColumnModel().getColumn(2).setCellRenderer(amountRenderer); // Jumlah (Kanan & Warna)
        
        // Atur Lebar Kolom
        transactionTable.getColumnModel().getColumn(0).setPreferredWidth(300); // Keterangan lebih lebar
        transactionTable.getColumnModel().getColumn(1).setPreferredWidth(100);
        transactionTable.getColumnModel().getColumn(2).setPreferredWidth(150);
    }
    
    // Helper Class untuk memberi padding teks di tabel
    class PaddingRenderer extends DefaultTableCellRenderer {
        int padding = 10;
        public PaddingRenderer(int padding) { this.padding = padding; }
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setBorder(BorderFactory.createEmptyBorder(0, padding, 0, 0));
            setForeground(Color.WHITE); // Pastikan teks putih
            return this;
        }
    }
    
    // --- METHOD UNTUK LOAD DATA DARI DB ---
    public void loadDataFromDB() {
        tableModel.setRowCount(0); // Reset data tabel
        DecimalFormat df = new DecimalFormat("#,##0");
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd"); // Format tanggal

        try {
            Connection conn = DatabaseConfig.getConnection();
            
            // 1. Ambil Saldo Total
            PreparedStatement psBal = conn.prepareStatement("SELECT balance, id FROM savings_account WHERE user_id = ?");
            psBal.setInt(1, UserSession.getUserId());
            
            ResultSet rsBal = psBal.executeQuery();
            int savingsId = 0;
            if (rsBal.next()) {
                double bal = rsBal.getDouble("balance");
                savingsId = rsBal.getInt("id");
                balanceLabel.setText("Rp" + df.format(bal));
            }

            // 2. Ambil Riwayat Transaksi
            if (savingsId != 0) {
                String sqlHist = "SELECT * FROM savings_transactions WHERE savings_id = ? ORDER BY transaction_date DESC, id DESC";
                PreparedStatement psHist = conn.prepareStatement(sqlHist);
                psHist.setInt(1, savingsId);
                ResultSet rsHist = psHist.executeQuery();
                
                while(rsHist.next()) {
                    String desc = rsHist.getString("description");
                    double amt = rsHist.getDouble("amount");
                    String type = rsHist.getString("type");
                    java.sql.Date date = rsHist.getDate("transaction_date");
                    
                    String sign = type.equals("Deposit") ? "+" : "-";
                    String formattedAmount = sign + "Rp" + df.format(amt);
                    
                    // Masukkan data ke baris tabel
                    tableModel.addRow(new Object[]{
                        desc,
                        sdf.format(date),
                        formattedAmount
                    });
                }
            }

            conn.close();
            
        } catch (Exception e) {
            e.printStackTrace();
            balanceLabel.setText("Error");
        }
    }
}
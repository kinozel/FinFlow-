/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package finflow;

import java.awt.*;
import javax.swing.*;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

public class SavingsFrame extends JFrame {

    // --- Konstanta ---
    private static final String FONT_FAMILY = "Calibri";
    private static final Color PRIMARY_BG_COLOR = new Color(39, 9, 193); 
    private static final Color SECONDARY_BG_COLOR = new Color(50, 20, 200);

    // Komponen UI Global agar bisa diupdate
    private JLabel balanceLabel;
    private JPanel historyListPanel;

    // --- Custom Rounded Button ---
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

    // --- Panel Item Transaksi ---
    private class TransactionItemPanel extends JPanel {
        public TransactionItemPanel(String description, String amount, String date, Color amountColor) {
            setLayout(new BorderLayout(10, 5));
            setBackground(SECONDARY_BG_COLOR);
            setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));

            JLabel descLabel = new JLabel(description);
            descLabel.setForeground(Color.WHITE);
            descLabel.setFont(new Font(FONT_FAMILY, Font.BOLD, 14));
            
            JLabel amountLabel = new JLabel(amount);
            amountLabel.setForeground(amountColor);
            amountLabel.setFont(new Font(FONT_FAMILY, Font.BOLD, 14));
            amountLabel.setHorizontalAlignment(SwingConstants.RIGHT);

            JLabel dateLabel = new JLabel(date);
            dateLabel.setForeground(Color.LIGHT_GRAY);
            dateLabel.setFont(new Font(FONT_FAMILY, Font.PLAIN, 12));
            dateLabel.setHorizontalAlignment(SwingConstants.RIGHT);

            JPanel rightPanel = new JPanel(new GridLayout(2, 1));
            rightPanel.setOpaque(false);
            rightPanel.add(amountLabel);
            rightPanel.add(dateLabel);

            add(descLabel, BorderLayout.WEST);
            add(rightPanel, BorderLayout.EAST);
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
                new DashboardFrame().setVisible(true); // Kembali ke Dashboard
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
        JScrollPane mainScrollPane = new JScrollPane();
        mainScrollPane.getViewport().setBackground(PRIMARY_BG_COLOR);
        mainScrollPane.setBorder(BorderFactory.createEmptyBorder()); 
        mainScrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        JPanel mainContentPanel = new JPanel();
        mainContentPanel.setBackground(PRIMARY_BG_COLOR);
        mainContentPanel.setLayout(new BoxLayout(mainContentPanel, BoxLayout.Y_AXIS)); 
        mainScrollPane.setViewportView(mainContentPanel);
        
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
        mainContentPanel.add(Box.createVerticalStrut(50)); 

        // --- Bagian Riwayat Transaksi ---
        JPanel historyHeaderPanel = new JPanel(new BorderLayout());
        historyHeaderPanel.setBackground(PRIMARY_BG_COLOR);
        historyHeaderPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        
        JLabel riwayatTransaksiLabel = new JLabel("Riwayat Transaksi", SwingConstants.LEFT);
        riwayatTransaksiLabel.setForeground(Color.WHITE);
        riwayatTransaksiLabel.setFont(new Font(FONT_FAMILY, Font.BOLD, 18)); 
        historyHeaderPanel.add(riwayatTransaksiLabel, BorderLayout.WEST);
        historyHeaderPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainContentPanel.add(historyHeaderPanel);

        // Panel List Transaksi (Dinamis)
        historyListPanel = new JPanel();
        historyListPanel.setLayout(new BoxLayout(historyListPanel, BoxLayout.Y_AXIS));
        historyListPanel.setBackground(SECONDARY_BG_COLOR); 

        JPanel historyWrapperPanel = new JPanel(new BorderLayout());
        historyWrapperPanel.setBackground(PRIMARY_BG_COLOR);
        historyWrapperPanel.setBorder(BorderFactory.createEmptyBorder(0, 20, 20, 20)); 
        historyWrapperPanel.add(historyListPanel, BorderLayout.CENTER);
        historyWrapperPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        mainContentPanel.add(historyWrapperPanel);
        mainContentPanel.add(Box.createVerticalGlue()); 
        
        add(mainScrollPane, BorderLayout.CENTER); 

        // --- Event Listener Tombol Add Money ---
        addMoneyButton.addActionListener(e -> {
            new AddMoneyDialog(SavingsFrame.this).setVisible(true);
        });
        
        // Load data pertama kali saat dibuka
        loadDataFromDB();
        
        setVisible(true);
    }
    
    // --- METHOD UNTUK LOAD DATA DARI DB ---
    public void loadDataFromDB() {
        historyListPanel.removeAll(); // Bersihkan list lama
        DecimalFormat df = new DecimalFormat("#,##0");

        try {
            Connection conn = DatabaseConfig.getConnection();
            
            // 1. Ambil Saldo Total (Gunakan UserSession)
            PreparedStatement psBal = conn.prepareStatement("SELECT balance, id FROM savings_account WHERE user_id = ?");
            psBal.setInt(1, UserSession.getUserId()); // <-- GANTI INI
            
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
                    Color color = type.equals("Deposit") ? new Color(100, 255, 100) : Color.RED;
                    
                    historyListPanel.add(new TransactionItemPanel(
                        desc, 
                        sign + "Rp" + df.format(amt), 
                        date.toString(), 
                        color
                    ));
                    historyListPanel.add(Box.createVerticalStrut(2)); 
                }
            }

            conn.close();
            
            historyListPanel.revalidate();
            historyListPanel.repaint();
            
        } catch (Exception e) {
            e.printStackTrace();
            balanceLabel.setText("Error");
        }
    }
}
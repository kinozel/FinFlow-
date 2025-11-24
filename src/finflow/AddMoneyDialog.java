/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package finflow;

import java.awt.*;
import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;

// Definisi Konstanta Font Lokal
class AppConstants {
    public static final String FONT_FAMILY = "Calibri";
}

public class AddMoneyDialog extends JDialog {

    private JTextField amountField;
    private String currentInput = ""; 
    private DecimalFormat formatter; 
    private SavingsFrame parentFrame; // Referensi ke Frame induk untuk refresh

    public AddMoneyDialog(SavingsFrame parent) {
        super(parent, "Add Money", true); 
        this.parentFrame = parent; // Simpan referensi parent
        
        setSize(400, 500); 
        setLocationRelativeTo(parent); 
        setLayout(new BorderLayout(10, 10)); 
        setBackground(Color.WHITE);
        
        DecimalFormatSymbols symbols = new DecimalFormatSymbols();
        symbols.setGroupingSeparator('.');
        formatter = new DecimalFormat("#,##0", symbols);

        // --- Panel Atas (Judul) ---
        JLabel titleLabel = new JLabel("Add Money", SwingConstants.CENTER);
        titleLabel.setFont(new Font(AppConstants.FONT_FAMILY, Font.BOLD, 20));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        add(titleLabel, BorderLayout.NORTH);

        // --- Panel Tengah (Input Field dan Keypad) ---
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        // 1. Input Field
        amountField = new JTextField();
        amountField.setFont(new Font(AppConstants.FONT_FAMILY, Font.PLAIN, 30));
        amountField.setHorizontalAlignment(JTextField.RIGHT);
        amountField.setEditable(false); 
        amountField.setPreferredSize(new Dimension(360, 50));
        amountField.setMaximumSize(new Dimension(360, 50));
        amountField.setAlignmentX(Component.CENTER_ALIGNMENT);
        centerPanel.add(amountField);
        centerPanel.add(Box.createVerticalStrut(20));

        // 2. Keypad Panel
        JPanel keypadPanel = new JPanel(new GridLayout(4, 3, 5, 5)); 
        String[] buttons = {
            "1", "2", "3",
            "4", "5", "6",
            "7", "8", "9",
            "0", "000", "DEL" // Saya ubah ? jadi DEL agar lebih umum
        };

        ActionListener keypadListener = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String command = e.getActionCommand();
                if (command.equals("DEL")) {
                    if (currentInput.length() > 0) {
                        currentInput = currentInput.substring(0, currentInput.length() - 1);
                    }
                } else {
                    if (currentInput.length() < 12) {
                        currentInput += command;
                    }
                }
                updateAmountField();
            }
        };

        for (String text : buttons) {
            JButton button = new JButton(text);
            button.setFont(new Font(AppConstants.FONT_FAMILY, Font.BOLD, 18));
            button.setBackground(Color.LIGHT_GRAY);
            button.setForeground(Color.BLACK);
            button.setFocusPainted(false);
            button.addActionListener(keypadListener);
            keypadPanel.add(button);
        }
        keypadPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        centerPanel.add(keypadPanel);

        add(centerPanel, BorderLayout.CENTER);

        // --- Panel Bawah (Tombol Add Money) ---
        JPanel southPanel = new JPanel(new BorderLayout());
        southPanel.setBorder(BorderFactory.createEmptyBorder(0, 20, 20, 20));

        JButton addMoneyBtn = new JButton("Add Money");
        addMoneyBtn.setFont(new Font(AppConstants.FONT_FAMILY, Font.BOLD, 18));
        addMoneyBtn.setBackground(new Color(0, 100, 255)); 
        addMoneyBtn.setForeground(Color.WHITE);
        addMoneyBtn.setFocusPainted(false);
        addMoneyBtn.setPreferredSize(new Dimension(360, 50));

        addMoneyBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                processAddMoney();
            }
        });
        
        southPanel.add(addMoneyBtn, BorderLayout.CENTER);
        add(southPanel, BorderLayout.SOUTH);
        
        updateAmountField();
    }
    
    private void updateAmountField() {
        if (currentInput.isEmpty()) {
            amountField.setText("");
        } else {
            try {
                Long number = Long.parseLong(currentInput);
                amountField.setText(formatter.format(number));
            } catch (NumberFormatException ex) {
                amountField.setText(currentInput);
            }
        }
    }

    // --- LOGIKA DATABASE ---
    private void processAddMoney() {
        if (currentInput.isEmpty() || currentInput.equals("0")) {
             JOptionPane.showMessageDialog(this, "Masukkan jumlah uang yang valid.", "Perhatian", JOptionPane.WARNING_MESSAGE);
             return;
        }

        try {
            double amount = Double.parseDouble(currentInput);
            Connection conn = DatabaseConfig.getConnection();

            // 1. Ambil ID Savings User (Asumsi User ID 1)
            int currentUid = UserSession.getUserId();
            PreparedStatement psGetId = conn.prepareStatement("SELECT id FROM savings_account WHERE user_id = ?");
            psGetId.setInt(1, currentUid);
            ResultSet rs = psGetId.executeQuery();
            if (rs.next()) {
                currentUid = rs.getInt("id");
            } else {
                // Jika belum ada akun savings, buat baru (Fail safe)
                PreparedStatement psCreate = conn.prepareStatement("INSERT INTO savings_account (user_id, balance) VALUES (1, 0)", PreparedStatement.RETURN_GENERATED_KEYS);
                psCreate.executeUpdate();
                ResultSet rsKey = psCreate.getGeneratedKeys();
                if(rsKey.next()) currentUid = rsKey.getInt(1);
            }

            // 2. Insert ke Transaction History
            String sqlTrans = "INSERT INTO savings_transactions (savings_id, transaction_date, description, type, amount) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement psTrans = conn.prepareStatement(sqlTrans);
            psTrans.setInt(1, currentUid);
            psTrans.setDate(2, Date.valueOf(LocalDate.now()));
            psTrans.setString(3, "Deposit Tabungan");
            psTrans.setString(4, "Deposit");
            psTrans.setDouble(5, amount);
            psTrans.executeUpdate();

            // 3. Update Saldo Utama
            String sqlUpdate = "UPDATE savings_account SET balance = balance + ? WHERE id = ?";
            PreparedStatement psUpd = conn.prepareStatement(sqlUpdate);
            psUpd.setDouble(1, amount);
            psUpd.setInt(2, currentUid);
            psUpd.executeUpdate();

            conn.close();
            
            JOptionPane.showMessageDialog(this, "Berhasil menabung: Rp" + amountField.getText());
            
            // Refresh halaman belakang
            if (parentFrame != null) {
                parentFrame.loadDataFromDB();
            }
            dispose();

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error Database: " + ex.getMessage());
        }
    }
}
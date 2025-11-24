package finflow;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class RegisterFrame extends JFrame {

    // Komponen Input dijadikan variabel global class agar bisa diakses tombol
    private JTextField nameField;
    private JTextField emailField;
    private JPasswordField passField;

    public RegisterFrame() {
        setTitle("FinFlow - Sign Up");
        setSize(900, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(1, 2));

        // --- Panel Kiri (Biru) ---
        JPanel leftPanel = new JPanel(new GridBagLayout());
        leftPanel.setBackground(StyleComponents.PRIMARY_BLUE);
        
        JLabel logoLabel = new JLabel("FinFlow");
        logoLabel.setFont(new Font("SansSerif", Font.BOLD, 40));
        logoLabel.setForeground(Color.WHITE);
        leftPanel.add(logoLabel);

        // --- Panel Kanan (Form Register) ---
        JPanel rightPanel = new JPanel(new GridBagLayout());
        rightPanel.setBackground(Color.WHITE);
        
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(10, 10, 10, 10);
        g.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("Sign Up");
        title.setFont(new Font("SansSerif", Font.BOLD, 24));
        title.setForeground(StyleComponents.PRIMARY_BLUE);
        g.gridx=0; g.gridy=0; rightPanel.add(title, g);

        // Input Name
        nameField = new StyleComponents.RoundedTextField(20); 
        nameField.setText("Name");
        // Hapus teks default saat diklik
        nameField.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                if (nameField.getText().equals("Name")) nameField.setText("");
            }
        });
        g.gridy=1; rightPanel.add(nameField, g);

        // Input Email
        emailField = new StyleComponents.RoundedTextField(20); 
        emailField.setText("Email");
        emailField.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                if (emailField.getText().equals("Email")) emailField.setText("");
            }
        });
        g.gridy=2; rightPanel.add(emailField, g);

        // Input Password
        passField = new StyleComponents.RoundedPasswordField(20); 
        passField.setText("Password");
        passField.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                String pass = new String(passField.getPassword());
                if (pass.equals("Password")) passField.setText("");
            }
        });
        g.gridy=3; rightPanel.add(passField, g);

        // Tombol Sign Up
        JButton regBtn = new StyleComponents.RoundedButton("SIGN UP", StyleComponents.PRIMARY_BLUE);
        g.gridy=4; rightPanel.add(regBtn, g);

        // Tombol Back to Login
        JButton backBtn = new JButton("Back to Login");
        backBtn.setBorderPainted(false); backBtn.setContentAreaFilled(false);
        backBtn.setForeground(Color.GRAY);
        backBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        g.gridy=5; rightPanel.add(backBtn, g);

        add(leftPanel);
        add(rightPanel);

        // ==========================================
        // LOGIKA DATABASE (REGISTER)
        // ==========================================
        regBtn.addActionListener(e -> {
            performRegister();
        });

        backBtn.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });
    }

    private void performRegister() {
        String name = nameField.getText();
        String email = emailField.getText();
        String pass = new String(passField.getPassword());

        // 1. Validasi Input Kosong
        if (name.isEmpty() || email.isEmpty() || pass.isEmpty() || 
            name.equals("Name") || email.equals("Email") || pass.equals("Password")) {
            JOptionPane.showMessageDialog(this, "Harap isi semua kolom!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Connection conn = DatabaseConfig.getConnection();

            // 2. Cek apakah email sudah terdaftar
            String checkSql = "SELECT id FROM users WHERE email = ?";
            PreparedStatement checkStmt = conn.prepareStatement(checkSql);
            checkStmt.setString(1, email);
            ResultSet rs = checkStmt.executeQuery();

            if (rs.next()) {
                JOptionPane.showMessageDialog(this, "Email sudah terdaftar! Gunakan email lain.", "Gagal", JOptionPane.ERROR_MESSAGE);
                conn.close();
                return;
            }

            // 3. Insert User Baru ke Database
            String insertSql = "INSERT INTO users (name, email, password) VALUES (?, ?, ?)";
            PreparedStatement insertStmt = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS);
            insertStmt.setString(1, name);
            insertStmt.setString(2, email);
            insertStmt.setString(3, pass);
            
            int rowsAffected = insertStmt.executeUpdate();

            if (rowsAffected > 0) {
                // Ambil ID user yang baru dibuat (Opsional, jika ingin auto login)
                ResultSet generatedKeys = insertStmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    int newUserId = generatedKeys.getInt(1);
                    // Kita bisa langsung buatkan akun tabungan (Savings) kosong untuk user baru ini
                    createInitialSavingsAccount(conn, newUserId);
                }

                JOptionPane.showMessageDialog(this, "Registrasi Berhasil! Silakan Login.");
                new LoginFrame().setVisible(true);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Gagal mendaftar.", "Error", JOptionPane.ERROR_MESSAGE);
            }

            conn.close();

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error Database: " + ex.getMessage());
        }
    }

    // Helper: Buat akun tabungan otomatis saat register
    private void createInitialSavingsAccount(Connection conn, int userId) {
        try {
            String sql = "INSERT INTO savings_account (user_id, balance) VALUES (?, 0)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
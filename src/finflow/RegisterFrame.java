/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package finflow;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class RegisterFrame extends JFrame {

    // Komponen Input (Global agar bisa diakses method register)
    private JTextField nameField;
    private JTextField emailField;
    private JPasswordField passField;

    public RegisterFrame() {
        setTitle("FinFlow - Sign Up");
        // Full Screen
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        // Split Screen (Kiri & Kanan)
        setLayout(new GridLayout(1, 2));

        // ====================================================================
        // PANEL KIRI (Logo & Background Biru)
        // ====================================================================
        JPanel leftPanel = new JPanel(new GridBagLayout());
        leftPanel.setBackground(StyleComponents.PRIMARY_BLUE);
        
        JPanel logoContainer = new JPanel();
        logoContainer.setLayout(new BoxLayout(logoContainer, BoxLayout.Y_AXIS));
        logoContainer.setOpaque(false);
        
        JLabel logoLabel = new JLabel("FinFlow");
        logoLabel.setFont(new Font("SansSerif", Font.BOLD, 50));
        logoLabel.setForeground(Color.WHITE);
        logoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel taglineLabel = new JLabel("Join the Revolution");
        taglineLabel.setFont(new Font("SansSerif", Font.PLAIN, 18));
        taglineLabel.setForeground(new Color(220, 220, 220));
        taglineLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        logoContainer.add(logoLabel);
        logoContainer.add(Box.createVerticalStrut(10));
        logoContainer.add(taglineLabel);

        leftPanel.add(logoContainer);

        // ====================================================================
        // PANEL KANAN (Form Register)
        // ====================================================================
        JPanel rightPanel = new JPanel(new GridBagLayout());
        rightPanel.setBackground(Color.WHITE);
        
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(10, 0, 10, 0);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.gridx = 0;

        // 1. Title
        JLabel title = new JLabel("Create Account", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 32));
        title.setForeground(StyleComponents.PRIMARY_BLUE);
        g.gridy = 0;
        g.insets = new Insets(0, 0, 30, 0); 
        formPanel.add(title, g);

        // Reset insets
        g.insets = new Insets(10, 0, 10, 0);

        // 2. Name Field
        nameField = new StyleComponents.RoundedTextField(20);
        nameField.setText("Name");
        nameField.setPreferredSize(new Dimension(350, 50));
        setupPlaceholder(nameField, "Name");
        g.gridy = 1; 
        formPanel.add(nameField, g);

        // 3. Email Field
        emailField = new StyleComponents.RoundedTextField(20);
        emailField.setText("Email");
        emailField.setPreferredSize(new Dimension(350, 50));
        setupPlaceholder(emailField, "Email");
        g.gridy = 2; 
        formPanel.add(emailField, g);

        // 4. Password Field
        passField = new StyleComponents.RoundedPasswordField(20);
        passField.setText("Password");
        passField.setPreferredSize(new Dimension(350, 50));
        passField.setEchoChar((char) 0);
        setupPasswordPlaceholder(passField, "Password");
        g.gridy = 3; 
        formPanel.add(passField, g);

        // 5. Sign Up Button
        JButton regBtn = new StyleComponents.RoundedButton("SIGN UP", StyleComponents.PRIMARY_BLUE);
        regBtn.setPreferredSize(new Dimension(350, 50));
        regBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        g.gridy = 4; 
        g.insets = new Insets(30, 0, 20, 0); 
        formPanel.add(regBtn, g);

        // 6. Back to Login Link
        JLabel linkLogin = new JLabel("Already have an account? Log In");
        linkLogin.setForeground(StyleComponents.PRIMARY_BLUE);
        linkLogin.setFont(new Font("SansSerif", Font.PLAIN, 14));
        linkLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));
        linkLogin.setHorizontalAlignment(SwingConstants.CENTER);
        g.gridy = 5;
        g.insets = new Insets(0, 0, 0, 0);
        formPanel.add(linkLogin, g);

        rightPanel.add(formPanel);

        add(leftPanel);
        add(rightPanel);

        // ==========================================
        // EVENT HANDLING
        // ==========================================
        regBtn.addActionListener(e -> performRegister());

        linkLogin.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                new LoginFrame().setVisible(true);
                dispose();
            }
        });
    }

    // --- Logic Register Database ---
    private void performRegister() {
        String name = nameField.getText();
        String email = emailField.getText();
        String pass = new String(passField.getPassword());

        // Validasi Input Placeholder/Kosong
        if (name.equals("Name") || email.equals("Email") || pass.equals("Password") || 
            name.isEmpty() || email.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Harap isi semua kolom!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Connection conn = DatabaseConfig.getConnection();

            // Cek Email Duplikat
            String checkSql = "SELECT id FROM users WHERE email = ?";
            PreparedStatement checkStmt = conn.prepareStatement(checkSql);
            checkStmt.setString(1, email);
            ResultSet rs = checkStmt.executeQuery();

            if (rs.next()) {
                JOptionPane.showMessageDialog(this, "Email sudah terdaftar! Gunakan email lain.", "Gagal", JOptionPane.ERROR_MESSAGE);
                conn.close();
                return;
            }

            // Insert User
            String insertSql = "INSERT INTO users (name, email, password) VALUES (?, ?, ?)";
            PreparedStatement insertStmt = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS);
            insertStmt.setString(1, name);
            insertStmt.setString(2, email);
            insertStmt.setString(3, pass);
            
            int rowsAffected = insertStmt.executeUpdate();

            if (rowsAffected > 0) {
                // Buat Savings Account
                ResultSet generatedKeys = insertStmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    int newUserId = generatedKeys.getInt(1);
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

    // --- Helper Placeholder Text ---
    private void setupPlaceholder(JTextField field, String placeholder) {
        field.setForeground(Color.GRAY);
        field.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                if (field.getText().equals(placeholder)) {
                    field.setText("");
                    field.setForeground(Color.BLACK);
                }
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                if (field.getText().isEmpty()) {
                    field.setText(placeholder);
                    field.setForeground(Color.GRAY);
                }
            }
        });
    }

    // --- Helper Placeholder Password ---
    private void setupPasswordPlaceholder(JPasswordField field, String placeholder) {
        field.setForeground(Color.GRAY);
        field.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                String pass = new String(field.getPassword());
                if (pass.equals(placeholder)) {
                    field.setText("");
                    field.setEchoChar('•'); 
                    field.setForeground(Color.BLACK);
                }
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                String pass = new String(field.getPassword());
                if (pass.isEmpty()) {
                    field.setText(placeholder);
                    field.setEchoChar((char) 0); 
                    field.setForeground(Color.GRAY);
                }
            }
        });
    }
}
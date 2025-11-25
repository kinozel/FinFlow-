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
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class LoginFrame extends JFrame {

    public LoginFrame() {
        setTitle("FinFlow - Login");
        // Mengatur agar Full Screen saat dibuka
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        // Menggunakan GridLayout untuk membagi layar menjadi 2 bagian (Kiri & Kanan)
        setLayout(new GridLayout(1, 2));

        // ====================================================================
        // PANEL KIRI (Logo & Background Biru)
        // ====================================================================
        JPanel leftPanel = new JPanel(new GridBagLayout()); // GridBagLayout agar logo di tengah
        leftPanel.setBackground(StyleComponents.PRIMARY_BLUE);
        
        // Container untuk Logo & Tagline
        JPanel logoContainer = new JPanel();
        logoContainer.setLayout(new BoxLayout(logoContainer, BoxLayout.Y_AXIS));
        logoContainer.setOpaque(false); // Transparan agar warna background panel terlihat
        
        JLabel logoLabel = new JLabel("FinFlow");
        logoLabel.setFont(new Font("SansSerif", Font.BOLD, 50)); // Font lebih besar untuk fullscreen
        logoLabel.setForeground(Color.WHITE);
        logoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel taglineLabel = new JLabel("Manage Your Future");
        taglineLabel.setFont(new Font("SansSerif", Font.PLAIN, 18));
        taglineLabel.setForeground(new Color(220, 220, 220));
        taglineLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        logoContainer.add(logoLabel);
        logoContainer.add(Box.createVerticalStrut(10)); // Jarak antar teks
        logoContainer.add(taglineLabel);

        leftPanel.add(logoContainer); // GridBagLayout otomatis menengahkan ini

        // ====================================================================
        // PANEL KANAN (Form Login)
        // ====================================================================
        JPanel rightPanel = new JPanel(new GridBagLayout());
        rightPanel.setBackground(Color.WHITE);
        
        // Panel Form Container (Agar elemen form menyatu dan rapi di tengah)
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(10, 0, 10, 0); // Jarak atas-bawah antar elemen
        g.fill = GridBagConstraints.HORIZONTAL;
        g.gridx = 0;

        // 1. Title
        JLabel title = new JLabel("Welcome Back", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 32));
        title.setForeground(StyleComponents.PRIMARY_BLUE);
        g.gridy = 0;
        g.insets = new Insets(0, 0, 30, 0); // Jarak ekstra di bawah judul
        formPanel.add(title, g);

        // Reset insets untuk input fields
        g.insets = new Insets(10, 0, 10, 0);

        // 2. Email Field
        JTextField emailField = new StyleComponents.RoundedTextField(20);
        emailField.setText("Email");
        // Set ukuran ideal agar terlihat bagus di fullscreen
        emailField.setPreferredSize(new Dimension(350, 50)); 
        setupPlaceholder(emailField, "Email"); // Helper placeholder
        g.gridy = 1; 
        formPanel.add(emailField, g);

        // 3. Password Field
        JPasswordField passField = new StyleComponents.RoundedPasswordField(20);
        passField.setText("Password");
        passField.setPreferredSize(new Dimension(350, 50));
        passField.setEchoChar((char) 0); // Tampilkan teks "Password"
        setupPasswordPlaceholder(passField, "Password"); // Helper placeholder password
        g.gridy = 2; 
        formPanel.add(passField, g);

        // 4. Login Button
        JButton loginBtn = new StyleComponents.RoundedButton("LOG IN", StyleComponents.PRIMARY_BLUE);
        loginBtn.setPreferredSize(new Dimension(350, 50));
        loginBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        g.gridy = 3; 
        g.insets = new Insets(30, 0, 20, 0); // Jarak sebelum tombol
        formPanel.add(loginBtn, g);

        // 5. Register Link
        JLabel linkReg = new JLabel("Don't have an account? Sign Up Here");
        linkReg.setForeground(StyleComponents.PRIMARY_BLUE);
        linkReg.setFont(new Font("SansSerif", Font.PLAIN, 14));
        linkReg.setCursor(new Cursor(Cursor.HAND_CURSOR));
        linkReg.setHorizontalAlignment(SwingConstants.CENTER);
        g.gridy = 4;
        g.insets = new Insets(0, 0, 0, 0);
        formPanel.add(linkReg, g);

        // Tambahkan formPanel ke rightPanel (ini akan otomatis di tengah layar)
        rightPanel.add(formPanel);

        // Tambahkan Panel Kiri dan Kanan ke Frame Utama
        add(leftPanel);
        add(rightPanel);

        // ====================================================================
        // EVENT HANDLING
        // ====================================================================
        
        // Logic Login Database
        loginBtn.addActionListener(e -> {
            String email = emailField.getText();
            String pass = new String(passField.getPassword());

            // Validasi input placeholder
            if (email.equals("Email") || pass.equals("Password") || email.isEmpty() || pass.isEmpty()) {
                 JOptionPane.showMessageDialog(this, "Silakan isi Email dan Password!", "Peringatan", JOptionPane.WARNING_MESSAGE);
                 return;
            }

            try {
                Connection conn = DatabaseConfig.getConnection();
                // Cek email dan password
                String sql = "SELECT id, name FROM users WHERE email = ? AND password = ?";
                PreparedStatement p = conn.prepareStatement(sql);
                p.setString(1, email);
                p.setString(2, pass);
                
                ResultSet rs = p.executeQuery();

                if (rs.next()) {
                    // JIKA LOGIN SUKSES:
                    int dbId = rs.getInt("id");
                    String dbName = rs.getString("name");
                    
                    // 1. Simpan ID ke Session
                    UserSession.setUser(dbId, dbName);
                    
                    // 2. Masuk Dashboard
                    new DashboardFrame().setVisible(true);
                    dispose();
                } else {
                    JOptionPane.showMessageDialog(this, "Email atau Password salah!", "Login Gagal", JOptionPane.ERROR_MESSAGE);
                }
                conn.close();
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error Database: " + ex.getMessage());
            }
        });

        // Pindah ke Register
        linkReg.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                new RegisterFrame().setVisible(true);
                dispose();
            }
        });
    }

    // --- Helper untuk Placeholder Textfield ---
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

    // --- Helper untuk Placeholder Password ---
    private void setupPasswordPlaceholder(JPasswordField field, String placeholder) {
        field.setForeground(Color.GRAY);
        field.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                String pass = new String(field.getPassword());
                if (pass.equals(placeholder)) {
                    field.setText("");
                    field.setEchoChar('•'); // Ubah jadi titik saat diketik
                    field.setForeground(Color.BLACK);
                }
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                String pass = new String(field.getPassword());
                if (pass.isEmpty()) {
                    field.setText(placeholder);
                    field.setEchoChar((char) 0); // Tampilkan teks biasa
                    field.setForeground(Color.GRAY);
                }
            }
        });
    }
}
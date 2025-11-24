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

public class LoginFrame extends JFrame {

    public LoginFrame() {
        setTitle("FinFlow - Login");
        setSize(900, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(1, 2));

        // Panel Kiri (Biru)
        JPanel leftPanel = new JPanel(new GridBagLayout());
        leftPanel.setBackground(StyleComponents.PRIMARY_BLUE);
        
        JLabel logoLabel = new JLabel("FinFlow");
        logoLabel.setFont(new Font("SansSerif", Font.BOLD, 40));
        logoLabel.setForeground(Color.WHITE);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx=0; gbc.gridy=0;
        leftPanel.add(logoLabel, gbc);

        // Panel Kanan (Form)
        JPanel rightPanel = new JPanel(new GridBagLayout());
        rightPanel.setBackground(Color.WHITE);
        
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(10, 10, 10, 10);
        g.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("Welcome");
        title.setFont(new Font("SansSerif", Font.BOLD, 24));
        title.setForeground(StyleComponents.PRIMARY_BLUE);
        g.gridx=0; g.gridy=0; rightPanel.add(title, g);

        JTextField emailField = new StyleComponents.RoundedTextField(20);
        emailField.setText("Email");
        g.gridy=1; rightPanel.add(emailField, g);

        JPasswordField passField = new StyleComponents.RoundedPasswordField(20);
        passField.setText("Password");
        g.gridy=2; rightPanel.add(passField, g);

        JButton loginBtn = new StyleComponents.RoundedButton("LOG IN", StyleComponents.PRIMARY_BLUE);
        g.gridy=3; rightPanel.add(loginBtn, g);

        JLabel linkReg = new JLabel("Don't have an account? Sign Up Here");
        linkReg.setForeground(StyleComponents.PRIMARY_BLUE);
        linkReg.setCursor(new Cursor(Cursor.HAND_CURSOR));
        g.gridy=4; rightPanel.add(linkReg, g);

        add(leftPanel);
        add(rightPanel);

        // --- Event Handling ---
        
        // Pindah ke Dashboard jika login (disini bisa tambah validasi DB)
        // --- LOGIC LOGIN DATABASE ---
        loginBtn.addActionListener(e -> {
            String email = emailField.getText();
            String pass = new String(passField.getPassword());

            try {
                java.sql.Connection conn = DatabaseConfig.getConnection();
                // Cek email dan password
                String sql = "SELECT id, name FROM users WHERE email = ? AND password = ?";
                java.sql.PreparedStatement p = conn.prepareStatement(sql);
                p.setString(1, email);
                p.setString(2, pass);
                
                java.sql.ResultSet rs = p.executeQuery();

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
                    javax.swing.JOptionPane.showMessageDialog(this, "Email atau Password salah!", "Login Gagal", javax.swing.JOptionPane.ERROR_MESSAGE);
                }
                conn.close();
            } catch (Exception ex) {
                ex.printStackTrace();
                javax.swing.JOptionPane.showMessageDialog(this, "Error Database: " + ex.getMessage());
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
}

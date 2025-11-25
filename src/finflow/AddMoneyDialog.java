package finflow;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.border.MatteBorder;

public class AddMoneyDialog extends JDialog {

    // --- Konstanta Warna & Font (Selaras dengan SavingsFrame) ---
    private static final Color PRIMARY_BG = new Color(39, 9, 193);
    private static final Color SECONDARY_BG = new Color(50, 20, 200);
    private static final Color TEXT_COLOR = Color.WHITE;
    private static final Color ACCENT_COLOR = new Color(100, 200, 255); // Warna cerah untuk highlight/border
    private static final String FONT_FAMILY = "Calibri";

    private JTextField amountField;
    private SavingsFrame parentFrame;

    public AddMoneyDialog(SavingsFrame parent) {
        super(parent, "Add Money", true);
        this.parentFrame = parent;

        // --- Setup JDialog Dasar ---
        setUndecorated(true); // Menghilangkan title bar bawaan OS agar lebih modern
        setLayout(new BorderLayout());
        setSize(350, 280);
        setLocationRelativeTo(parent);
        getRootPane().setBorder(new LineBorder(ACCENT_COLOR, 1)); // Border tipis di sekeliling dialog

        // ==============================================================================
        // BAGIAN 1: HEADER PANEL (Judul & Tombol Close)
        // ==============================================================================
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(PRIMARY_BG);
        headerPanel.setBorder(new EmptyBorder(15, 20, 15, 20));

        JLabel titleLabel = new JLabel("Tambah Saldo");
        titleLabel.setFont(new Font(FONT_FAMILY, Font.BOLD, 20));
        titleLabel.setForeground(TEXT_COLOR);

        // Tombol 'X' kecil untuk menutup dialog (karena undecorated)
        JLabel closeButton = new JLabel("X");
        closeButton.setFont(new Font(FONT_FAMILY, Font.BOLD, 18));
        closeButton.setForeground(TEXT_COLOR);
        closeButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        closeButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                dispose();
            }
        });

        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(closeButton, BorderLayout.EAST);


        // ==============================================================================
        // BAGIAN 2: CONTENT PANEL (Input Field)
        // ==============================================================================
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(SECONDARY_BG);
        contentPanel.setBorder(new EmptyBorder(20, 30, 20, 30));

        // Label Input
        JLabel inputLabel = new JLabel("Masukkan Jumlah Uang (Rp)");
        inputLabel.setFont(new Font(FONT_FAMILY, Font.PLAIN, 14));
        inputLabel.setForeground(new Color(200, 200, 200)); // Putih agak abu
        inputLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Styling Text Field agar terlihat modern
        amountField = new JTextField();
        amountField.setFont(new Font(FONT_FAMILY, Font.BOLD, 24));
        amountField.setForeground(TEXT_COLOR);
        amountField.setBackground(SECONDARY_BG);
        amountField.setCaretColor(TEXT_COLOR); // Warna kursor ketik
        amountField.setAlignmentX(Component.LEFT_ALIGNMENT);
        amountField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50)); // Tinggi fix
        
        // Membuat border custom: Garis tipis di bawah + padding di dalam
        amountField.setBorder(new CompoundBorder(
                new MatteBorder(0, 0, 2, 0, ACCENT_COLOR), // Garis bawah saja
                new EmptyBorder(5, 0, 5, 0) // Padding internal
        ));

        contentPanel.add(inputLabel);
        contentPanel.add(Box.createVerticalStrut(10)); // Spasi
        contentPanel.add(amountField);


        // ==============================================================================
        // BAGIAN 3: FOOTER PANEL (Tombol Simpan)
        // ==============================================================================
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        footerPanel.setBackground(SECONDARY_BG);
        footerPanel.setBorder(new EmptyBorder(0, 20, 20, 20));

        // Styling Tombol Simpan
        JButton saveButton = new JButton("SIMPAN SEKARANG");
        saveButton.setFont(new Font(FONT_FAMILY, Font.BOLD, 16));
        saveButton.setForeground(PRIMARY_BG); // Teks warna gelap
        saveButton.setBackground(ACCENT_COLOR); // Background warna cerah
        saveButton.setFocusPainted(false);
        saveButton.setBorderPainted(false);
        saveButton.setPreferredSize(new Dimension(250, 45));
        saveButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Efek hover sederhana saat mouse di atas tombol
        saveButton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                saveButton.setBackground(ACCENT_COLOR.brighter());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                saveButton.setBackground(ACCENT_COLOR);
            }
        });

        saveButton.addActionListener(this::saveData);
        footerPanel.add(saveButton);


        // --- Menyatukan Panel ---
        add(headerPanel, BorderLayout.NORTH);
        add(contentPanel, BorderLayout.CENTER);
        add(footerPanel, BorderLayout.SOUTH);
    }

    // ==============================================================================
    // LOGIKA PENYIMPANAN DATA (TIDAK DIUBAH DARI VERSI SEBELUMNYA)
    // ==============================================================================
    private void saveData(ActionEvent e) {
        String amountText = amountField.getText();

        // Validasi Input Angka
        if (amountText.isEmpty() || !amountText.matches("\\d+")) {
            // Sedikit styling pada JOptionPane agar tidak terlalu jomplang
            UIManager.put("OptionPane.background", SECONDARY_BG);
            UIManager.put("Panel.background", SECONDARY_BG);
            UIManager.put("OptionPane.messageForeground", TEXT_COLOR);
            JOptionPane.showMessageDialog(this, "Masukkan angka yang valid (hanya digit)!", "Format Salah", JOptionPane.WARNING_MESSAGE);
            return;
        }

        double amount = Double.parseDouble(amountText);
        int userId = UserSession.getUserId(); // Ambil ID user yang sedang login

        try {
            Connection conn = DatabaseConfig.getConnection();
            int savingsId = 0;

            // LANGKAH 1: Cek apakah akun sudah ada?
            String sqlGetAccount = "SELECT id, balance FROM savings_account WHERE user_id = ?";
            PreparedStatement psGet = conn.prepareStatement(sqlGetAccount);
            psGet.setInt(1, userId);
            ResultSet rs = psGet.executeQuery();

            if (rs.next()) {
                // --- SKENARIO A: AKUN DITEMUKAN (UPDATE) ---
                savingsId = rs.getInt("id");
                double currentBalance = rs.getDouble("balance");

                String sqlUpdate = "UPDATE savings_account SET balance = ? WHERE id = ?";
                PreparedStatement psUpdate = conn.prepareStatement(sqlUpdate);
                psUpdate.setDouble(1, currentBalance + amount);
                psUpdate.setInt(2, savingsId);
                psUpdate.executeUpdate();

            } else {
                // --- SKENARIO B: AKUN TIDAK DITEMUKAN (BUAT BARU / INSERT) ---
                String sqlCreate = "INSERT INTO savings_account (user_id, balance) VALUES (?, ?)";
                PreparedStatement psCreate = conn.prepareStatement(sqlCreate, java.sql.Statement.RETURN_GENERATED_KEYS);
                psCreate.setInt(1, userId);
                psCreate.setDouble(2, amount); // Saldo awal langsung sebesar input
                psCreate.executeUpdate();

                // Ambil ID akun yang baru saja dibuat
                ResultSet rsGen = psCreate.getGeneratedKeys();
                if (rsGen.next()) {
                    savingsId = rsGen.getInt(1);
                }
            }

            // LANGKAH 2: Catat Riwayat Transaksi (Jika savingsId valid)
            if (savingsId != 0) {
                String sqlInsertTrans = "INSERT INTO savings_transactions (savings_id, description, type, amount, transaction_date) VALUES (?, ?, ?, ?, NOW())";
                PreparedStatement psTrans = conn.prepareStatement(sqlInsertTrans);
                psTrans.setInt(1, savingsId);
                psTrans.setString(2, "Deposit Tabungan");
                psTrans.setString(3, "Deposit");
                psTrans.setDouble(4, amount);
                psTrans.executeUpdate();

                // Custom styling untuk pesan sukses
                UIManager.put("OptionPane.background", SECONDARY_BG);
                UIManager.put("Panel.background", SECONDARY_BG);
                UIManager.put("OptionPane.messageForeground", TEXT_COLOR);
                JOptionPane.showMessageDialog(this, "Berhasil menambahkan Saldo!", "Sukses", JOptionPane.INFORMATION_MESSAGE);

                // Refresh layar belakang
                parentFrame.loadDataFromDB();
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Gagal membuat/menemukan akun tabungan.", "Error Fatal", JOptionPane.ERROR_MESSAGE);
            }

            conn.close();

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage());
        }
    }
}
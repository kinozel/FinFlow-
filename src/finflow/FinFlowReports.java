package finflow;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

public class FinFlowReports extends JFrame {

    // --- PALET WARNA ---
    private final Color COLOR_BG_BLUE = new Color(20, 50, 200); 
    private final Color COLOR_BTN_LIGHT = new Color(140, 160, 255); 
    private final Color COLOR_TEXT_DARK = new Color(20, 20, 60);
    private final Color COLOR_TEXT_LABEL = new Color(80, 80, 120);

    // Komponen UI
    private JLabel lblExpenseVal, lblIncomeVal, lblBalanceVal;
    private DefaultTableModel tableModel;
    private JComboBox<String> monthCombo;
    private Map<String, Integer> monthMap;

    public FinFlowReports() {
        setTitle("FinFlow Reports");
        setExtendedState(JFrame.MAXIMIZED_BOTH); 
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        initMonthMap(); 

        // --- PANEL UTAMA ---
        JPanel mainContent = new JPanel(new GridBagLayout());
        mainContent.setBackground(COLOR_BG_BLUE);
        mainContent.setBorder(new EmptyBorder(30, 40, 30, 40)); 

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL; 
        gbc.insets = new Insets(0, 0, 20, 0); 
        gbc.weightx = 1.0; 
        gbc.gridx = 0; 

        // 1. HEADER
        gbc.gridy = 0; 
        mainContent.add(createHeader(), gbc);

        // 2. FILTER
        gbc.gridy = 1;
        mainContent.add(createFilterSection(), gbc);

        // 3. SUMMARY CARDS
        gbc.gridy = 2;
        mainContent.add(createSummaryCards(), gbc);

        // 4. TABLE
        gbc.gridy = 3;
        gbc.weighty = 1.0; 
        gbc.fill = GridBagConstraints.BOTH; 
        mainContent.add(createTableSection(), gbc);

        JScrollPane scrollPane = new JScrollPane(mainContent);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane);
        
        loadReportData();
    }
    
    private void initMonthMap() {
        monthMap = new HashMap<>();
        String[] months = {"January", "February", "March", "April", "May", "June", 
                           "July", "August", "September", "October", "November", "December"};
        for (int i = 0; i < months.length; i++) {
            monthMap.put(months[i], i + 1);
        }
    }

    // --- 1. HEADER ---
    private JPanel createHeader() {
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 0));
        header.setOpaque(false);
        
        JLabel backIcon = new JLabel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.setColor(Color.WHITE);
                Path2D path = new Path2D.Double();
                path.moveTo(15, 5);  
                path.lineTo(5, 12);  
                path.lineTo(15, 19); 
                g2.draw(path);
            }
        };
        backIcon.setPreferredSize(new Dimension(25, 25));
        backIcon.setCursor(new Cursor(Cursor.HAND_CURSOR));

        backIcon.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                new DashboardFrame().setVisible(true); 
                dispose(); 
            }
        });

        JLabel title = new JLabel("Reports");
        title.setFont(new Font("SansSerif", Font.BOLD, 28));
        title.setForeground(Color.WHITE);

        JLabel walletIcon = new JLabel() {
             @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(2));
                g2.drawRoundRect(2, 2, 24, 18, 5, 5);
                g2.fillOval(18, 8, 3, 3);
            }
        };
        walletIcon.setPreferredSize(new Dimension(30, 25));

        header.add(backIcon);
        header.add(title);
        header.add(walletIcon);
        return header;
    }

    // --- 2. FILTER SECTION ---
    private JPanel createFilterSection() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);

        JLabel lblSelect = new JLabel("Select Month");
        lblSelect.setFont(new Font("SansSerif", Font.PLAIN, 14));
        lblSelect.setForeground(Color.WHITE);
        lblSelect.setBorder(new EmptyBorder(0, 0, 5, 0));

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        controls.setOpaque(false);

        String[] months = {"January", "February", "March", "April", "May", "June", 
                           "July", "August", "September", "October", "November", "December"};
        monthCombo = new JComboBox<>(months);
        
        int monthIndex = LocalDate.now().getMonthValue() - 1;
        monthCombo.setSelectedIndex(monthIndex);

        monthCombo.setFont(new Font("SansSerif", Font.BOLD, 16));
        monthCombo.setPreferredSize(new Dimension(300, 50));
        monthCombo.setBackground(Color.WHITE);
        monthCombo.setForeground(COLOR_TEXT_DARK);
        
        ((JComponent) monthCombo.getEditor().getEditorComponent()).setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));

        JButton btnApply = new JButton("Apply") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(COLOR_BTN_LIGHT);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);

                g2.setFont(getFont());
                g2.setColor(getForeground());
                FontMetrics fm = g2.getFontMetrics();
                Rectangle2D r = fm.getStringBounds(getText(), g2);
                int x = (getWidth() - (int) r.getWidth()) / 2;
                int y = (getHeight() - (int) r.getHeight()) / 2 + fm.getAscent();
                g2.drawString(getText(), x, y - 2);
                g2.dispose();
            }
        };
        btnApply.setPreferredSize(new Dimension(150, 50));
        btnApply.setFont(new Font("SansSerif", Font.BOLD, 16));
        btnApply.setForeground(Color.WHITE);
        btnApply.setContentAreaFilled(false);
        btnApply.setFocusPainted(false);
        btnApply.setBorder(null);
        btnApply.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btnApply.addActionListener(e -> loadReportData());

        controls.add(monthCombo);
        JLabel spacer = new JLabel(""); 
        spacer.setPreferredSize(new Dimension(20, 1));
        controls.add(spacer);
        controls.add(btnApply);

        panel.add(lblSelect, BorderLayout.NORTH);
        panel.add(controls, BorderLayout.CENTER);

        return panel;
    }

    // --- 3. SUMMARY CARDS ---
    private JPanel createSummaryCards() {
        JPanel panel = new JPanel(new GridLayout(1, 3, 20, 0));
        panel.setOpaque(false);
        panel.setPreferredSize(new Dimension(0, 150)); 

        lblExpenseVal = createValueLabel("0");
        lblIncomeVal = createValueLabel("0");
        lblBalanceVal = createValueLabel("0");

        panel.add(createSingleCard("Expenses", lblExpenseVal));
        panel.add(createSingleCard("Income", lblIncomeVal));
        panel.add(createSingleCard("Balance", lblBalanceVal));

        return panel;
    }

    private JLabel createValueLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 36)); 
        lbl.setForeground(COLOR_TEXT_DARK);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private RoundedPanel createSingleCard(String title, JLabel valueLabel) {
        RoundedPanel card = new RoundedPanel(20, Color.WHITE);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(25, 25, 25, 25)); 

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("SansSerif", Font.PLAIN, 16));
        lblTitle.setForeground(COLOR_TEXT_LABEL);
        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(lblTitle);
        card.add(Box.createRigidArea(new Dimension(0, 15)));
        card.add(valueLabel);
        return card;
    }

    // --- 4. TABLE SECTION ---
    private JPanel createTableSection() {
        RoundedPanel panel = new RoundedPanel(20, Color.WHITE);
        panel.setLayout(new BorderLayout());
        panel.setBorder(new EmptyBorder(25, 30, 25, 30));
        
        JLabel title = new JLabel("Monthly Breakdown");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(COLOR_TEXT_DARK);
        title.setBorder(new EmptyBorder(0, 0, 20, 0));

        String[] columns = {"Date", "Category", "Nominal"};
        tableModel = new DefaultTableModel(null, columns) {
             @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(tableModel);
        table.setRowHeight(40); 
        table.setShowGrid(false); 
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("SansSerif", Font.PLAIN, 16));
        header.setForeground(COLOR_BG_BLUE);
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(230,230,230))); 

        DefaultTableCellRenderer leftRenderer = new DefaultTableCellRenderer();
        leftRenderer.setHorizontalAlignment(JLabel.LEFT);
        ((DefaultTableCellRenderer)table.getTableHeader().getDefaultRenderer()).setHorizontalAlignment(JLabel.LEFT);
        
        for(int i=0; i<table.getColumnCount(); i++){
            table.getColumnModel().getColumn(i).setCellRenderer(leftRenderer);
        }

        table.getColumnModel().getColumn(0).setPreferredWidth(150); 
        table.getColumnModel().getColumn(1).setPreferredWidth(400); 
        table.getColumnModel().getColumn(2).setPreferredWidth(200); 

        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setBorder(BorderFactory.createEmptyBorder());
        tableScroll.getViewport().setBackground(Color.WHITE);

        panel.add(title, BorderLayout.NORTH);
        panel.add(tableScroll, BorderLayout.CENTER);

        return panel;
    }

    // ==========================================
    // BAGIAN YANG DIPERBAIKI (FILTER USER_ID)
    // ==========================================
    private void loadReportData() {
        String selectedMonthName = (String) monthCombo.getSelectedItem();
        int month = monthMap.get(selectedMonthName);
        int year = LocalDate.now().getYear(); 
        
        // Ambil ID User yang sedang login
        int currentUserId = UserSession.getUserId();

        double totalIncome = 0;
        double totalExpense = 0;
        DecimalFormat df = new DecimalFormat("#,##0");
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM");

        try {
            Connection conn = DatabaseConfig.getConnection();
            
            // 1. Query Summary (TAMBAHKAN WHERE user_id = ?)
            String sqlSum = "SELECT type, SUM(amount) as total FROM transactions WHERE user_id = ? AND MONTH(transaction_date) = ? AND YEAR(transaction_date) = ? GROUP BY type";
            PreparedStatement psSum = conn.prepareStatement(sqlSum);
            psSum.setInt(1, currentUserId); // Filter User
            psSum.setInt(2, month);
            psSum.setInt(3, year);
            ResultSet rsSum = psSum.executeQuery();
            
            while(rsSum.next()) {
                if(rsSum.getString("type").equalsIgnoreCase("Income")) {
                    totalIncome = rsSum.getDouble("total");
                } else {
                    totalExpense = rsSum.getDouble("total");
                }
            }
            
            lblIncomeVal.setText(df.format(totalIncome));
            lblExpenseVal.setText(df.format(totalExpense));
            lblBalanceVal.setText(df.format(totalIncome - totalExpense));

            // 2. Query Detail Tabel (TAMBAHKAN WHERE user_id = ?)
            tableModel.setRowCount(0); 
            String sqlTable = "SELECT transaction_date, category, description, type, amount FROM transactions WHERE user_id = ? AND MONTH(transaction_date) = ? AND YEAR(transaction_date) = ? ORDER BY transaction_date DESC";
            PreparedStatement psTable = conn.prepareStatement(sqlTable);
            psTable.setInt(1, currentUserId); // Filter User
            psTable.setInt(2, month);
            psTable.setInt(3, year);
            ResultSet rsTable = psTable.executeQuery();

            while(rsTable.next()) {
                String date = sdf.format(rsTable.getDate("transaction_date"));
                String cat = rsTable.getString("category") + " (" + rsTable.getString("description") + ")";
                double amt = rsTable.getDouble("amount");
                String type = rsTable.getString("type");
                
                String nominalStr;
                if (type.equalsIgnoreCase("Income")) {
                    nominalStr = "+ " + df.format(amt);
                } else {
                    nominalStr = "- " + df.format(amt);
                }

                tableModel.addRow(new Object[]{date, cat, nominalStr});
            }

            conn.close();
            
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Gagal memuat data laporan: " + e.getMessage());
        }
    }

    // --- HELPER CLASS ---
    static class RoundedPanel extends JPanel {
        private int radius;
        private Color bgColor;

        RoundedPanel(int radius, Color bgColor) {
            this.radius = radius;
            this.bgColor = bgColor;
            setOpaque(false); 
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bgColor);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
            super.paintComponent(g);
        }
    }
}
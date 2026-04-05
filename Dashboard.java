package lostandfound;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class Dashboard extends JFrame {

    private String username;
    private JPanel sidebar, contentPanel;
    private JButton activeButton = null;
    private JLabel totalLabel, lostLabel, foundLabel;
    private JTable table;
    private DefaultTableModel model;

    public Dashboard(String username) {
        this.username = username;
        initUI();
        loadStats();
        loadRecentActivity();
    }

    private void initUI() {
        setTitle("Dashboard");
        setSize(1100, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(null);

        // ===== SIDEBAR =====
        sidebar = new JPanel();
        sidebar.setBounds(0, 0, 220, 650);
        sidebar.setBackground(new Color(18, 18, 18));
        sidebar.setLayout(null);
        add(sidebar);

        JLabel logo = new JLabel("L&F System", SwingConstants.CENTER);
        logo.setBounds(20, 30, 180, 40);
        logo.setForeground(Color.WHITE);
        logo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        sidebar.add(logo);

        JButton dashBtn = createSidebarButton("Dashboard", 100);
        JButton lostBtn = createSidebarButton("Report Lost", 150);
        JButton foundBtn = createSidebarButton("Report Found", 200);
        JButton viewBtn = createSidebarButton("View Items", 250);
        JButton logoutBtn = createSidebarButton("Logout", 350);

        sidebar.add(dashBtn);
        sidebar.add(lostBtn);
        sidebar.add(foundBtn);
        sidebar.add(viewBtn);
        sidebar.add(logoutBtn);

        setActiveButton(dashBtn);

        JLabel user = new JLabel("Logged in: " + username);
        user.setBounds(20, 580, 180, 30);
        user.setForeground(Color.GRAY);
        sidebar.add(user);

        // ===== CONTENT =====
        contentPanel = new JPanel();
        contentPanel.setBounds(220, 0, 880, 650);
        contentPanel.setLayout(null);
        contentPanel.setBackground(new Color(30, 30, 30));
        add(contentPanel);

        JLabel title = new JLabel("Dashboard Overview");
        title.setBounds(30, 20, 300, 30);
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        contentPanel.add(title);

        // ===== CARDS =====
        totalLabel = createCard("Total", 30, 80, new Color(0, 120, 215));
        lostLabel = createCard("Lost", 310, 80, new Color(200, 50, 50));
        foundLabel = createCard("Found", 590, 80, new Color(50, 180, 90));

        contentPanel.add(totalLabel);
        contentPanel.add(lostLabel);
        contentPanel.add(foundLabel);

        // ===== RECENT ACTIVITY =====
        JLabel recent = new JLabel("Recent Activity");
        recent.setBounds(30, 250, 200, 25);
        recent.setForeground(Color.WHITE);
        recent.setFont(new Font("Segoe UI", Font.BOLD, 18));
        contentPanel.add(recent);

        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.setBounds(700, 250, 120, 30);
        contentPanel.add(refreshBtn);

        refreshBtn.addActionListener(e -> loadRecentActivity());

        // ===== TABLE =====
        model = new DefaultTableModel(
                new String[]{"ID", "Item", "Type", "Status", "Date"}, 0
        );

        table = new JTable(model);
        table.setRowHeight(28);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setForeground(Color.WHITE);
        table.setBackground(new Color(40, 40, 40));

        JTableHeader header = table.getTableHeader();
        header.setBackground(new Color(20, 20, 20));
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Segoe UI", Font.BOLD, 14));

        // ===== ALTERNATE ROW COLORS =====
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object val,
                                                           boolean isSel, boolean focus,
                                                           int row, int col) {

                Component c = super.getTableCellRendererComponent(t, val, isSel, focus, row, col);

                if (!isSel) {
                    c.setBackground(row % 2 == 0 ? new Color(45, 45, 45) : new Color(35, 35, 35));
                }

                c.setForeground(Color.WHITE);
                return c;
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBounds(30, 290, 800, 250);
        contentPanel.add(scroll);

        // ===== NAVIGATION =====
        lostBtn.addActionListener(e -> {
            dispose();
            new ReportLostItem(username).setVisible(true);
        });

        foundBtn.addActionListener(e -> {
            dispose();
            new ReportFoundItem(username).setVisible(true);
        });

        viewBtn.addActionListener(e -> {
            dispose();
            new ViewItems(username).setVisible(true);
        });

        logoutBtn.addActionListener(e -> {
            dispose();
            new LoginPage().setVisible(true);
        });
    }

    // ===== SIDEBAR BUTTON =====
    private JButton createSidebarButton(String text, int y) {
        JButton btn = new JButton(text) {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
                super.paintComponent(g);
            }
        };

        btn.setBounds(20, y, 180, 40);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBackground(new Color(30, 30, 30));

        btn.addActionListener(e -> setActiveButton(btn));

        return btn;
    }

    private void setActiveButton(JButton btn) {
        if (activeButton != null) {
            activeButton.setBackground(new Color(30, 30, 30));
        }
        activeButton = btn;
        btn.setBackground(new Color(0, 120, 215));
    }

    // ===== CARD =====
    private JLabel createCard(String title, int x, int y, Color color) {
        JLabel card = new JLabel() {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;

                // shadow
                g2.setColor(new Color(0, 0, 0, 100));
                g2.fillRoundRect(5, 5, getWidth() - 5, getHeight() - 5, 20, 20);

                // main card
                g2.setColor(color);
                g2.fillRoundRect(0, 0, getWidth() - 5, getHeight() - 5, 20, 20);
            }
        };

        card.setBounds(x, y, 240, 130);
        card.setLayout(null);

        JLabel t = new JLabel(title);
        t.setBounds(20, 10, 200, 25);
        t.setForeground(Color.WHITE);
        t.setFont(new Font("Segoe UI", Font.BOLD, 16));
        card.add(t);

        JLabel num = new JLabel("0");
        num.setBounds(20, 40, 200, 60);
        num.setForeground(Color.WHITE);
        num.setFont(new Font("Segoe UI", Font.BOLD, 36));
        card.add(num);

        card.putClientProperty("numLabel", num);

        return card;
    }

    // ===== LOAD STATS =====
    private void loadStats() {
        try {
            Connection conn = DBConnection.connect();
            Statement stmt = conn.createStatement();

            ResultSet total = stmt.executeQuery("SELECT COUNT(*) FROM items");
            int t = total.next() ? total.getInt(1) : 0;

            ResultSet lost = stmt.executeQuery("SELECT COUNT(*) FROM items WHERE type='LOST'");
            int l = lost.next() ? lost.getInt(1) : 0;

            ResultSet found = stmt.executeQuery("SELECT COUNT(*) FROM items WHERE type='FOUND'");
            int f = found.next() ? found.getInt(1) : 0;

            ((JLabel) totalLabel.getClientProperty("numLabel")).setText(String.valueOf(t));
            ((JLabel) lostLabel.getClientProperty("numLabel")).setText(String.valueOf(l));
            ((JLabel) foundLabel.getClientProperty("numLabel")).setText(String.valueOf(f));

            conn.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ===== LOAD ACTIVITY =====
    private void loadRecentActivity() {
        try {
            model.setRowCount(0);

            Connection conn = DBConnection.connect();
            Statement stmt = conn.createStatement();

            ResultSet rs = stmt.executeQuery(
                    "SELECT id, item_name, type, status, date_reported FROM items ORDER BY id DESC LIMIT 10"
            );

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("item_name"),
                        rs.getString("type"),
                        rs.getString("status"),
                        rs.getString("date_reported")
                });
            }

            conn.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
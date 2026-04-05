package lostandfound;

import javax.swing.*;
import javax.swing.event.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.io.FileWriter;
import java.sql.*;

public class ViewItems extends JFrame {

    private String username;
    private JTable table;
    private DefaultTableModel model;
    private JTextField searchField;

    public ViewItems(String username) {
        this.username = username;
        initUI();
        loadData("");
    }

    private void initUI() {
        setTitle("View Items");
        setSize(1100, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(null);

        // ===== BACKGROUND =====
        JPanel bg = new JPanel();
        bg.setBounds(0, 0, 1100, 650);
        bg.setBackground(new Color(26, 26, 26)); // #1a1a1a
        bg.setLayout(null);
        add(bg);

        // ===== TITLE =====
        JLabel title = new JLabel("All Items");
        title.setBounds(30, 20, 200, 30);
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        bg.add(title);

        // ===== BACK BUTTON =====
        JButton backBtn = new JButton("← Back");
        backBtn.setBounds(950, 20, 120, 30);
        styleButton(backBtn, new Color(44, 44, 44));
        bg.add(backBtn);

        backBtn.addActionListener(e -> {
            dispose();
            new Dashboard(username).setVisible(true);
        });

        // ===== SEARCH BAR =====
        searchField = new JTextField();
        searchField.setBounds(30, 70, 250, 35);
        searchField.setBackground(new Color(44, 44, 44));
        searchField.setForeground(Color.WHITE);
        searchField.setCaretColor(Color.WHITE);
        searchField.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        bg.add(searchField);

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { filter(); }
            public void removeUpdate(DocumentEvent e) { filter(); }
            public void changedUpdate(DocumentEvent e) { filter(); }
        });

        // ===== ACTION BUTTONS =====
        JButton resolveBtn = new JButton("Mark Resolved");
        resolveBtn.setBounds(300, 70, 160, 35);
        styleButton(resolveBtn, new Color(255, 193, 7)); // yellow
        bg.add(resolveBtn);

        JButton deleteBtn = new JButton("Delete");
        deleteBtn.setBounds(470, 70, 100, 35);
        styleButton(deleteBtn, new Color(220, 53, 69)); // red
        bg.add(deleteBtn);

        JButton exportBtn = new JButton("Export CSV");
        exportBtn.setBounds(900, 570, 160, 40);
        styleButton(exportBtn, new Color(26, 115, 232)); // blue
        bg.add(exportBtn);

        // ===== TABLE =====
        model = new DefaultTableModel(
                new String[]{"ID", "Item Name", "Type", "Category", "Location", "Date", "Status"}, 0
        );

        table = new JTable(model);
        table.setRowHeight(30);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setBackground(new Color(31, 31, 31));
        table.setForeground(Color.WHITE);
        table.setSelectionBackground(new Color(26, 115, 232));

        // HEADER STYLE
        JTableHeader header = table.getTableHeader();
        header.setBackground(Color.BLACK);
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Segoe UI", Font.BOLD, 14));

        // CUSTOM RENDERER
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object val,
                                                           boolean isSel, boolean focus,
                                                           int row, int col) {

                Component c = super.getTableCellRendererComponent(t, val, isSel, focus, row, col);

                if (!isSel) {
                    c.setBackground(row % 2 == 0 ?
                            new Color(42, 42, 42) : new Color(31, 31, 31));
                }

                // TYPE COLOR
                if (col == 2) {
                    String type = val.toString();
                    c.setForeground(type.equals("LOST") ? Color.RED : Color.GREEN);
                }
                // STATUS COLOR
                else if (col == 6) {
                    String status = val.toString();
                    if (status.equals("Resolved")) c.setForeground(Color.GRAY);
                    else c.setForeground(Color.WHITE);
                } else {
                    c.setForeground(Color.WHITE);
                }

                return c;
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBounds(30, 120, 1030, 430);
        bg.add(scroll);

        // ===== ACTIONS =====
        resolveBtn.addActionListener(e -> markResolved());
        deleteBtn.addActionListener(e -> deleteItem());
        exportBtn.addActionListener(e -> exportCSV());
    }

    // ===== LOAD DATA =====
    private void loadData(String search) {
        try {
            model.setRowCount(0);

            Connection conn = DBConnection.connect();
            PreparedStatement pst = conn.prepareStatement(
                    "SELECT * FROM items WHERE item_name LIKE ?"
            );
            pst.setString(1, "%" + search + "%");

            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("item_name"),
                        rs.getString("type"),
                        rs.getString("category"),
                        rs.getString("location"),
                        rs.getString("date_reported"),
                        rs.getString("status")
                });
            }

            conn.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void filter() {
        loadData(searchField.getText());
    }

    // ===== MARK RESOLVED =====
    private void markResolved() {
        int row = table.getSelectedRow();
        if (row == -1) return;

        int id = (int) model.getValueAt(row, 0);

        try {
            Connection conn = DBConnection.connect();
            PreparedStatement pst = conn.prepareStatement(
                    "UPDATE items SET status='Resolved' WHERE id=?"
            );
            pst.setInt(1, id);
            pst.executeUpdate();
            conn.close();

            filter();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ===== DELETE =====
    private void deleteItem() {
        int row = table.getSelectedRow();
        if (row == -1) return;

        int id = (int) model.getValueAt(row, 0);

        int confirm = JOptionPane.showConfirmDialog(this, "Delete this item?");
        if (confirm != 0) return;

        try {
            Connection conn = DBConnection.connect();
            PreparedStatement pst = conn.prepareStatement(
                    "DELETE FROM items WHERE id=?"
            );
            pst.setInt(1, id);
            pst.executeUpdate();
            conn.close();

            filter();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ===== EXPORT CSV =====
    private void exportCSV() {
        try {
            String path = System.getProperty("user.home") + "/Desktop/items.csv";
            FileWriter fw = new FileWriter(path);

            for (int i = 0; i < model.getColumnCount(); i++) {
                fw.write(model.getColumnName(i) + ",");
            }
            fw.write("\n");

            for (int i = 0; i < model.getRowCount(); i++) {
                for (int j = 0; j < model.getColumnCount(); j++) {
                    fw.write(model.getValueAt(i, j).toString() + ",");
                }
                fw.write("\n");
            }

            fw.close();
            JOptionPane.showMessageDialog(this, "Exported to Desktop!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ===== BUTTON STYLE =====
    private void styleButton(JButton btn, Color color) {
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder());
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(color.brighter());
            }

            public void mouseExited(MouseEvent e) {
                btn.setBackground(color);
            }
        });
    }
}
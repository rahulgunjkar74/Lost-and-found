package lostandfound;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.Connection;
import java.sql.PreparedStatement;

public class ReportFoundItem extends JFrame {

    private String username;

    private JTextField nameField, locationField, whereFoundField, dateField;
    private JComboBox<String> categoryBox;
    private JTextArea descriptionArea;

    private JLabel errorLabel, successLabel;

    public ReportFoundItem(String username) {
        this.username = username;
        initUI();
    }

    private void initUI() {
        setTitle("Report Found Item");
        setSize(600, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(null);

        // ===== BACKGROUND =====
        JPanel bg = new JPanel();
        bg.setBounds(0, 0, 600, 650);
        bg.setBackground(new Color(26, 26, 26)); // #1a1a1a
        bg.setLayout(null);
        add(bg);

        // ===== BACK BUTTON =====
        JButton backBtn = new JButton("← Back");
        backBtn.setBounds(20, 20, 100, 30);
        styleButton(backBtn, new Color(44, 44, 44));
        bg.add(backBtn);

        backBtn.addActionListener(e -> {
            dispose();
            new Dashboard(username).setVisible(true);
        });

        // ===== CARD =====
        JPanel card = new JPanel() {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setColor(new Color(44, 44, 44));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 25, 25);
            }
        };
        card.setBounds(80, 70, 420, 500);
        card.setLayout(null);
        card.setOpaque(false);
        bg.add(card);

        JLabel title = new JLabel("Report Found Item");
        title.setBounds(100, 20, 250, 30);
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        card.add(title);

        // ===== FIELDS =====
        card.add(label("Item Name *", 70));
        nameField = field(100, card);

        card.add(label("Category *", 140));
        categoryBox = new JComboBox<>(new String[]{
                "Electronics", "Clothing", "Documents", "Accessories", "Other"
        });
        categoryBox.setBounds(40, 170, 340, 35);
        categoryBox.setBackground(new Color(60, 60, 60));
        categoryBox.setForeground(Color.WHITE);
        card.add(categoryBox);

        card.add(label("Location *", 210));
        locationField = field(240, card);

        card.add(label("Where Found *", 280));
        whereFoundField = field(310, card);

        card.add(label("Date (dd/mm/yyyy) *", 350));
        dateField = field(380, card);

        card.add(label("Description", 420));
        descriptionArea = new JTextArea();
        descriptionArea.setBounds(40, 450, 340, 60);
        descriptionArea.setBackground(new Color(60, 60, 60));
        descriptionArea.setForeground(Color.WHITE);
        descriptionArea.setCaretColor(Color.WHITE);
        descriptionArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        card.add(descriptionArea);

        // ===== ERROR + SUCCESS =====
        errorLabel = new JLabel("");
        errorLabel.setBounds(40, 515, 300, 20);
        errorLabel.setForeground(Color.RED);
        card.add(errorLabel);

        successLabel = new JLabel("");
        successLabel.setBounds(40, 515, 300, 20);
        successLabel.setForeground(new Color(0, 200, 0));
        card.add(successLabel);

        // ===== SUBMIT BUTTON =====
        JButton submitBtn = new JButton("Submit");
        submitBtn.setBounds(140, 520, 140, 40);
        styleButton(submitBtn, new Color(26, 115, 232)); // blue
        card.add(submitBtn);

        submitBtn.addActionListener(e -> submit());
    }

    // ===== LABEL =====
    private JLabel label(String text, int y) {
        JLabel l = new JLabel(text);
        l.setBounds(40, y, 300, 20);
        l.setForeground(Color.WHITE);
        return l;
    }

    // ===== FIELD =====
    private JTextField field(int y, JPanel panel) {
        JTextField f = new JTextField();
        f.setBounds(40, y, 340, 35);
        f.setBackground(new Color(60, 60, 60));
        f.setForeground(Color.WHITE);
        f.setCaretColor(Color.WHITE);
        f.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.add(f);
        return f;
    }

    // ===== SUBMIT LOGIC =====
    private void submit() {
        errorLabel.setText("");
        successLabel.setText("");

        String name = nameField.getText();
        String category = categoryBox.getSelectedItem().toString();
        String location = locationField.getText();
        String whereFound = whereFoundField.getText();
        String date = dateField.getText();
        String desc = descriptionArea.getText();

        if (name.isEmpty() || location.isEmpty() || whereFound.isEmpty() || date.isEmpty()) {
            errorLabel.setText("Please fill all required fields (*)");
            return;
        }

        try {
            Connection conn = DBConnection.connect();

            String sql = "INSERT INTO items (item_name, type, category, location, date_reported, description, status) VALUES (?,?,?,?,?,?,?)";

            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setString(1, name);
            pst.setString(2, "FOUND");
            pst.setString(3, category);
            pst.setString(4, location + " | Found at: " + whereFound);
            pst.setString(5, date);
            pst.setString(6, desc);
            pst.setString(7, "Open");

            pst.executeUpdate();
            conn.close();

            successLabel.setText("Item reported successfully!");

            // CLEAR FORM
            nameField.setText("");
            locationField.setText("");
            whereFoundField.setText("");
            dateField.setText("");
            descriptionArea.setText("");

        } catch (Exception e) {
            e.printStackTrace();
            errorLabel.setText("Database error");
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
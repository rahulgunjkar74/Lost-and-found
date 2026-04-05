package lostandfound;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class LoginPage extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JLabel errorLabel;
    private boolean showPassword = false;

    public LoginPage() {
        initUI();
    }

    private void initUI() {
        setTitle("Login");
        setSize(500, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(null);

        // ===== GRADIENT BACKGROUND =====
        JPanel bg = new JPanel() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                GradientPaint gp = new GradientPaint(
                        0, 0, new Color(26, 26, 26),
                        0, getHeight(), new Color(44, 44, 44)
                );
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        bg.setBounds(0, 0, 500, 600);
        bg.setLayout(null);
        add(bg);

        // ===== CARD =====
        JPanel card = new JPanel() {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);
            }
        };
        card.setBounds(75, 120, 350, 350);
        card.setLayout(null);
        card.setOpaque(false);
        bg.add(card);

        // ===== TITLE =====
        JLabel title = new JLabel("L&F System");
        title.setBounds(100, 30, 200, 30);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(Color.BLACK);
        card.add(title);

        // ===== USERNAME =====
        JLabel userLabel = new JLabel("Username");
        userLabel.setBounds(40, 80, 100, 20);
        userLabel.setForeground(Color.BLACK);
        card.add(userLabel);

        usernameField = new JTextField();
        usernameField.setBounds(40, 105, 270, 35);
        styleField(usernameField);
        card.add(usernameField);

        // ===== PASSWORD =====
        JLabel passLabel = new JLabel("Password");
        passLabel.setBounds(40, 150, 100, 20);
        passLabel.setForeground(Color.BLACK);
        card.add(passLabel);

        passwordField = new JPasswordField();
        passwordField.setBounds(40, 175, 230, 35);
        styleField(passwordField);
        passwordField.setEchoChar('•');
        card.add(passwordField);

        // ===== SHOW/HIDE BUTTON =====
        JButton toggleBtn = new JButton("👁");
        toggleBtn.setBounds(275, 175, 35, 35);
        toggleBtn.setFocusPainted(false);
        toggleBtn.setBorder(BorderFactory.createEmptyBorder());
        toggleBtn.setBackground(new Color(220, 220, 220));
        card.add(toggleBtn);

        toggleBtn.addActionListener(e -> togglePassword());

        // ===== ERROR LABEL =====
        errorLabel = new JLabel("");
        errorLabel.setBounds(40, 215, 250, 20);
        errorLabel.setForeground(Color.RED);
        card.add(errorLabel);

        // ===== LOGIN BUTTON =====
        JButton loginBtn = new JButton("Login");
        loginBtn.setBounds(40, 250, 270, 40);
        styleButton(loginBtn);
        card.add(loginBtn);

        loginBtn.addActionListener(e -> login());

        passwordField.addActionListener(e -> login());
    }

    // ===== FIELD STYLE =====
    private void styleField(JTextField field) {
        field.setBackground(new Color(240, 240, 240));
        field.setForeground(Color.BLACK);
        field.setCaretColor(Color.BLACK);
        field.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
    }

    // ===== BUTTON STYLE =====
    private void styleButton(JButton btn) {
        btn.setBackground(new Color(26, 115, 232));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder());
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(new Color(66, 133, 244));
            }

            public void mouseExited(MouseEvent e) {
                btn.setBackground(new Color(26, 115, 232));
            }
        });
    }

    // ===== TOGGLE PASSWORD =====
    private void togglePassword() {
        if (showPassword) {
            passwordField.setEchoChar('•');
            showPassword = false;
        } else {
            passwordField.setEchoChar((char) 0);
            showPassword = true;
        }
    }

    // ===== LOGIN LOGIC =====
    private void login() {
        String user = usernameField.getText();
        String pass = String.valueOf(passwordField.getPassword());

        if (user.equals("admin") && pass.equals("admin123")) {
            dispose();
            new Dashboard(user).setVisible(true);
        } else {
            errorLabel.setText("Invalid username or password");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginPage().setVisible(true));
    }
}
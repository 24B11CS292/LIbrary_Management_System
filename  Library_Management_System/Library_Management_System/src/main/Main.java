package main;

import service.AuthService;
import ui.StudentUI;
import ui.LibrarianUI;

import javax.swing.*;
import java.awt.*;

public class Main extends JFrame {
    private JPanel rightCard;

    public Main() {
        setTitle("Library Management System - Home");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        add(headerPanel(), BorderLayout.NORTH);

        JPanel bgPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                ImageIcon bg = new ImageIcon("library.jpg");
                g.drawImage(bg.getImage(), 0, 0, getWidth(), getHeight(), this);
                g.setColor(new Color(0, 0, 0, 120));
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };

        JLabel heroText = new JLabel("Welcome to Library Management System", SwingConstants.CENTER);
        heroText.setFont(new Font("Arial", Font.BOLD, 28));
        heroText.setForeground(Color.WHITE);
        bgPanel.add(heroText, BorderLayout.CENTER);

        rightCard = new JPanel(new BorderLayout());
        rightCard.setOpaque(false);
        bgPanel.add(rightCard, BorderLayout.EAST);

        add(bgPanel, BorderLayout.CENTER);
        setVisible(true);
    }

    private JPanel headerPanel() {
        JPanel header = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 10));
        header.setBackground(new Color(0, 105, 92));
        String[] navItems = {"Home", "Login", "Register"};
        for (String item : navItems) {
            JButton navBtn = new JButton(item);
            navBtn.setForeground(Color.WHITE);
            navBtn.setBackground(new Color(0, 105, 92));
            navBtn.setFont(new Font("Arial", Font.BOLD, 14));
            navBtn.setBorderPainted(false);
            navBtn.setFocusPainted(false);
            navBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));

            if (item.equals("Home")) navBtn.addActionListener(e -> showHome());
            if (item.equals("Login")) navBtn.addActionListener(e -> showLogin());
            if (item.equals("Register")) navBtn.addActionListener(e -> showRegister());

            header.add(navBtn);
        }
        return header;
    }

    private void showHome() {
        rightCard.removeAll();
        rightCard.revalidate();
        rightCard.repaint();
    }

    private void showLogin() {
        rightCard.removeAll();
        rightCard.add(createLoginPanel(), BorderLayout.CENTER);
        rightCard.revalidate();
        rightCard.repaint();
    }

    private void showRegister() {
        rightCard.removeAll();
        rightCard.add(createRegisterPanel(), BorderLayout.CENTER);
        rightCard.revalidate();
        rightCard.repaint();
    }

    private JTextField styledTextField() {
        JTextField field = new JTextField();
        field.setPreferredSize(new Dimension(250, 35));
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(180,180,180), 1, true),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        return field;
    }

    private JPasswordField styledPasswordField() {
        JPasswordField field = new JPasswordField();
        field.setPreferredSize(new Dimension(250, 35));
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(180,180,180), 1, true),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        field.setEchoChar('\u2022');
        return field;
    }

    private void showStyledMessage(Component parent, String text, boolean success) {
        JLabel msg = new JLabel(text);
        msg.setFont(new Font("Segoe UI", Font.BOLD, 14));
        msg.setForeground(success ? new Color(0, 128, 0) : Color.RED);

        JPanel panel = new JPanel();
        panel.setBackground(success ? new Color(230, 255, 230) : new Color(255, 230, 230));
        panel.add(msg);

        JOptionPane.showMessageDialog(parent, panel,
            success ? "Success" : "Error",
            success ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);
    }

    // Login card
    private JPanel createLoginPanel() {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Color.WHITE);
        card.setPreferredSize(new Dimension(350, 400));
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0,0,8,8,new Color(200,200,200)),
            BorderFactory.createEmptyBorder(30, 40, 30, 40)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        JLabel heading = new JLabel("Login");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 22));
        heading.setForeground(new Color(44, 62, 80));
        gbc.gridx = 0; gbc.gridy = 0;
        card.add(heading, gbc);

        // Back button
        gbc.gridy = 1;
        JButton backBtn = new JButton("← Back");
        backBtn.setFocusPainted(false);
        backBtn.setBorderPainted(false);
        backBtn.setContentAreaFilled(false);
        backBtn.setForeground(new Color(100, 100, 100));
        backBtn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        backBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backBtn.addActionListener(e -> showHome());
        card.add(backBtn, gbc);

        // Username
        gbc.gridy = 2;
        card.add(new JLabel("Username / RollNo:"), gbc);
        gbc.gridy = 3;
        JTextField usernameField = styledTextField();
        card.add(usernameField, gbc);

        // Password
        gbc.gridy = 4;
        card.add(new JLabel("Password:"), gbc);
        gbc.gridy = 5;
        JPasswordField passwordField = styledPasswordField();
        JButton eyeBtn = new JButton("👁");
        eyeBtn.setPreferredSize(new Dimension(45, 35));
        eyeBtn.setBackground(Color.BLACK);
        eyeBtn.setForeground(Color.WHITE);
        eyeBtn.setFocusPainted(false);
        eyeBtn.setBorder(BorderFactory.createLineBorder(new Color(80,80,80)));
        eyeBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        eyeBtn.addActionListener(e -> {
            if (passwordField.getEchoChar() == '\u2022') {
                passwordField.setEchoChar((char)0);
                eyeBtn.setText("🙈");
            } else {
                passwordField.setEchoChar('\u2022');
                eyeBtn.setText("👁");
            }
        });
        JPanel passPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        passPanel.setBackground(Color.WHITE);
        passPanel.add(passwordField);
        passPanel.add(eyeBtn);
        card.add(passPanel, gbc);

        // Login button
        gbc.gridy = 6;
        JButton loginButton = new JButton("Login");
        loginButton.setBackground(new Color(0, 150, 136));
        loginButton.setForeground(Color.WHITE);
        loginButton.setFont(new Font("Arial", Font.BOLD, 16));
        card.add(loginButton, gbc);

        // Link to Register
        gbc.gridy = 7;
        JLabel registerLink = new JLabel("Don't have an account? Register here");
        registerLink.setForeground(new Color(30, 136, 229));
        registerLink.setCursor(new Cursor(Cursor.HAND_CURSOR));
        registerLink.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                showRegister();
            }
        });
        card.add(registerLink, gbc);

        // AuthService integration
        loginButton.addActionListener(e -> {
            String user = usernameField.getText();
            String password = new String(passwordField.getPassword());

            String result = AuthService.loginStudent(user, password);
            if (result != null) {
                String[] parts = result.split(":");
                int studentId = Integer.parseInt(parts[1]);
                String studentName = parts[2];
                showStyledMessage(this, "Student login successful!", true);
                new StudentUI(studentId, studentName);
                dispose();
                return;
            }

            result = AuthService.loginLibrarian(user, password);
            if (result != null) {
                showStyledMessage(this, "Librarian login successful!", true);
                new LibrarianUI();
                dispose();
                return;
            }

            showStyledMessage(this, "Invalid credentials!", false);
        });

        return card;
    }

    // Register card
    private JPanel createRegisterPanel() {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Color.WHITE);
        card.setPreferredSize(new Dimension(350, 500));
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0,0,8,8,new Color(200,200,200)),
            BorderFactory.createEmptyBorder(30, 40, 30, 40)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        JLabel heading = new JLabel("Register");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 22));
        heading.setForeground(new Color(44, 62, 80));
        gbc.gridx = 0; gbc.gridy = 0;
        card.add(heading, gbc);

        // Back button
        gbc.gridy = 1;
        JButton backBtn = new JButton("← Back");
        backBtn.setFocusPainted(false);
        backBtn.setBorderPainted(false);
        backBtn.setContentAreaFilled(false);
        backBtn.setForeground(new Color(100, 100, 100));
        backBtn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        backBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backBtn.addActionListener(e -> showHome());
        card.add(backBtn, gbc);

        // Username
        gbc.gridy = 2;
        card.add(new JLabel("Username:"), gbc);
        gbc.gridy = 3;
        JTextField usernameField = styledTextField();
        card.add(usernameField, gbc);

        // Roll Number
        gbc.gridy = 4;
        card.add(new JLabel("Roll Number:"), gbc);
        gbc.gridy = 5;
        JTextField rollnoField = styledTextField();
        card.add(rollnoField, gbc);

        // Password
        gbc.gridy = 6;
        card.add(new JLabel("Password:"), gbc);
        gbc.gridy = 7;
        JPasswordField passwordField = styledPasswordField();
        JButton eyeBtn = new JButton("👁");
        eyeBtn.setPreferredSize(new Dimension(45, 35));
        eyeBtn.setBackground(Color.BLACK);
        eyeBtn.setForeground(Color.WHITE);
        eyeBtn.setFocusPainted(false);
        eyeBtn.setBorder(BorderFactory.createLineBorder(new Color(80,80,80)));
        eyeBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        eyeBtn.addActionListener(e -> {
            if (passwordField.getEchoChar() == '\u2022') {
                passwordField.setEchoChar((char)0);
                eyeBtn.setText("🙈");
            } else {
                passwordField.setEchoChar('\u2022');
                eyeBtn.setText("👁");
            }
        });
        JPanel passPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        passPanel.setBackground(Color.WHITE);
        passPanel.add(passwordField);
        passPanel.add(eyeBtn);
        card.add(passPanel, gbc);

        // Confirm Password
        gbc.gridy = 8;
        card.add(new JLabel("Confirm Password:"), gbc);
        gbc.gridy = 9;
        JPasswordField confirmField = styledPasswordField();
        JButton eyeBtnConfirm = new JButton("👁");
        eyeBtnConfirm.setPreferredSize(new Dimension(45, 35));
        eyeBtnConfirm.setBackground(Color.BLACK);
        eyeBtnConfirm.setForeground(Color.WHITE);
        eyeBtnConfirm.setFocusPainted(false);
        eyeBtnConfirm.setBorder(BorderFactory.createLineBorder(new Color(80,80,80)));
        eyeBtnConfirm.setCursor(new Cursor(Cursor.HAND_CURSOR));
        eyeBtnConfirm.addActionListener(e -> {
            if (confirmField.getEchoChar() == '\u2022') {
                confirmField.setEchoChar((char)0);
                eyeBtnConfirm.setText("🙈");
            } else {
                confirmField.setEchoChar('\u2022');
                eyeBtnConfirm.setText("👁");
            }
        });
        JPanel confirmPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        confirmPanel.setBackground(Color.WHITE);
        confirmPanel.add(confirmField);
        confirmPanel.add(eyeBtnConfirm);
        card.add(confirmPanel, gbc);

        // Register button
        gbc.gridy = 10;
        JButton registerButton = new JButton("Register");
        registerButton.setBackground(new Color(30, 136, 229));
        registerButton.setForeground(Color.WHITE);
        registerButton.setFont(new Font("Arial", Font.BOLD, 16));
        card.add(registerButton, gbc);

        // Link to Login
        gbc.gridy = 11;
        JLabel loginLink = new JLabel("Already registered? Login here");
        loginLink.setForeground(new Color(0, 150, 136));
        loginLink.setCursor(new Cursor(Cursor.HAND_CURSOR));
        loginLink.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                showLogin();
            }
        });
        card.add(loginLink, gbc);

        // AuthService integration
        registerButton.addActionListener(e -> {
            String username = usernameField.getText();
            String rollno = rollnoField.getText();
            String password = new String(passwordField.getPassword());
            String confirmPassword = new String(confirmField.getPassword());

            boolean success = AuthService.registerStudent(username, password, confirmPassword, rollno);
            showStyledMessage(this,
                success ? "Registration successful!" : "Registration failed.",
                success);
        });

        return card;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::new);
    }
}
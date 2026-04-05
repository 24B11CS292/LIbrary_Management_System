package ui;

import service.AuthService;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class RegisterUI extends JFrame {
    private JTextField usernameField, rollnoField;
    private JPasswordField passwordField, confirmPasswordField;

    public RegisterUI() {
        setTitle("Library Management System - Register");
        setSize(500, 400);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        // Heading
        JLabel heading = new JLabel("Register", SwingConstants.CENTER);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 22));
        heading.setForeground(new Color(44, 62, 80));
        add(heading, BorderLayout.NORTH);

        // Card-style panel
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200,200,200), 1),
            BorderFactory.createEmptyBorder(20, 40, 20, 40)
        ));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;

        // Username
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Username:"), gbc);
        usernameField = new JTextField(15);
        gbc.gridx = 1;
        panel.add(usernameField, gbc);

        // Roll Number
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Roll Number:"), gbc);
        rollnoField = new JTextField(15);
        gbc.gridx = 1;
        panel.add(rollnoField, gbc);

        // New Password with eye button
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("New Password:"), gbc);
        passwordField = new JPasswordField(15);
        JButton eyeBtn = new JButton("👁");
        eyeBtn.setMargin(new Insets(0,0,0,0));
        eyeBtn.setPreferredSize(new Dimension(35, 25));
        eyeBtn.setBackground(new Color(230, 230, 230));
        eyeBtn.setBorder(BorderFactory.createLineBorder(new Color(200,200,200)));
        eyeBtn.addActionListener(e -> togglePassword(passwordField));

        JPanel passPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        passPanel.setBackground(Color.WHITE);
        passPanel.add(passwordField);
        passPanel.add(eyeBtn);
        gbc.gridx = 1;
        panel.add(passPanel, gbc);

        // Confirm Password
        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(new JLabel("Confirm Password:"), gbc);
        confirmPasswordField = new JPasswordField(15);
        gbc.gridx = 1;
        panel.add(confirmPasswordField, gbc);

        // Register button
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        JButton registerButton = new JButton("Register");
        registerButton.setBackground(new Color(30, 136, 229));
        registerButton.setForeground(Color.WHITE);
        registerButton.setFont(new Font("Arial", Font.BOLD, 16));
        registerButton.addActionListener(this::registerAction);

        // Hover effect
        registerButton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                registerButton.setBackground(new Color(40, 156, 249));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                registerButton.setBackground(new Color(30, 136, 229));
            }
        });

        panel.add(registerButton, gbc);

        add(panel, BorderLayout.CENTER);
        getContentPane().setBackground(new Color(245, 247, 250));
        setVisible(true);
    }

    private void togglePassword(JPasswordField field) {
        if (field.getEchoChar() == '\u2022') {
            field.setEchoChar((char)0); // show
        } else {
            field.setEchoChar('\u2022'); // hide
        }
    }

    private void registerAction(ActionEvent e) {
        String username = usernameField.getText();
        String rollno = rollnoField.getText();
        String password = new String(passwordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());

        boolean success = AuthService.registerStudent(username, password, confirmPassword, rollno);
        JOptionPane.showMessageDialog(this, success ? "Registration successful!" : "Registration failed.");
    }
}
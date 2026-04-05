package ui;

import service.AuthService;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class LoginUI extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;

    public LoginUI() {
        setTitle("Library Management System - Login");
        setSize(500, 300);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        // Heading
        JLabel heading = new JLabel("Library Login", SwingConstants.CENTER);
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
        panel.add(new JLabel("Username / RollNo:"), gbc);
        usernameField = new JTextField(15);
        gbc.gridx = 1;
        panel.add(usernameField, gbc);

        // Password with eye button
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Password:"), gbc);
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

        // Login button
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        JButton loginButton = new JButton("Login");
        loginButton.setBackground(new Color(0, 150, 136));
        loginButton.setForeground(Color.WHITE);
        loginButton.setFont(new Font("Arial", Font.BOLD, 16));
        loginButton.addActionListener(this::loginAction);

        // Hover effect
        loginButton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                loginButton.setBackground(new Color(0, 180, 156));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                loginButton.setBackground(new Color(0, 150, 136));
            }
        });

        panel.add(loginButton, gbc);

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

    private void loginAction(ActionEvent e) {
        String user = usernameField.getText();
        String password = new String(passwordField.getPassword());

        String result = AuthService.loginStudent(user, password);
        if (result != null) {
            String[] parts = result.split(":");
            int studentId = Integer.parseInt(parts[1]);
            String studentName = parts[2];

            JOptionPane.showMessageDialog(this, "Student login successful!");
            new StudentUI(studentId, studentName);
            dispose();
            return;
        }

        result = AuthService.loginLibrarian(user, password);
        if (result != null) {
            JOptionPane.showMessageDialog(this, "Librarian login successful!");
            new LibrarianUI();
            dispose();
            return;
        }

        JOptionPane.showMessageDialog(this, "Invalid credentials.");
    }
}
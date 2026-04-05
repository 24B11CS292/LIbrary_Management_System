package ui;

import service.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class StudentUI extends JFrame {

    private int studentId;
    private String studentName;
    private JPanel mainContent;

    public StudentUI(int studentId, String studentName) {
        this.studentId = studentId;
        this.studentName = studentName;

        setTitle("Library Management System");
        setSize(1100, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // HEADER
        JLabel header = new JLabel("  Welcome, " + studentName);
        header.setFont(new Font("Segoe UI", Font.BOLD, 20));
        header.setForeground(Color.WHITE);
        header.setOpaque(true);
        header.setBackground(new Color(15, 23, 42));
        header.setPreferredSize(new Dimension(100, 60));
        add(header, BorderLayout.NORTH);

        // SIDEBAR
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(220, getHeight()));
        sidebar.setBackground(new Color(15, 23, 42));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 15, 20, 15));

        JButton booksBtn = createSidebarButton("📚 Books");
        JButton submitBtn = createSidebarButton("📖 Submit Book");
        JButton notifBtn = createSidebarButton("🔔 Notifications");
        JButton backBtn = createSidebarButton("🏠 Dashboard");
        JButton logoutBtn = createSidebarButton("🚪 Logout");

        sidebar.add(booksBtn);
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(submitBtn);
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(notifBtn);
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(backBtn);
        sidebar.add(Box.createVerticalGlue());
        sidebar.add(logoutBtn);

        add(sidebar, BorderLayout.WEST);

        mainContent = new JPanel(new BorderLayout());
        add(mainContent, BorderLayout.CENTER);

        // ACTIONS
        booksBtn.addActionListener(e -> showBooksPanel());
        submitBtn.addActionListener(e -> switchPanel(showSubmitBookPanel()));
        notifBtn.addActionListener(e -> showNotifications());
        backBtn.addActionListener(e -> showDashboard());
        logoutBtn.addActionListener(e -> dispose());

        showDashboard();
        setVisible(true);
    }

    private JButton createSidebarButton(String text) {
        JButton btn = new JButton(text);
        btn.setMaximumSize(new Dimension(200, 45));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setBackground(new Color(30, 41, 59));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        btn.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(new Color(59, 130, 246));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(new Color(30, 41, 59));
            }
        });

        return btn;
    }

    private void showDashboard() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 40, 40));
        panel.setBackground(new Color(241, 245, 249));

        panel.add(makeCard("📖 Borrowed", StudentService.getTakenBooks(studentId).length));
        panel.add(makeCard("🔔 Notifications", NotificationService.getNotificationsForStudent(studentId).length));

        switchPanel(panel);
    }

    private JPanel makeCard(String title, int value) {
        JPanel card = new JPanel();
        card.setPreferredSize(new Dimension(200, 120));
        card.setBackground(new Color(59, 130, 246));
        card.setLayout(new BorderLayout());

        JLabel t = new JLabel(title);
        t.setForeground(Color.WHITE);

        JLabel v = new JLabel(String.valueOf(value), SwingConstants.CENTER);
        v.setFont(new Font("Segoe UI", Font.BOLD, 28));
        v.setForeground(Color.WHITE);

        card.add(t, BorderLayout.NORTH);
        card.add(v, BorderLayout.CENTER);

        return card;
    }

    private void showBooksPanel() {
        JTabbedPane tabs = new JTabbedPane();

        tabs.add("Borrow Book", borrowBookPanel());
        tabs.add("Search Book", searchBookPanel());
        tabs.add("Request Book", requestBookPanel());
        tabs.add("My Records", myRecordsPanel());

        switchPanel(tabs);
    }

    private JPanel borrowBookPanel() {
        return createForm("Submit Borrow Request", (book, author) -> {
            boolean ok = BorrowService.borrowBook(studentId, "", book, author, 1);
            JOptionPane.showMessageDialog(this, ok ? "Borrow request submitted" : "Failed");
            showDashboard();
        });
    }

    private JPanel requestBookPanel() {
        return createForm("Submit Book Request", (book, author) -> {
            boolean ok = BorrowService.requestBook(studentId, book, author);
            JOptionPane.showMessageDialog(this, ok ? "Request submitted" : "Failed");
            showDashboard();
        });
    }

    private JPanel showSubmitBookPanel() {
        return createForm("Submit Book", (book, author) -> {
            boolean ok = BorrowService.requestBook(studentId, book, author);
            JOptionPane.showMessageDialog(this, ok ? "Book submitted successfully" : "Failed");
            showDashboard();
        });
    }

    private JPanel createForm(String btnText, FormAction action) {
        JPanel outer = new JPanel(new GridBagLayout());
        outer.setBackground(new Color(241, 245, 249));

        JPanel form = new JPanel(new GridLayout(3, 2, 10, 10));
        form.setPreferredSize(new Dimension(400, 200));
        form.setBackground(Color.WHITE);

        JTextField bookField = new JTextField();
        JTextField authorField = new JTextField();

        JButton btn = new JButton(btnText);
        btn.setBackground(new Color(59, 130, 246));
        btn.setForeground(Color.WHITE);

        btn.addActionListener(e -> action.execute(bookField.getText(), authorField.getText()));

        form.add(new JLabel("Book Name:"));
        form.add(bookField);
        form.add(new JLabel("Author Name:"));
        form.add(authorField);
        form.add(new JLabel(""));
        form.add(btn);

        outer.add(form);
        return outer;
    }

    private JPanel searchBookPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(new Color(241, 245, 249));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel topContainer = new JPanel();
        topContainer.setLayout(new BoxLayout(topContainer, BoxLayout.Y_AXIS));
        topContainer.setBackground(new Color(241, 245, 249));

        JPanel searchPanel = new JPanel(new BorderLayout(10, 10));
        JTextField searchField = new JTextField();
        JButton searchBtn = new JButton("Search");

        searchPanel.add(searchField, BorderLayout.CENTER);
        searchPanel.add(searchBtn, BorderLayout.EAST);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton sortBtn = new JButton("Sort All Books");
        JButton availableBtn = new JButton("Available Books");
        JButton issuedBtn = new JButton("Issued Books");

        buttonPanel.add(sortBtn);
        buttonPanel.add(availableBtn);
        buttonPanel.add(issuedBtn);

        topContainer.add(searchPanel);
        topContainer.add(buttonPanel);

        panel.add(topContainer, BorderLayout.NORTH);

        JTable table = new JTable();
        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);

        searchBtn.addActionListener(e ->
                table.setModel(new DefaultTableModel(
                        BookService.searchBooks(searchField.getText()),
                        new String[]{"ID", "Name", "Author", "Qty", "Category"})));

        sortBtn.addActionListener(e ->
                table.setModel(new DefaultTableModel(
                        BookService.getAllBooksSorted(),
                        new String[]{"ID", "Name", "Author", "Qty", "Category"})));

        availableBtn.addActionListener(e ->
                table.setModel(new DefaultTableModel(
                        BookService.getAvailableBooks(),
                        new String[]{"ID", "Name", "Author", "Qty", "Category"})));

        issuedBtn.addActionListener(e ->
                table.setModel(new DefaultTableModel(
                        BookService.getIssuedBooks(),
                        new String[]{"ID", "Name", "Author", "Student", "Date"})));

        return panel;
    }

    private JScrollPane myRecordsPanel() {
        JTable table = new JTable(new DefaultTableModel(
                StudentService.getTakenBooks(studentId),
                new String[]{"Book", "Author", "Qty", "Borrow Date", "Submission Date", "Return Date", "Fine", "Status"}
        ));
        return new JScrollPane(table);
    }

    private void showNotifications() {
        JTable table = new JTable(new DefaultTableModel(
                NotificationService.getNotificationsForStudent(studentId),
                new String[]{"Message", "Date"}
        ));
        switchPanel(new JScrollPane(table));
    }

    private void switchPanel(Component panel) {
        mainContent.removeAll();
        mainContent.add(panel, BorderLayout.CENTER);
        mainContent.revalidate();
        mainContent.repaint();
    }

    interface FormAction {
        void execute(String book, String author);
    }
}
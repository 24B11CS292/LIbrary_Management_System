package ui;

import service.BookService;
import service.BorrowDetailsService;
import service.RequestService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class LibrarianUI extends JFrame {

    private String librarianName;
    private JPanel mainContent;

    public LibrarianUI() {
        this("Librarian");
    }

    public LibrarianUI(String librarianName) {
        this.librarianName = librarianName;

        setTitle("Library Management System - Librarian Panel");
        setSize(1100, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // 🔷 HEADER
        JLabel heading = new JLabel("  Welcome, " + librarianName);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 20));
        heading.setForeground(Color.WHITE);
        heading.setOpaque(true);
        heading.setBackground(new Color(15, 23, 42));
        heading.setPreferredSize(new Dimension(100, 60));
        add(heading, BorderLayout.NORTH);

        // 🔷 SIDEBAR
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(new Color(15, 23, 42));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));

        JButton dashboardBtn = createSidebarButton("🏠 Dashboard");
        JButton booksBtn = createSidebarButton("📚 Books");
        JButton requestsBtn = createSidebarButton("📩 Requests");
        JButton recordsBtn = createSidebarButton("📊 Student Records");
        JButton logoutBtn = createSidebarButton("🚪 Logout");

        sidebar.add(dashboardBtn);
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(booksBtn);
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(requestsBtn);
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(recordsBtn);
        sidebar.add(Box.createVerticalGlue());
        sidebar.add(logoutBtn);

        add(sidebar, BorderLayout.WEST);

        // 🔷 MAIN CONTENT
        mainContent = new JPanel(new BorderLayout());
        add(mainContent, BorderLayout.CENTER);

        // 🔥 ACTIONS
        dashboardBtn.addActionListener(e -> showDashboard());
        booksBtn.addActionListener(e -> showBooksPanel());
        requestsBtn.addActionListener(e -> showRequestsPanel());
        recordsBtn.addActionListener(e -> showAllRecords());
        logoutBtn.addActionListener(e -> dispose());

        showDashboard();
        setVisible(true);
    }

    // 🔹 Sidebar Style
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

    // 🔷 DASHBOARD
    private void showDashboard() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 30));
        panel.setBackground(new Color(241, 245, 249));

        panel.add(makeCard("📚 Books", BookService.getAllBooksSorted().length));
        panel.add(makeCard("📖 Issued", BookService.getIssuedBooks().length));
        panel.add(makeCard("👥 Students", BorrowDetailsService.getAllStudentRecords().length));

        switchPanel(panel);
    }

    private JPanel makeCard(String title, int value) {
        JPanel card = new JPanel(new BorderLayout());
        card.setPreferredSize(new Dimension(180, 100));
        card.setBackground(new Color(59, 130, 246));

        JLabel t = new JLabel(title, SwingConstants.CENTER);
        t.setForeground(Color.WHITE);

        JLabel v = new JLabel(String.valueOf(value), SwingConstants.CENTER);
        v.setFont(new Font("Segoe UI", Font.BOLD, 24));
        v.setForeground(Color.WHITE);

        card.add(t, BorderLayout.NORTH);
        card.add(v, BorderLayout.CENTER);

        return card;
    }

    // 🔷 BOOKS PANEL
    private void showBooksPanel() {
        JTabbedPane tabs = new JTabbedPane();

        tabs.add("Add Book", addBookPanel());
        tabs.add("Remove Book", removeBookPanel());
        tabs.add("Issued Books", issuedBooksPanel());
        tabs.add("Student Records", studentRecordsPanel());
        tabs.add("Book Records", bookRecordsPanel());

        switchPanel(tabs);
    }    // 🔹 ADD BOOK (Aligned Form)
    private JPanel addBookPanel() {
        return createForm((name, author, place, qty) -> {
            boolean ok = BookService.addBookAuto(
                    name,
                    author,
                    place,
                    Integer.parseInt(qty)
            );
            JOptionPane.showMessageDialog(this,
                    ok ? "Book added successfully." : "Failed to add book.");
        }, "Add Book");
    }

    // 🔹 REMOVE BOOK (Aligned Form)
    private JPanel removeBookPanel() {
        return createForm((name, author, place, qty) -> {
            String msg = BookService.removeBookWithCheck(
                    place,
                    name,
                    author,
                    Integer.parseInt(qty)
            );
            JOptionPane.showMessageDialog(this, msg);
        }, "Remove Book");
    }

    // 🔹 COMMON FORM (FIXED ALIGNMENT)
    private JPanel createForm(FormAction action, String btnText) {

        JPanel outer = new JPanel(new GridBagLayout());
        outer.setBackground(new Color(241, 245, 249));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField f1 = new JTextField(15);
        JTextField f2 = new JTextField(15);
        JTextField f3 = new JTextField(15);
        JTextField f4 = new JTextField(15);

        JButton btn = new JButton(btnText);
        btn.setBackground(new Color(59,130,246));
        btn.setForeground(Color.WHITE);

        // Row 1
        gbc.gridx = 0; gbc.gridy = 0;
        form.add(new JLabel("Book Name:"), gbc);
        gbc.gridx = 1;
        form.add(f1, gbc);

        // Row 2
        gbc.gridx = 0; gbc.gridy = 1;
        form.add(new JLabel("Author:"), gbc);
        gbc.gridx = 1;
        form.add(f2, gbc);

        // Row 3
        gbc.gridx = 0; gbc.gridy = 2;
        form.add(new JLabel("Place/ID:"), gbc);
        gbc.gridx = 1;
        form.add(f3, gbc);

        // Row 4
        gbc.gridx = 0; gbc.gridy = 3;
        form.add(new JLabel("Quantity:"), gbc);
        gbc.gridx = 1;
        form.add(f4, gbc);

        // Button
        gbc.gridx = 0; gbc.gridy = 4;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        form.add(btn, gbc);

        btn.addActionListener(e ->
                action.execute(f1.getText(), f2.getText(), f3.getText(), f4.getText())
        );

        outer.add(form);
        return outer;
    }

    // 🔹 ISSUED BOOKS
    private JScrollPane issuedBooksPanel() {
        JTable table = new JTable(new DefaultTableModel(
                BorrowDetailsService.getIssuedBooksTableData(),
                new String[]{"RollNo", "StudentName", "Book", "Qty",
                        "Taken", "Submission", "Return",
                        "Fine", "Calculation", "Status"}
        ));
        table.setRowHeight(28);
        return new JScrollPane(table);
    }

    // 🔹 STUDENT RECORDS
    private JPanel studentRecordsPanel() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));

        JTextField searchField = new JTextField();
        JButton searchBtn = new JButton("Search Student");

        JPanel top = new JPanel(new BorderLayout(5, 5));
        top.add(new JLabel("Search:"), BorderLayout.WEST);
        top.add(searchField, BorderLayout.CENTER);
        top.add(searchBtn, BorderLayout.EAST);

        panel.add(top, BorderLayout.NORTH);

        String[] cols = {"RollNo", "StudentName", "Book", "Qty",
                "Taken", "Submission", "Return",
                "Fine", "Calculation", "Status"};

        JTable table = new JTable(new DefaultTableModel(
                BorrowDetailsService.getAllStudentRecords(), cols
        ));

        table.setRowHeight(28);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        searchBtn.addActionListener(e -> {
            String[][] filtered = BorrowDetailsService.searchStudentRecords(searchField.getText());
            table.setModel(new DefaultTableModel(filtered, cols));
        });

        return panel;
    }    // 🔹 BOOK RECORDS (WITH SEARCH FIXED)
    private JPanel bookRecordsPanel() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));

        JTextField searchField = new JTextField();
        JButton searchBtn = new JButton("Search Book");

        JPanel top = new JPanel(new BorderLayout(5, 5));
        top.add(new JLabel("Search:"), BorderLayout.WEST);
        top.add(searchField, BorderLayout.CENTER);
        top.add(searchBtn, BorderLayout.EAST);

        panel.add(top, BorderLayout.NORTH);

        String[] cols = {"Book ID", "Name", "Author", "Quantity", "Category"};

        JTable table = new JTable(new DefaultTableModel(
                BookService.getAllBooksSorted(), cols
        ));

        table.setRowHeight(28);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        // ✅ SEARCH WORKING
        searchBtn.addActionListener(e -> {
            String keyword = searchField.getText();
            String[][] filtered = BookService.searchBooks(keyword);
            table.setModel(new DefaultTableModel(filtered, cols));
        });

        return panel;
    }

    // 🔹 REQUESTS PANEL (FULLY WORKING TABLES)
    private void showRequestsPanel() {

        JTabbedPane tabs = new JTabbedPane();

        // 🔸 Borrow Requests
        String[][] borrowData = RequestService.getBorrowRequests();
        String[] borrowCols = {
                "StudentID", "StudentName", "RollNo",
                "BookName", "BorrowDate", "Status", "Action"
        };

        JTable borrowTable = new JTable(new DefaultTableModel(borrowData, borrowCols));
        borrowTable.setRowHeight(30);

        // ✅ ADD BUTTONS BACK
        borrowTable.getColumn("Action").setCellRenderer(new DualButtonRenderer());
        borrowTable.getColumn("Action").setCellEditor(new DualButtonEditor(borrowTable, true));

        tabs.add("Borrow Requests", new JScrollPane(borrowTable));


        // 🔸 Book Requests
        String[][] bookData = RequestService.getBookRequests();
        String[] bookCols = {
                "StudentID", "StudentName", "RollNo",
                "BookName", "AuthorName", "RequestDate", "Status", "Action"
        };

        JTable bookTable = new JTable(new DefaultTableModel(bookData, bookCols));
        bookTable.setRowHeight(30);

        // ✅ ADD BUTTONS BACK
        bookTable.getColumn("Action").setCellRenderer(new DualButtonRenderer());
        bookTable.getColumn("Action").setCellEditor(new DualButtonEditor(bookTable, false));

        tabs.add("Book Requests", new JScrollPane(bookTable));

        switchPanel(tabs);
    }
    // 🔹 SHOW ALL RECORDS
    private void showAllRecords() {
        switchPanel(studentRecordsPanel());
    }

    // 🔹 PANEL SWITCHING (IMPORTANT CORE)
    private void switchPanel(Component panel) {
        mainContent.removeAll();
        mainContent.add(panel, BorderLayout.CENTER);
        mainContent.revalidate();
        mainContent.repaint();
    }

    // 🔹 FUNCTIONAL INTERFACE
    interface FormAction {
        void execute(String name, String author, String place, String qty);
    }
}
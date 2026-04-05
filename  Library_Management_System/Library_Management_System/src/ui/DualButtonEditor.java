package ui;

import service.RequestService;

import javax.swing.*;
import javax.swing.table.TableCellEditor;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.EventObject;

public class DualButtonEditor extends AbstractCellEditor implements TableCellEditor {
    private JPanel panel;
    private JButton acceptButton;
    private JButton ignoreButton;
    private JTable table;
    private boolean isBorrowRequest; // true = borrow, false = book

    public DualButtonEditor(JTable table, boolean isBorrowRequest) {
        this.table = table;
        this.isBorrowRequest = isBorrowRequest;

        panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        acceptButton = new JButton("Accept");
        ignoreButton = new JButton("Ignore");

        acceptButton.addActionListener(this::acceptAction);
        ignoreButton.addActionListener(this::ignoreAction);

        panel.add(acceptButton);
        panel.add(ignoreButton);
    }

    private void acceptAction(ActionEvent e) {
        int row = table.getSelectedRow();
        if (row < 0) return;

        String studentId = table.getValueAt(row, 0).toString();
        String bookName = table.getValueAt(row, 3).toString();

        if (isBorrowRequest) {
            // Ask for submission date, fine per day, quantity, category
            JTextField submissionDateField = new JTextField();
            JTextField fineField = new JTextField();
            JTextField qtyField = new JTextField();
            JTextField categoryField = new JTextField();

            Object[] fields = {
                "Submission Date (YYYY-MM-DD):", submissionDateField,
                "Fine per Day:", fineField,
                "Quantity:", qtyField,
                "Category:", categoryField
            };

            int option = JOptionPane.showConfirmDialog(table, fields, "Approve Borrow Request", JOptionPane.OK_CANCEL_OPTION);
            if (option == JOptionPane.OK_OPTION) {
                RequestService.acceptBorrowRequest(
                    studentId,
                    bookName,
                    submissionDateField.getText(),
                    fineField.getText(),
                    Integer.parseInt(qtyField.getText()),
                    categoryField.getText()
                );
                JOptionPane.showMessageDialog(table, "Borrow request approved.");
            }
        } else {
            // Book Request: ask for author, quantity, category
            String authorName = table.getValueAt(row, 4).toString();
            JTextField qtyField = new JTextField();
            JTextField categoryField = new JTextField();

            Object[] fields = {
                "Quantity:", qtyField,
                "Category:", categoryField
            };

            int option = JOptionPane.showConfirmDialog(table, fields, "Approve Book Request", JOptionPane.OK_CANCEL_OPTION);
            if (option == JOptionPane.OK_OPTION) {
                RequestService.acceptBookRequest(
                    studentId,
                    bookName,
                    authorName,
                    Integer.parseInt(qtyField.getText()),
                    categoryField.getText()
                );
                JOptionPane.showMessageDialog(table, "Book request approved.");
            }
        }
    }

    private void ignoreAction(ActionEvent e) {
        int row = table.getSelectedRow();
        if (row < 0) return;

        String studentId = table.getValueAt(row, 0).toString();
        String bookName = table.getValueAt(row, 3).toString();

        try {
            if (isBorrowRequest) {
                RequestService.ignoreBorrowRequest(studentId, bookName);
                JOptionPane.showMessageDialog(table, "Borrow request rejected.");
            } else {
                RequestService.ignoreBookRequest(studentId, bookName);
                JOptionPane.showMessageDialog(table, "Book request rejected.");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(table, "Error rejecting request: " + ex.getMessage());
        }
    }

    @Override
    public Object getCellEditorValue() {
        return "";
    }

    @Override
    public Component getTableCellEditorComponent(JTable table, Object value,
                                                 boolean isSelected, int row, int column) {
        return panel;
    }

    @Override
    public boolean isCellEditable(EventObject e) {
        return true;
    }
}
package ui;

import javax.swing.*;
import javax.swing.table.JTableHeader;
import java.awt.*;

public class TableStyle {
    public static void apply(JTable table) {
        // Row height
        table.setRowHeight(28);

        // Grid lines
        table.setShowGrid(true);
        table.setGridColor(new Color(220, 220, 220));

        // Font
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        // Alternate row colors
        table.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int col) {
                Component c = super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, col);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? new Color(245, 248, 250) : Color.WHITE);
                }
                return c;
            }
        });

        // Header styling
        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI Semibold", Font.BOLD, 15));
        header.setBackground(new Color(60, 120, 180));
        header.setForeground(Color.WHITE);
    }
}
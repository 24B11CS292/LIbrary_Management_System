package ui;

import javax.swing.*;
import javax.swing.table.TableCellRenderer;
import java.awt.*;

public class DualButtonRenderer extends JPanel implements TableCellRenderer {

    private JButton acceptButton;
    private JButton ignoreButton;

    public DualButtonRenderer() {
        setLayout(new FlowLayout(FlowLayout.CENTER, 2, 0));

        // Smaller buttons
        Dimension btnSize = new Dimension(70, 25);

        acceptButton = new JButton("Accept");
        acceptButton.setPreferredSize(btnSize);

        ignoreButton = new JButton("Ignore");
        ignoreButton.setPreferredSize(btnSize);

        add(acceptButton);
        add(ignoreButton);
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value,
                                                   boolean isSelected, boolean hasFocus,
                                                   int row, int column) {
        return this;
    }
}
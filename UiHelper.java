package clashfree.ui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class UiHelper {
    public static final Color NAVY = new Color(26, 35, 126);
    public static final Color INDIGO = new Color(57, 73, 171);
    public static final Color SELECTED = new Color(197, 202, 233);
    public static final Color STRIPE = new Color(237, 240, 250);
    public static final Color GRID_LINE = new Color(207, 216, 220);
    public static final Color THEORY = new Color(187, 222, 251);
    public static final Color LAB = new Color(255, 224, 178);
    public static final Color TEXT = new Color(38, 50, 56);

    public static DefaultTableModel readOnlyModel(String[] columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
    }

    public static void styleHeader(JTable table) {
        table.getTableHeader().setDefaultRenderer(new HeaderRenderer());
        table.getTableHeader().setReorderingAllowed(false);
        table.setGridColor(GRID_LINE);
        table.setShowGrid(true);
        table.setFillsViewportHeight(true);
        table.setSelectionBackground(SELECTED);
        table.setSelectionForeground(TEXT);
    }

    public static void styleTable(JTable table) {
        styleHeader(table);
        table.setDefaultRenderer(Object.class, new StripedRenderer());
    }

    public static void safely(Component parent, MainFrame frame, Runnable action) {
        try {
            action.run();
            frame.refreshAll();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(parent, e.getMessage(), "Not allowed", JOptionPane.WARNING_MESSAGE);
        }
    }

    public static class HeaderRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected, boolean focus, int row, int column) {
            JLabel cell = (JLabel) super.getTableCellRendererComponent(table, value, false, false, row, column);
            cell.setBackground(INDIGO);
            cell.setForeground(Color.WHITE);
            cell.setFont(table.getFont().deriveFont(Font.BOLD));
            cell.setHorizontalAlignment(SwingConstants.CENTER);
            cell.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 0, 1, NAVY), BorderFactory.createEmptyBorder(8, 6, 8, 6)));
            return cell;
        }
    }

    public static class StripedRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected, boolean focus, int row, int column) {
            JLabel cell = (JLabel) super.getTableCellRendererComponent(table, value, selected, false, row, column);
            if (!selected) cell.setBackground(row % 2 == 0 ? Color.WHITE : STRIPE);
            cell.setForeground(TEXT);
            cell.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
            return cell;
        }
    }
}

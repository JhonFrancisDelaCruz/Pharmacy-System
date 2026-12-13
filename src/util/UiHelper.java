package util;

import java.awt.Component;
import java.awt.FlowLayout;
import java.sql.SQLException;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/** Small helpers shared by the screens. */
public class UiHelper {

    /** Shows a recovery / temporary code to the user (used after sign-up or password reset). */
    public static void showRecoveryCode(Component parent, String code) {
        JOptionPane.showMessageDialog(parent,
                "Save this recovery code in a safe place:\n\n" + code
                        + "\n\nYou can use it if you forget your password.",
                "Recovery code", JOptionPane.INFORMATION_MESSAGE);
    }

    private UiHelper() {
    }

    /** Gives a table a read-only, sortable model with these columns. */
    public static DefaultTableModel setupTable(JTable table, String... columns) {
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table.setModel(model);
        table.setAutoCreateRowSorter(true);
        table.setRowHeight(28);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);
        return model;
    }

    /** Selected row as a model index, or -1. Works even when the table is sorted. */
    public static int selectedRow(JTable table) {
        int row = table.getSelectedRow();
        return row < 0 ? -1 : table.convertRowIndexToModel(row);
    }

    public static JPanel row(JComponent... parts) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        panel.setOpaque(false);
        for (JComponent part : parts) {
            panel.add(part);
        }
        return panel;
    }

    public static JButton button(String text, Runnable action) {
        JButton button = Theme.secondary(new JButton(text));
        button.addActionListener(e -> action.run());
        return button;
    }

    /** HTML text that wraps at a fixed width, so the label gets the right height in any layout. */
    public static String wrap(String html, int width) {
        return "<html><body style='width:" + width + "px'>" + html + "</body></html>";
    }

    public static void info(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "PharmaStock", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void warn(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Please check", JOptionPane.WARNING_MESSAGE);
    }

    public static void error(Component parent, SQLException e) {
        JOptionPane.showMessageDialog(parent,
                "Database error. Check that MySQL is running in XAMPP and that\n"
                + "database/pharmastock.sql was imported.\n\n" + e.getMessage(),
                "Database error", JOptionPane.ERROR_MESSAGE);
    }

    public static boolean confirm(Component parent, String message) {
        return JOptionPane.showConfirmDialog(parent, message, "Please confirm",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }
}

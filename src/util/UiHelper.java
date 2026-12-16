package util;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/** Small helpers shared by the screens. */
public class UiHelper {

    /** Shows a recovery / temporary code to the user. */

    public static void showRecoveryCode(Component parent, String code) {
        JOptionPane.showMessageDialog(parent,
                "Save this recovery code in a safe place:\n\n" + code
                        + "\n\nYou can use it if you forget your password.",
                "Recovery code", JOptionPane.INFORMATION_MESSAGE);
    }

    // Creates ui helper with the supplied values and prepares its required state.
    private UiHelper() {
    }

    /** Builds the shared layout for simple account forms. */

    public static void buildAccountForm(JPanel panel, String title, String[] labels,
            JTextField[] inputs, JButton submit) {
        panel.removeAll();
        panel.setLayout(new GridBagLayout());
        panel.setBackground(Theme.SURFACE);
        panel.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 32, 24, 32));
        panel.setPreferredSize(null);

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        JLabel heading = new JLabel(title);
        heading.setFont(Theme.font(java.awt.Font.BOLD, 22));
        panel.add(heading, c);

        for (int i = 0; i < inputs.length; i++) {
            c.insets = new Insets(14, 0, 5, 0);
            panel.add(new JLabel(labels[i]), c);
            c.insets = new Insets(0, 0, 0, 0);
            Theme.field(inputs[i], null);
            inputs[i].setPreferredSize(new Dimension(300, 38));
            panel.add(inputs[i], c);
        }
        c.insets = new Insets(22, 0, 0, 0);
        Theme.primary(submit);
        panel.add(submit, c);
    }

    /** Gives a table a read-only, sortable model with these columns. */

    public static DefaultTableModel setupTable(JTable table, String... columns) {
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override

            // Returns whether is cell editable is true.
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table.setModel(model);
        table.setAutoCreateRowSorter(true);
        table.setRowHeight(28);
        table.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);
        return model;
    }

    /** Selected row as a model index, or -1. Works even when the table is sorted. */

    public static int selectedRow(JTable table) {
        int row = table.getSelectedRow();
        return row < 0 ? -1 : table.convertRowIndexToModel(row);
    }

    /** Selected rows as model indexes, preserving correctness when the table is sorted or filtered. */
    public static int[] selectedRows(JTable table) {
        int[] viewRows = table.getSelectedRows();
        int[] modelRows = new int[viewRows.length];
        for (int i = 0; i < viewRows.length; i++) {
            modelRows[i] = table.convertRowIndexToModel(viewRows[i]);
        }
        java.util.Arrays.sort(modelRows);
        return modelRows;
    }

    // Handles the row operation for this utility.
    public static JPanel row(JComponent... parts) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        panel.setOpaque(false);
        for (JComponent part : parts) panel.add(part);
        return panel;
    }

    // Handles the button operation for this utility.
    public static JButton button(String text, Runnable action) {
        JButton button = Theme.secondary(new JButton(text));
        button.addActionListener(e -> action.run());
        return button;
    }

    /** HTML text that wraps at a fixed width, so the label gets the right height in any layout. */

    public static String wrap(String html, int width) {
        return "<html><body style='width:" + width + "px'>" + html + "</body></html>";
    }

    // Handles the info operation for this utility.
    public static void info(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "PharmaStock", JOptionPane.INFORMATION_MESSAGE);
    }

    // Handles the warn operation for this utility.
    public static void warn(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Please check", JOptionPane.WARNING_MESSAGE);
    }

    // Handles the error operation for this utility.
    public static void error(Component parent, SQLException e) {
        JOptionPane.showMessageDialog(parent,
                "Database error. Check that MySQL is running in XAMPP and that\n"
                + "database/pharmastock.sql was imported.\n\n" + e.getMessage(),
                "Database error", JOptionPane.ERROR_MESSAGE);
    }

    // Handles the confirm operation for this utility.
    public static boolean confirm(Component parent, String message) {
        return JOptionPane.showConfirmDialog(parent, message, "Please confirm",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }
}

package screens;

import dao.AuditDAO;
import java.awt.BorderLayout;
import java.awt.Font;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import util.Refreshable;
import util.Theme;
import util.UiHelper;

/** Admin-only audit history with bulk selection and deletion. */
public class AuditLogPanel extends JPanel implements Refreshable {

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "When", "User", "Action", "Details"}, 0) {
        @Override

        // Returns whether is cell editable is true.
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);

    // Creates audit log panel with the supplied values and prepares its required state.
    public AuditLogPanel() {
        setLayout(new BorderLayout(0, 12));
        setBackground(Theme.PAGE);
        setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JLabel title = new JLabel("Audit log");
        title.setFont(Theme.font(Font.BOLD, 20));
        title.setForeground(Theme.TEXT);
        JLabel hint = new JLabel("Recent actions by all users (Admin only).");
        hint.setForeground(Theme.MUTED);
        hint.setFont(Theme.font(Font.PLAIN, 12));

        JButton selectAll = Theme.secondary(new JButton("Select All"));
        JButton delete = Theme.danger(new JButton("Delete Selected"));
        JButton refresh = Theme.secondary(new JButton("Refresh"));
        selectAll.addActionListener(e -> selectAllRows());
        delete.addActionListener(e -> deleteSelected());
        refresh.addActionListener(e -> refresh());

        JPanel actions = Theme.clear(new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 8, 0)));
        actions.add(selectAll);
        actions.add(delete);
        actions.add(refresh);
        JPanel left = Theme.clear(new java.awt.GridLayout(0, 1, 0, 2));
        left.add(title);
        left.add(hint);
        JPanel top = Theme.clear(new BorderLayout());
        top.add(left, BorderLayout.WEST);
        top.add(actions, BorderLayout.EAST);

        table.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        JScrollPane scroll = new JScrollPane(table);
        Theme.scroll(scroll);
        add(top, BorderLayout.NORTH);
        add(Theme.table(table, scroll), BorderLayout.CENTER);
        table.getColumnModel().getColumn(0).setMinWidth(0);
        table.getColumnModel().getColumn(0).setMaxWidth(0);
        table.getColumnModel().getColumn(0).setPreferredWidth(0);
    }

    // Handles the select all rows operation for this screen.
    private void selectAllRows() {
        if (table.getSelectedRowCount() == table.getRowCount()) {
            table.clearSelection();
            return;
        }
        if (table.getRowCount() > 0) table.setRowSelectionInterval(0, table.getRowCount() - 1);
    }

    // Removes the selected record while enforcing the applicable rules.
    private void deleteSelected() {
        int[] selected = table.getSelectedRows();
        if (selected.length == 0) {
            UiHelper.warn(this, "Select at least one audit record to delete.");
            return;
        }
        if (JOptionPane.showConfirmDialog(this,
                "Delete " + selected.length + " selected audit record(s)? This cannot be undone.",
                "Confirm deletion", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE)
                != JOptionPane.YES_OPTION) return;

        List<Integer> ids = new ArrayList<>();
        for (int row : selected) {
            int modelRow = table.convertRowIndexToModel(row);
            ids.add(((Number) model.getValueAt(modelRow, 0)).intValue());
        }
        try {
            int deleted = new AuditDAO().deleteByIds(ids);
            new AuditDAO().log("DELETE_AUDIT_LOGS", "Deleted " + deleted + " audit record(s)");
            refresh();
            UiHelper.info(this, deleted + " audit record(s) deleted.");
        } catch (SQLException ex) {
            UiHelper.error(this, ex);
        }
    }

    @Override

    // Reloads the latest data and refreshes the displayed controls.
    public void refresh() {
        model.setRowCount(0);
        try {
            for (AuditDAO.Entry e : new AuditDAO().listRecent(500)) {
                model.addRow(new Object[]{
                    e.id(),
                    e.at() == null ? "" : e.at().toString(),
                    e.username() == null ? ("#" + e.userId()) : e.username(),
                    e.action(),
                    e.details()
                });
            }
        } catch (SQLException ex) {
            UiHelper.error(this, ex);
        }
        Theme.restyleTree(this);
    }
}

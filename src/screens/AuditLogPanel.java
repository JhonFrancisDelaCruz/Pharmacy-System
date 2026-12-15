package screens;

import dao.AuditDAO;
import java.awt.*;
import java.sql.SQLException;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import util.Refreshable;
import util.Theme;
import util.UiHelper;
public class AuditLogPanel extends JPanel implements Refreshable {

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"When", "User", "Action", "Details"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };
    private final JTable table = new JTable(model);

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

        JButton refresh = Theme.secondary(new JButton("Refresh"));
        refresh.addActionListener(e -> refresh());
        JPanel top = Theme.clear(new BorderLayout());
        JPanel left = Theme.clear(new GridLayout(0, 1, 0, 2));
        left.add(title);
        left.add(hint);
        top.add(left, BorderLayout.WEST);
        top.add(refresh, BorderLayout.EAST);

        JScrollPane scroll = new JScrollPane(table);
        Theme.scroll(scroll);
        add(top, BorderLayout.NORTH);
        add(Theme.table(table, scroll), BorderLayout.CENTER);
    }

    @Override
    public void refresh() {
        model.setRowCount(0);
        try {
            for (AuditDAO.Entry e : new AuditDAO().listRecent(500)) {
                model.addRow(new Object[]{
                    e.at() == null ? "" : e.at().toString(),
                    e.username() == null ? ("#" + e.userId()) : e.username(),
                    e.action(),
                    e.details()
                });
            }
        } catch (Exception ex) {
            UiHelper.error(this, (SQLException) ex);
        }
        Theme.restyleTree(this);
    }
}

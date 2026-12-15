package screens;

import java.awt.BorderLayout;
import java.awt.Font;
import java.nio.file.Path;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.filechooser.FileNameExtensionFilter;
import util.DbBackup;
import util.Refreshable;
import util.Session;
import util.Theme;
import util.UiHelper;

/** Admin-only database export and restore controls. */
public class DatabaseBackupPanel extends JPanel implements Refreshable {
    // Creates database backup panel with the supplied values and prepares its required state.
    public DatabaseBackupPanel() {
        Session.requireAdmin();
        setLayout(new BorderLayout(0, 14));
        setBackground(Theme.PAGE);
        setBorder(javax.swing.BorderFactory.createEmptyBorder(22, 24, 22, 24));

        JLabel title = new JLabel("Database Backup & Restore");
        title.setFont(Theme.font(Font.BOLD, 21));
        title.setForeground(Theme.TEXT);
        JLabel note = new JLabel("<html>Export the shared PharmaStock database to a SQL backup file. "
                + "Restore replaces database tables and data. Always create a fresh backup before restoring.</html>");
        note.setForeground(Theme.MUTED);

        JButton backup = Theme.primary(new JButton("Create SQL Backup"));
        JButton restore = Theme.secondary(new JButton("Restore SQL Backup"));
        backup.addActionListener(e -> backup());
        restore.addActionListener(e -> restore());

        JPanel actions = Theme.clear(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 10, 0));
        actions.add(backup);
        actions.add(restore);
        JPanel body = Theme.card(new BorderLayout(0, 18));
        body.setBorder(javax.swing.BorderFactory.createEmptyBorder(22, 22, 22, 22));
        body.add(note, BorderLayout.NORTH);
        body.add(actions, BorderLayout.CENTER);
        add(title, BorderLayout.NORTH);
        add(body, BorderLayout.CENTER);
    }

    // Handles the backup operation for this screen.
    private void backup() {
        Session.requireAdmin();
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File(DbBackup.defaultFileName()));
        chooser.setFileFilter(new FileNameExtensionFilter("SQL backup (*.sql)", "sql"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try {
            Path target = chooser.getSelectedFile().toPath();
            if (!target.toString().toLowerCase().endsWith(".sql")) target = Path.of(target + ".sql");
            int tables = DbBackup.exportTo(target);
            UiHelper.info(this, "Backup completed. " + tables + " tables exported to:\n" + target);
        } catch (Exception e) {
            UiHelper.warn(this, "Backup failed: " + e.getMessage());
        }
    }

    // Handles the restore operation for this screen.
    private void restore() {
        Session.requireAdmin();
        if (!UiHelper.confirm(this, "Restoring will replace existing database tables and data. Continue only if you have a backup.")) return;
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("SQL backup (*.sql)", "sql"));
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try {
            int count = DbBackup.restoreFrom(chooser.getSelectedFile().toPath());
            UiHelper.info(this, "Restore completed. " + count + " SQL statements executed. Restart the application.");
        } catch (Exception e) {
            UiHelper.warn(this, "Restore failed: " + e.getMessage());
        }
    }

    @Override public void refresh() { Session.requireAdmin(); }
}

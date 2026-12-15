package screens;

import dao.AccountException;
import dao.UserDAO;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import model.Role;
import model.User;
import util.PasswordHasher;
import util.Refreshable;
import util.Theme;
import util.UiHelper;
import util.Validator;

/**
 * Admin only: list staff, add Pharmacist/Cashier accounts, issue temporary passwords,
 * change roles, activate/deactivate. The single Admin account is never listed and cannot
 * be deleted, deactivated, or reassigned from this screen.
 */
public class UserManagementPanel extends JPanel implements Refreshable {

    private final UserDAO dao = new UserDAO();
    private final JTable table = new JTable();
    private final DefaultTableModel model;
    private final List<User> rows = new ArrayList<>();
    private final JButton toggle = Theme.secondary(new JButton("Deactivate"));

    public UserManagementPanel() {
        model = UiHelper.setupTable(table, "Name", "Role", "Status");
        JScrollPane scroll = new JScrollPane(table);
        Theme.scroll(scroll);

        JButton add = Theme.primary(new JButton("+ Add Staff"));
        JButton delete = Theme.danger(new JButton("Delete Account"));
        JButton edit = Theme.secondary(new JButton("Edit Name"));
        JButton reset = Theme.secondary(new JButton("Reset Password"));
        JButton role = Theme.secondary(new JButton("Change Role"));
        add.addActionListener(e -> addStaff());
        edit.addActionListener(e -> editName());
        reset.addActionListener(e -> resetPassword());
        role.addActionListener(e -> changeRole());
        delete.addActionListener(e -> deleteStaff());
        toggle.addActionListener(e -> toggleActive());
        table.getSelectionModel().addListSelectionListener(e -> updateToggleText());

        JPanel buttons = Theme.clear(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 8, 0));
        buttons.add(edit);
        buttons.add(reset);
        buttons.add(role);
        buttons.add(toggle);
        buttons.add(delete);
        buttons.add(add);

        JLabel note = new JLabel(UiHelper.wrap(
                "All staff accounts are managed here by the Admin. Staff cannot register themselves. Reset issues a temporary password; status shows as "
                        + "<b>Pending Password Reset</b> until they change it at login.", 640));
        note.setForeground(Theme.MUTED);

        Theme.page(this, new JLabel("User Management"), "Staff accounts and their roles",
                buttons, Theme.table(table, scroll), note);
    }

    @Override
    // Updates  so the latest state is displayed.
    public void refresh() {
        try {
            rows.clear();
            rows.addAll(dao.staff());
            model.setRowCount(0);
            for (User user : rows) {
                model.addRow(new Object[]{
                    user.getFullName(),
                    user.getRole().getLabel(),
                    statusLabel(user)
                });
            }
        } catch (SQLException e) {
            UiHelper.error(this, e);
        }
        updateToggleText();
    }

    // Performs status label as part of this class's responsibility.
    private static String statusLabel(User user) {
        if (!user.isActive()) {
            return "Inactive";
        }
        if (user.mustChangePassword()) {
            return "Pending Password Reset";
        }
        return "Active";
    }

    // Performs selected as part of this class's responsibility.
    private User selected() {
        int row = UiHelper.selectedRow(table);
        if (row < 0 || row >= rows.size()) {
            UiHelper.warn(this, "Select an account in the table first.");
            return null;
        }
        return rows.get(row);
    }

    // Updates toggle text so the latest state is displayed.
    private void updateToggleText() {
        int row = UiHelper.selectedRow(table);
        toggle.setText(row >= 0 && row < rows.size() && !rows.get(row).isActive()
                ? "Activate" : "Deactivate");
    }

    // Performs add staff as part of this class's responsibility.
    private void addStaff() {
        JTextField name = new JTextField();
        Theme.field(name, "Employee's full name");
        name.setPreferredSize(new Dimension(300, 38));
        JComboBox<Role> role = new JComboBox<>(Role.staffRoles().toArray(new Role[0]));
        Theme.combo(role);
        role.setPreferredSize(new Dimension(300, 38));

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        c.insets = new Insets(0, 0, 4, 0);
        form.add(new JLabel("Full name"), c);
        form.add(name, c);
        c.insets = new Insets(10, 0, 4, 0);
        form.add(new JLabel("Role"), c);
        c.insets = new Insets(0, 0, 0, 0);
        form.add(role, c);
        c.insets = new Insets(12, 0, 0, 0);
        form.add(new JLabel("A temporary password will be generated automatically."), c);

        if (JOptionPane.showConfirmDialog(this, form, "Add Staff",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
        try {
            String fullName = Validator.required(name.getText(), "Full name");
            String temp = dao.addStaff(fullName, (Role) role.getSelectedItem());
            showTemporaryPassword(fullName, temp);
            refresh();
        } catch (IllegalArgumentException | AccountException e) {
            UiHelper.warn(this, e.getMessage());
        } catch (SQLException e) {
            UiHelper.error(this, e);
        }
    }

    // Performs edit name as part of this class's responsibility.
    private void editName() {
        User user = selected();
        if (user == null) return;
        JTextField name = new JTextField(user.getFullName());
        Theme.field(name, "Employee full name");
        name.setPreferredSize(new Dimension(300, 38));
        if (JOptionPane.showConfirmDialog(this, name, "Edit Staff Name",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
        try {
            dao.renameStaff(user.getId(), Validator.required(name.getText(), "Full name"));
            refresh();
        } catch (IllegalArgumentException | AccountException e) {
            UiHelper.warn(this, e.getMessage());
        } catch (SQLException e) {
            UiHelper.error(this, e);
        }
    }

    // Performs reset password as part of this class's responsibility.
    private void resetPassword() {
        User user = selected();
        if (user == null) {
            return;
        }
        JTextField tempPass = new JTextField(PasswordHasher.temporaryPassword());
        Theme.field(tempPass, "New temporary password");
        tempPass.setPreferredSize(new Dimension(220, 38));
        JButton generate = Theme.secondary(new JButton("Generate"));
        generate.addActionListener(e -> tempPass.setText(PasswordHasher.temporaryPassword()));
        JPanel passRow = Theme.clear(new java.awt.BorderLayout(8, 0));
        passRow.add(tempPass, BorderLayout.CENTER);
        passRow.add(generate, BorderLayout.EAST);

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        c.insets = new Insets(0, 0, 8, 0);
        form.add(new JLabel("<html>Reset password for <b>" + escape(user.getFullName())
                + "</b>?<br>Their current password will stop working."
                + (user.isActive() ? "" : "<br>This account is inactive — activate it so they can sign in.")
                + "</html>"), c);
        form.add(new JLabel("New temporary password"), c);
        c.insets = new Insets(0, 0, 0, 0);
        form.add(passRow, c);

        if (JOptionPane.showConfirmDialog(this, form, "Reset Password",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            String temp = dao.resetStaffPassword(user.getId(), tempPass.getText());
            showTemporaryPassword(user.getFullName(), temp);
            refresh();
        } catch (AccountException e) {
            UiHelper.warn(this, e.getMessage());
        } catch (SQLException e) {
            UiHelper.error(this, e);
        }
    }

    // Performs change role as part of this class's responsibility.
    private void changeRole() {
        User user = selected();
        if (user == null) {
            return;
        }
        Role[] roles = Role.staffRoles().toArray(new Role[0]);
        JComboBox<Role> pick = new JComboBox<>(roles);
        pick.setSelectedItem(user.getRole());
        Theme.combo(pick);
        if (JOptionPane.showConfirmDialog(this, pick, "Change role for " + user.getFullName(),
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return;
        }
        Role other = (Role) pick.getSelectedItem();
        try {
            dao.changeRole(user.getId(), other);
            refresh();
        } catch (AccountException e) {
            UiHelper.warn(this, e.getMessage());
        } catch (SQLException e) {
            UiHelper.error(this, e);
        }
    }

    /** Deletes only the selected Staff account after explicit confirmation. */
    // Removes the requested staff while preserving related data rules.
    private void deleteStaff() {
        User user = selected();
        if (user == null) return;
        int choice = JOptionPane.showConfirmDialog(this,
                "Permanently delete the account for " + user.getFullName()
                + "? This action cannot be undone. If the account is linked to existing records, deletion will be blocked.",
                "Confirm Delete Account", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice != JOptionPane.YES_OPTION) return;
        try {
            dao.deleteStaff(user.getId());
            refresh();
            UiHelper.info(this, "Staff account deleted successfully.");
        } catch (AccountException e) {
            UiHelper.warn(this, e.getMessage());
        } catch (SQLException e) {
            UiHelper.error(this, e);
        }
    }

    // Performs toggle active as part of this class's responsibility.
    private void toggleActive() {
        User user = selected();
        if (user == null) {
            return;
        }
        try {
            dao.setActive(user.getId(), !user.isActive());
            refresh();
        } catch (AccountException e) {
            UiHelper.warn(this, e.getMessage());
        } catch (SQLException e) {
            UiHelper.error(this, e);
        }
    }

    // Displays show temporary password to the user.
    private void showTemporaryPassword(String name, String temp) {
        JTextField field = new JTextField(temp);
        field.setEditable(false);
        field.setHorizontalAlignment(JTextField.CENTER);
        field.setFont(Theme.font(Font.BOLD, 22));
        Theme.field(field, null);
        JButton copy = Theme.secondary(new JButton("Copy password"));
        copy.addActionListener(e -> {
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(temp), null);
            copy.setText("Copied");
        });
        JPanel body = new JPanel(new BorderLayout(0, 10));
        body.add(new JLabel("<html><b>Temporary password for " + escape(name) + "</b><br>"
                + "Give it to the employee privately. It is shown only once;<br>"
                + "they must choose their own password at first login.<br>"
                + "Status will show as <b>Pending Password Reset</b>.</html>"), BorderLayout.NORTH);
        body.add(field, BorderLayout.CENTER);
        body.add(copy, BorderLayout.SOUTH);
        JOptionPane.showMessageDialog(this, body, "Temporary password", JOptionPane.PLAIN_MESSAGE);
    }

    // Performs escape as part of this class's responsibility.
    private static String escape(String s) {
        return s == null ? "" : s.replace("&", "&amp;").replace("<", "&lt;");
    }
}

package screens;

import dao.AccountException;
import dao.UserDAO;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.Role;
import model.User;
import util.Refreshable;
import util.Theme;
import util.UiHelper;
import util.Validator;

/** Admin-only Staff account management. */
public class UserManagementPanel extends JPanel implements Refreshable {
    private final UserDAO dao = new UserDAO();
    private final JTable table = new JTable();
    private final DefaultTableModel model;
    private final List<User> rows = new ArrayList<>();
    private final JButton toggle = Theme.secondary(new JButton("Deactivate"));

    public UserManagementPanel() {
        model = UiHelper.setupTable(table, "Full Name", "Username", "Role", "Status");
        JScrollPane scroll = new JScrollPane(table);
        Theme.scroll(scroll);
        JButton add = Theme.primary(new JButton("+ Add Account"));
        JButton edit = Theme.secondary(new JButton("Edit Name"));
        JButton reset = Theme.secondary(new JButton("Change Password"));
        JButton remove = Theme.danger(new JButton("Delete Account"));
        add.addActionListener(e -> addStaff());
        edit.addActionListener(e -> editName());
        reset.addActionListener(e -> resetPassword());
        remove.addActionListener(e -> deleteStaff());
        toggle.addActionListener(e -> toggleActive());
        table.getSelectionModel().addListSelectionListener(e -> updateToggleText());
        JPanel actions = Theme.clear(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.add(edit); actions.add(reset); actions.add(toggle); actions.add(remove); actions.add(add);
        JLabel note = new JLabel(UiHelper.wrap("Only the Admin can create, edit, reset, deactivate, activate, or delete Staff accounts. Passwords are entered manually. The account PIN is recorded during creation and is not used for password recovery.", 680));
        note.setForeground(Theme.MUTED);
        Theme.page(this, new JLabel("User Management"), "Manage Staff accounts", actions,
                Theme.table(table, scroll), note);
    }

    @Override public void refresh() {
        try {
            rows.clear();
            rows.addAll(dao.staff());
            model.setRowCount(0);
            for (User user : rows) model.addRow(new Object[]{
                user.getFullName(), user.getUsername(), user.getRole().getLabel(),
                user.isActive() ? "Active" : "Inactive"
            });
        } catch (SQLException e) { UiHelper.error(this, e); }
        updateToggleText();
    }

    private User selected() {
        int row = UiHelper.selectedRow(table);
        if (row < 0 || row >= rows.size()) { UiHelper.warn(this, "Select a Staff account first."); return null; }
        return rows.get(row);
    }

    private void updateToggleText() {
        int row = UiHelper.selectedRow(table);
        toggle.setText(row >= 0 && row < rows.size() && !rows.get(row).isActive() ? "Activate" : "Deactivate");
    }

    private void addStaff() {
        JTextField name = field("Employee full name");
        JTextField username = field("Username");
        JPasswordField password = new JPasswordField();
        JPasswordField confirm = new JPasswordField();
        JPasswordField pin = new JPasswordField();
        Theme.field(password, "At least 6 characters");
        Theme.field(confirm, "Re-enter password");
        Theme.field(pin, "8-digit account PIN");
        JComboBox<Role> role = new JComboBox<>(Role.staffRoles().toArray(new Role[0]));
        Theme.combo(role);
        JPanel form = form();
        addField(form, "Full name", name); addField(form, "Username", username);
        addField(form, "Password", password); addField(form, "Confirm password", confirm);
        addField(form, "Account PIN (8 digits)", pin); addField(form, "Role", role);
        if (JOptionPane.showConfirmDialog(this, form, "Add Staff Account",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
        try {
            String p = new String(password.getPassword());
            if (!p.equals(new String(confirm.getPassword()))) throw new AccountException("Passwords do not match.");
            User created = dao.addStaff(Validator.required(name.getText(), "Full name"),
                    Validator.required(username.getText(), "Username"), p,
                    new String(pin.getPassword()), (Role) role.getSelectedItem());
            UiHelper.info(this, "Staff account created successfully.\nUsername: " + created.getUsername());
            refresh();
        } catch (IllegalArgumentException | AccountException e) { UiHelper.warn(this, e.getMessage()); }
        catch (SQLException e) { UiHelper.error(this, e); }
    }

    private void editName() {
        User user = selected(); if (user == null) return;
        JTextField name = field("Full name"); name.setText(user.getFullName());
        if (JOptionPane.showConfirmDialog(this, name, "Edit Staff Name",
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        try { dao.renameStaff(user.getId(), Validator.required(name.getText(), "Full name")); refresh(); }
        catch (IllegalArgumentException | AccountException e) { UiHelper.warn(this, e.getMessage()); }
        catch (SQLException e) { UiHelper.error(this, e); }
    }

    private void resetPassword() {
        User user = selected(); if (user == null) return;
        JPasswordField password = new JPasswordField();
        JPasswordField confirm = new JPasswordField();
        Theme.field(password, "Enter new password"); Theme.field(confirm, "Confirm new password");
        JPanel form = form(); addField(form, "New password", password); addField(form, "Confirm password", confirm);
        if (JOptionPane.showConfirmDialog(this, form, "Change Staff Password",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
        try {
            String p = new String(password.getPassword());
            if (!p.equals(new String(confirm.getPassword()))) throw new AccountException("Passwords do not match.");
            dao.resetStaffPassword(user.getId(), p);
            UiHelper.info(this, "Password changed successfully. The Staff member can use the new password immediately.");
        } catch (AccountException e) { UiHelper.warn(this, e.getMessage()); }
        catch (SQLException e) { UiHelper.error(this, e); }
    }

    private void deleteStaff() {
        User user = selected(); if (user == null) return;
        if (!UiHelper.confirm(this, "Permanently delete the Staff account for " + user.getFullName()
                + "? This cannot be undone. If records are linked, deactivate the account instead.")) return;
        try { dao.deleteStaff(user.getId()); refresh(); UiHelper.info(this, "Staff account deleted."); }
        catch (AccountException e) { UiHelper.warn(this, e.getMessage()); }
        catch (SQLException e) { UiHelper.error(this, e); }
    }

    private void toggleActive() {
        User user = selected(); if (user == null) return;
        try { dao.setActive(user.getId(), !user.isActive()); refresh(); }
        catch (AccountException e) { UiHelper.warn(this, e.getMessage()); }
        catch (SQLException e) { UiHelper.error(this, e); }
    }

    private static JTextField field(String hint) {
        JTextField field = new JTextField(); Theme.field(field, hint); field.setPreferredSize(new Dimension(300, 36)); return field;
    }
    private static JPanel form() {
        JPanel panel = new JPanel(new GridBagLayout()); panel.setBackground(Theme.SURFACE);
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8)); return panel;
    }
    private static void addField(JPanel panel, String label, Component input) {
        GridBagConstraints c = new GridBagConstraints(); c.gridx = 0; c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL; c.insets = new Insets(5, 0, 3, 0);
        panel.add(new JLabel(label), c); panel.add(input, c);
    }
}
package screens;

import dao.AccountException;
import dao.UserDAO;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.WindowConstants;
import model.User;
import util.Theme;
import util.UiHelper;
import util.Validator;

/**
 * Modal window shown after a Pharmacist or Cashier signs in with a temporary password.
 * The dashboard stays closed until a new password has been saved.
 */
public class ForcePasswordChangeDialog extends JDialog {

    private final User user;
    private final JPasswordField password = new JPasswordField();
    private final JPasswordField confirm = new JPasswordField();
    private final char passwordEchoChar = password.getEchoChar();
    private final JCheckBox showPassword = new JCheckBox("Show passwords");
    private boolean changed;

    // Creates force password change dialog with the supplied values and prepares its required state.
    private ForcePasswordChangeDialog(JFrame owner, User user) {
        super(owner, "Change your password", true);
        this.user = user;
        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);   // no way around it with the X
        // Prevents the dialog from being dismissed before the required password change.
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override

            // Handles the window closing operation for this screen.
            public void windowClosing(java.awt.event.WindowEvent e) {
                dispose();
            }
        });
        build();
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    /** Returns true only if the password was changed. False means: go back to the login screen. */

    public static boolean show(JFrame owner, User user) {
        ForcePasswordChangeDialog dialog = new ForcePasswordChangeDialog(owner, user);
        dialog.setVisible(true);
        return dialog.changed;
    }

    // Configures the required controls and prepares the screen.
    private void build() {
        JLabel heading = new JLabel("Create your own password");
        heading.setFont(Theme.font(Font.BOLD, 22));
        JLabel note = new JLabel(UiHelper.wrap("Hello, <b>" + escape(user.getFullName()) + "</b>. You signed in with a "
                + "temporary password. Choose a new password of at least 8 characters to continue. You cannot open the system until you do.", 360));
        note.setForeground(Theme.MUTED);

        Theme.field(password, "At least 8 characters");
        Theme.field(confirm, "Type the new password again");
        password.setPreferredSize(new Dimension(360, 38));
        confirm.setPreferredSize(new Dimension(360, 38));
        showPassword.setOpaque(false);
        showPassword.setForeground(Theme.MUTED);
        showPassword.addActionListener(e -> {
            char echo = showPassword.isSelected() ? (char) 0 : passwordEchoChar;
            password.setEchoChar(echo);
            confirm.setEchoChar(echo);
        });
        JButton save = Theme.primary(new JButton("Save password and continue"));
        JButton cancel = Theme.secondary(new JButton("Back to login"));
        save.addActionListener(e -> save());
        cancel.addActionListener(e -> dispose());

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Theme.SURFACE);
        panel.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 30, 24, 30));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        Object[][] rows = {
            {heading, 0}, {note, 6},
            {new JLabel("New password"), 16}, {password, 5},
            {new JLabel("Confirm new password"), 10}, {confirm, 5}, {showPassword, 4},
            {save, 20}, {cancel, 8}
        };
        for (Object[] row : rows) {
            c.insets = new Insets((Integer) row[1], 0, 0, 0);
            panel.add((java.awt.Component) row[0], c);
        }
        setContentPane(panel);
        getRootPane().setDefaultButton(save);
    }

    // Saves the supplied values to the configured data store.
    private void save() {
        try {
            String newPassword = Validator.newPassword(new String(password.getPassword()), new String(confirm.getPassword()));
            new UserDAO().completeForcedChange(user.getId(), newPassword);
            changed = true;
            UiHelper.info(this, "Your password has been changed.");
            dispose();
        } catch (IllegalArgumentException | AccountException e) {
            UiHelper.warn(this, e.getMessage());
        } catch (SQLException e) {
            UiHelper.error(this, e);
        }
    }

    // Handles the escape operation for this screen.
    private static String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}

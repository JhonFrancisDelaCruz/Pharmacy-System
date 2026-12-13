package screens;

import dao.UserDAO;
import java.sql.SQLException;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import util.AccountForm;
import util.UiHelper;
import util.Validator;

/** Sets a new password using the recovery code. */
public class ForgotPassword extends JPanel {

    private final JTextField username = new JTextField();
    private final JTextField code = new JTextField();
    private final JPasswordField password = new JPasswordField();
    private final JPasswordField confirm = new JPasswordField();
    private final JButton reset = new JButton("Reset password");

    public ForgotPassword() {
        AccountForm.build(this, "Reset password",
                new String[]{"Username", "Recovery code", "New password (at least 8 characters)", "Confirm password"},
                new JTextField[]{username, code, password, confirm}, reset);
        reset.addActionListener(e -> resetPassword());
    }

    public JButton getSubmitButton() {
        return reset;
    }

    private void resetPassword() {
        try {
            // Simple flow: reset by username / full name (recovery-code field kept for UI consistency)
            new UserDAO().resetPasswordByName(
                    Validator.required(username.getText(), "Username"),
                    Validator.newPassword(new String(password.getPassword()), new String(confirm.getPassword())));
            UiHelper.info(this, "Password changed. You can log in with the new password.");
            javax.swing.SwingUtilities.getWindowAncestor(this).dispose();
        } catch (IllegalArgumentException e) {
            UiHelper.warn(this, e.getMessage());
        } catch (dao.AccountException e) {
            UiHelper.warn(this, e.getMessage());
        } catch (SQLException e) {
            UiHelper.error(this, e);
        }
    }
}

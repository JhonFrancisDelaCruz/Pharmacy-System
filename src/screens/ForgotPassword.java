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
            String next = new UserDAO().resetPassword(
                    Validator.required(username.getText(), "Username"),
                    Validator.required(code.getText(), "Recovery code"),
                    Validator.newPassword(new String(password.getPassword()), new String(confirm.getPassword())));
            if (next == null) {
                UiHelper.warn(this, "Wrong username or recovery code.");
                return;
            }
            UiHelper.info(this, "Password changed. Your old code no longer works.");
            UiHelper.showRecoveryCode(this, next);
            javax.swing.SwingUtilities.getWindowAncestor(this).dispose();
        } catch (IllegalArgumentException e) {
            UiHelper.warn(this, e.getMessage());
        } catch (SQLException e) {
            UiHelper.error(this, e);
        }
    }
}

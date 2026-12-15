package screens;

import dao.UserDAO;
import dao.UserDAO.PinResult;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;
import model.User;
import util.RecoveryPin;
import util.RecoveryPinPanel;
import util.Theme;
import util.UiHelper;
import util.Validator;

/**
 * Admin "Forgot Password?" in three steps:
 * 1) enter the 8-digit Recovery PIN, 2) choose a new password,
 * 3) see the brand-new Recovery PIN and confirm it. Nothing is saved until step 3 is confirmed.
 */
public class AdminRecoveryDialog extends JDialog {

    private final User admin;
    private final CardLayout cards = new CardLayout();
    private final JPanel stack = new JPanel(cards);
    private final JLabel step = new JLabel();

    private final javax.swing.JTextField pinField = new javax.swing.JTextField();
    private final JPasswordField password = new JPasswordField();
    private final JPasswordField confirm = new JPasswordField();
    private final JPanel pinHolder = Theme.clear(new BorderLayout());
    private final JButton save = new JButton("Save New Password");

    private String oldPin;          // verified in step 1, re-checked when saving
    private String newPassword;     // chosen in step 2
    private RecoveryPinPanel newPinPanel;

    // Creates admin recovery dialog with the supplied values and prepares its required state.
    public AdminRecoveryDialog(JFrame owner, User admin) {
        super(owner, "Admin password recovery", true);
        this.admin = admin;
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        build();
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    // Configures the required controls and prepares the screen.
    private void build() {
        step.setForeground(Theme.MUTED);
        step.setFont(Theme.font(Font.BOLD, 11));
        stack.setOpaque(false);
        stack.add(pinStep(), "pin");
        stack.add(passwordStep(), "password");
        stack.add(newPinStep(), "newpin");

        JPanel root = new JPanel(new BorderLayout(0, 10));
        root.setBackground(Theme.SURFACE);
        root.setBorder(javax.swing.BorderFactory.createEmptyBorder(22, 30, 22, 30));
        root.add(step, BorderLayout.NORTH);
        root.add(stack, BorderLayout.CENTER);
        setContentPane(root);
        goTo("pin", 1);
    }

    // Handles the go to operation for this screen.
    private void goTo(String card, int number) {
        step.setText("STEP " + number + " OF 3");
        cards.show(stack, card);
        // each card has its own default button
        getRootPane().setDefaultButton(switch (card) {
            case "pin" -> verifyButton;
            case "password" -> continueButton;
            default -> save;
        });
    }

    private final JButton verifyButton = new JButton("Verify PIN");
    private final JButton continueButton = new JButton("Continue");

    // ---------- step 1 ----------
    private JPanel pinStep() {
        JLabel heading = heading("Enter your Recovery PIN");
        JLabel note = new JLabel(UiHelper.wrap("Enter the 8-digit Recovery PIN for <b>" + admin.getFullName().replace("<", "&lt;")
                + "</b> that you saved when the system was set up.", 340));
        note.setForeground(Theme.MUTED);
        Theme.field(pinField, "0000-0000");
        pinField.setFont(Theme.font(Font.BOLD, 22));
        pinField.setHorizontalAlignment(SwingConstants.CENTER);
        pinField.setPreferredSize(new Dimension(340, 48));
        Theme.primary(verifyButton);
        JButton cancel = cancelButton();
        verifyButton.addActionListener(e -> verifyPin());
        return form(new Object[][]{{heading, 0}, {note, 6}, {pinField, 18}, {verifyButton, 18}, {cancel, 8}});
    }

    // Handles the verify pin operation for this screen.
    private void verifyPin() {
        if (!RecoveryPin.isValid(pinField.getText())) {
            UiHelper.warn(this, "The Recovery PIN is 8 digits, for example 4829-7310.");
            return;
        }
        try {
            PinResult result = new UserDAO().checkAdminPin(pinField.getText());
            switch (result.status) {
                case OK -> {
                    oldPin = pinField.getText();
                    pinField.setText("");
                    goTo("password", 2);
                    password.requestFocusInWindow();
                }
                case WRONG_PIN -> {
                    pinField.setText("");
                    UiHelper.warn(this, "That PIN is not correct.\nAttempts left before the PIN is locked for "
                            + UserDAO.PIN_LOCK_MINUTES + " minutes: " + result.attemptsLeft);
                }
                case LOCKED -> UiHelper.warn(this, "Too many wrong PINs. Recovery is locked.\nTry again in about "
                        + result.minutesLeft + " minute" + (result.minutesLeft == 1 ? "" : "s") + ".");
                default -> UiHelper.warn(this, "This Admin account has no Recovery PIN on file, so it cannot be recovered here.");
            }
        } catch (SQLException e) {
            UiHelper.error(this, e);
        }
    }

    // ---------- step 2 ----------
    private JPanel passwordStep() {
        JLabel heading = heading("Choose a new password");
        JLabel note = new JLabel("PIN accepted. Enter the new Admin password.");
        note.setForeground(Theme.MUTED);
        Theme.field(password, "At least 8 characters");
        Theme.field(confirm, "Type the new password again");
        password.setPreferredSize(new Dimension(340, 38));
        confirm.setPreferredSize(new Dimension(340, 38));
        Theme.primary(continueButton);
        continueButton.addActionListener(e -> choosePassword());
        return form(new Object[][]{{heading, 0}, {note, 6}, {new JLabel("New password"), 14}, {password, 5},
            {new JLabel("Confirm new password"), 10}, {confirm, 5}, {continueButton, 18}, {cancelButton(), 8}});
    }

    // Handles the choose password operation for this screen.
    private void choosePassword() {
        try {
            newPassword = Validator.newPassword(new String(password.getPassword()), new String(confirm.getPassword()));
        } catch (IllegalArgumentException e) {
            UiHelper.warn(this, e.getMessage());
            return;
        }
        // generate the replacement PIN once, here
        newPinPanel = new RecoveryPinPanel(RecoveryPin.generate(), admin::getFullName,
                "I have written down or saved my new Recovery PIN");
        newPinPanel.getCheckbox().addActionListener(e -> save.setEnabled(newPinPanel.getCheckbox().isSelected()));
        pinHolder.removeAll();
        pinHolder.add(newPinPanel, BorderLayout.CENTER);
        save.setEnabled(false);
        goTo("newpin", 3);
        pack();
    }

    // ---------- step 3 ----------
    private JPanel newPinStep() {
        JLabel heading = heading("Your new Recovery PIN");
        JLabel note = new JLabel(UiHelper.wrap("For safety, a <b>brand-new PIN</b> replaces the old one. The old PIN stops working "
                + "once you save. Nothing changes if you cancel.", 340));
        note.setForeground(Theme.MUTED);
        Theme.primary(save);
        save.setEnabled(false);
        save.addActionListener(e -> saveAll());
        return form(new Object[][]{{heading, 0}, {note, 6}, {pinHolder, 14}, {save, 18}, {cancelButton(), 8}});
    }

    // Saves the supplied values to the configured data store.
    private void saveAll() {
        if (newPinPanel == null || !newPinPanel.getCheckbox().isSelected()) {
            return;
        }
        try {
            boolean ok = new UserDAO().resetAdminPassword(oldPin, newPassword, newPinPanel.getPin());
            if (!ok) {
                UiHelper.warn(this, "The old Recovery PIN is no longer valid, so nothing was changed. Please start again.");
                dispose();
                return;
            }
            UiHelper.info(this, "Your password has been changed and your new Recovery PIN is active.\n"
                    + "The old PIN no longer works. Sign in with your new password.");
            dispose();
        } catch (SQLException e) {
            UiHelper.error(this, e);
        }
    }

    // ---------- small helpers ----------
    private JLabel heading(String text) {
        JLabel label = new JLabel(text);
        label.setFont(Theme.font(Font.BOLD, 22));
        return label;
    }

    // Returns whether cancel button is true.
    private JButton cancelButton() {
        JButton cancel = Theme.secondary(new JButton("Cancel"));
        cancel.addActionListener(e -> dispose());
        return cancel;
    }

    // Handles the form operation for this screen.
    private JPanel form(Object[][] rows) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        for (Object[] row : rows) {
            c.insets = new Insets((Integer) row[1], 0, 0, 0);
            panel.add((java.awt.Component) row[0], c);
        }
        return panel;
    }
}

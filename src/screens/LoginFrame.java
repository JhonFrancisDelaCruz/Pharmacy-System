package screens;

import dao.AccountException;
import dao.UserDAO;
import dao.UserDAO.LoginResult;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.WindowConstants;
import model.User;
import util.Theme;
import util.Session;
import dao.AuditDAO;
import db.DBconnection;
import java.awt.Color;
import util.UiHelper;
import util.Validator;

/**
 * Simple login and sign-up (no role selection).
 * Login: username + password.
 * Sign up: full name + username + password.
 */
public class LoginFrame extends JFrame {

    private final JTextField usernameField = new JTextField();
    private final JPasswordField password = new JPasswordField();
    private final JButton login = new JButton("Login");
    private final JLabel hint = new JLabel(" ");
    private final JLabel serverStatus = new JLabel("Checking database connection...");
    // Load the pharmacy image from src/components/imgs.
    private final java.awt.Image loginImage = loadLoginImage();

    private static java.awt.Image loadLoginImage() {
        java.net.URL url = LoginFrame.class.getResource("/components/imgs/medicines.jpeg");
        return url == null ? null : new javax.swing.ImageIcon(url).getImage();
    }

    public LoginFrame() {
        setTitle("PharmaStock - Login");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        build();
        pack();
        setLocationRelativeTo(null);
    }

    private void build() {
        JPanel hero = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(java.awt.Graphics g) {
                java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
                if (loginImage != null && loginImage.getWidth(this) > 0 && loginImage.getHeight(this) > 0) {
                    double scale = Math.max((double) getWidth() / loginImage.getWidth(this),
                            (double) getHeight() / loginImage.getHeight(this));
                    int w = (int) (loginImage.getWidth(this) * scale);
                    int h = (int) (loginImage.getHeight(this) * scale);
                    g2.drawImage(loginImage, (getWidth() - w) / 2, (getHeight() - h) / 2, w, h, this);
                    g2.setColor(new Color(8, 35, 25, 150));
                    g2.fillRect(0, 0, getWidth(), getHeight());
                } else {
                    g2.setPaint(new java.awt.GradientPaint(0, 0, Theme.SIDEBAR,
                            getWidth(), getHeight(), Theme.GREEN));
                    g2.fillRect(0, 0, getWidth(), getHeight());
                }
                g2.dispose();
            }
        };
        JPanel words = Theme.clear(new java.awt.GridLayout(0, 1, 0, 4));
        for (String line : new String[]{"Pharmacy Expiry", "and Stock Alert", "System"}) {
            JLabel label = new JLabel(line);
            label.setFont(Theme.font(Font.BOLD, 30));
            label.setForeground(java.awt.Color.WHITE);
            words.add(label);
        }
        JLabel tag = new JLabel("Know what is expiring and what to restock.");
        tag.setFont(Theme.font(Font.PLAIN, 14));
        tag.setForeground(java.awt.Color.WHITE);
        words.add(tag);
        hero.add(words);
        hero.setPreferredSize(new Dimension(420, 540));

        JLabel welcome = new JLabel("Welcome back");
        welcome.setFont(Theme.font(Font.BOLD, 24));

        Theme.field(usernameField, "Username");
        Theme.field(password, null);
        Theme.primary(login);
        usernameField.setPreferredSize(new Dimension(290, 40));
        password.setPreferredSize(new Dimension(290, 40));
        login.setPreferredSize(new Dimension(290, 42));
        hint.setForeground(Theme.MUTED);
        hint.setFont(Theme.font(Font.PLAIN, 12));

        JButton forgot = Theme.link(new JButton("Forgot Password?"));
        forgot.addActionListener(e -> forgotPassword());

        JPanel form = Theme.card(new GridBagLayout());
        form.setBorder(javax.swing.BorderFactory.createEmptyBorder(30, 32, 28, 32));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        Object[][] rows = {
            {welcome, 0},
            {serverStatus, 8},
            {new JLabel("Username"), 16}, {usernameField, 6},
            {new JLabel("Password"), 14}, {password, 6},
            {hint, 6}, {login, 10}, {forgot, 12}
        };
        for (Object[] row : rows) {
            c.insets = new Insets((Integer) row[1], 0, 0, 0);
            form.add((java.awt.Component) row[0], c);
        }
        forgot.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);

        JPanel right = new JPanel(new GridBagLayout());
        right.setBackground(Theme.PAGE);
        right.setPreferredSize(new Dimension(470, 540));
        right.add(form);

        getContentPane().setLayout(new BorderLayout());
        add(hero, BorderLayout.WEST);
        add(right, BorderLayout.CENTER);

        login.addActionListener(e -> login());
        refreshServerStatus();
        new javax.swing.Timer(10000, e -> refreshServerStatus()).start();
        getRootPane().setDefaultButton(login);
        SwingFocus.later(usernameField);
    }

    private void login() {
        String username = usernameField.getText() == null ? "" : usernameField.getText().trim();
        String typed = new String(password.getPassword());
        if (username.isEmpty()) {
            UiHelper.warn(this, "Enter your username.");
            return;
        }
        if (typed.isEmpty()) {
            UiHelper.warn(this, "Enter your password.");
            return;
        }
        try {
            LoginResult result = new UserDAO().loginByName(username, typed);
            switch (result.status) {
                case OK -> openApp(result.user);
                case WRONG_PASSWORD -> {
                    password.setText("");
                    hint.setText("Incorrect password. " + result.attemptsLeft + " attempt"
                            + (result.attemptsLeft == 1 ? "" : "s") + " left.");
                    UiHelper.warn(this, "Incorrect password.\nAttempts left before this account is locked for "
                            + UserDAO.LOGIN_LOCK_MINUTES + " minutes: " + result.attemptsLeft);
                }
                case LOCKED -> {
                    password.setText("");
                    UiHelper.warn(this, "Too many wrong passwords. This account is locked.\nTry again in about "
                            + result.minutesLeft + " minute" + (result.minutesLeft == 1 ? "" : "s")
                            + ", or use Forgot Password?");
                }
                case INACTIVE -> UiHelper.warn(this, "This account has been deactivated.");
                default -> UiHelper.warn(this, "No account found with that username.\nContact your Admin to create an account.");
            }
        } catch (SQLException e) {
            UiHelper.warn(this, "The shared database server is offline or unreachable.\n"
                    + "Connect to the same Wi-Fi/hotspot as the server laptop, then try again.\n\n"
                    + e.getMessage());
            refreshServerStatus();
        }
    }

    private void refreshServerStatus() {
        new javax.swing.SwingWorker<Boolean, Void>() {
            @Override protected Boolean doInBackground() {
                try (java.sql.Connection ignored = DBconnection.getConnection()) { return true; }
                catch (SQLException e) { return false; }
            }
            @Override protected void done() {
                try {
                    boolean online = get();
                    serverStatus.setText(online ? "● Database server connected" : "● Database server offline");
                    serverStatus.setForeground(online ? new Color(35, 155, 95) : new Color(205, 65, 65));
                } catch (Exception e) {
                    serverStatus.setText("● Database status unavailable");
                    serverStatus.setForeground(new Color(205, 65, 65));
                }
            }
        }.execute();
    }

    private void openApp(User user) throws SQLException {
        if (user.mustChangePassword()) {
            if (!ForcePasswordChangeDialog.show(this, user)) {
                password.setText("");
                return;
            }
            user = new UserDAO().findById(user.getId());
        }
        Session.start(user);
        new AuditDAO().log("LOGIN", "Signed in from this laptop");
        new MainFrame(user).setVisible(true);
        dispose();
    }

    /** Create a new account: full name + username + password (no role). */
    private void signUp() {
        JTextField fullName = new JTextField();
        JTextField username = new JTextField();
        Theme.field(fullName, "Your full name");
        Theme.field(username, "Choose a username");
        fullName.setPreferredSize(new Dimension(280, 38));
        username.setPreferredSize(new Dimension(280, 38));
        JPasswordField pass = new JPasswordField();
        JPasswordField confirm = new JPasswordField();
        Theme.field(pass, null);
        Theme.field(confirm, null);
        pass.setPreferredSize(new Dimension(280, 38));
        confirm.setPreferredSize(new Dimension(280, 38));

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        c.insets = new Insets(0, 0, 4, 0);
        form.add(new JLabel("Full name"), c);
        form.add(fullName, c);
        c.insets = new Insets(10, 0, 4, 0);
        form.add(new JLabel("Username"), c);
        c.insets = new Insets(0, 0, 0, 0);
        form.add(username, c);
        c.insets = new Insets(10, 0, 4, 0);
        form.add(new JLabel("Password (min. 6 characters)"), c);
        c.insets = new Insets(0, 0, 0, 0);
        form.add(pass, c);
        c.insets = new Insets(10, 0, 4, 0);
        form.add(new JLabel("Confirm password"), c);
        c.insets = new Insets(0, 0, 0, 0);
        form.add(confirm, c);

        if (JOptionPane.showConfirmDialog(this, form, "Sign Up",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            String name = Validator.required(fullName.getText(), "Full name");
            String user = Validator.required(username.getText(), "Username");
            String p1 = new String(pass.getPassword());
            String p2 = new String(confirm.getPassword());
            if (p1.length() < 6) {
                UiHelper.warn(this, "Password must be at least 6 characters.");
                return;
            }
            if (!p1.equals(p2)) {
                UiHelper.warn(this, "Password and confirmation do not match.");
                return;
            }
            User created = new UserDAO().signUp(name, user, p1);
            UiHelper.info(this, "Account created for " + created.getFullName()
                    + " (@" + created.getUsername() + ").\nYou can log in now.");
            usernameField.setText(created.getUsername());
            password.setText("");
            SwingFocus.later(password);
        } catch (IllegalArgumentException | AccountException e) {
            UiHelper.warn(this, e.getMessage());
        } catch (SQLException e) {
            UiHelper.error(this, e);
        }
    }

    /** Reset password by username (or full name). */
    private void forgotPassword() {
        JTextField userOrName = new JTextField(usernameField.getText());
        Theme.field(userOrName, "Username or full name");
        userOrName.setPreferredSize(new Dimension(280, 38));
        JPasswordField pass = new JPasswordField();
        JPasswordField confirm = new JPasswordField();
        Theme.field(pass, null);
        Theme.field(confirm, null);
        pass.setPreferredSize(new Dimension(280, 38));
        confirm.setPreferredSize(new Dimension(280, 38));

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        c.insets = new Insets(0, 0, 4, 0);
        form.add(new JLabel("Username or full name"), c);
        form.add(userOrName, c);
        c.insets = new Insets(10, 0, 4, 0);
        form.add(new JLabel("New password (min. 6 characters)"), c);
        c.insets = new Insets(0, 0, 0, 0);
        form.add(pass, c);
        c.insets = new Insets(10, 0, 4, 0);
        form.add(new JLabel("Confirm new password"), c);
        c.insets = new Insets(0, 0, 0, 0);
        form.add(confirm, c);

        if (JOptionPane.showConfirmDialog(this, form, "Forgot Password",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            String key = Validator.required(userOrName.getText(), "Username or full name");
            String p1 = new String(pass.getPassword());
            String p2 = new String(confirm.getPassword());
            if (p1.length() < 6) {
                UiHelper.warn(this, "Password must be at least 6 characters.");
                return;
            }
            if (!p1.equals(p2)) {
                UiHelper.warn(this, "Password and confirmation do not match.");
                return;
            }
            new UserDAO().resetPasswordByName(key, p1);
            UiHelper.info(this, "Password updated. You can log in with the new password.");
            usernameField.setText(key);
            password.setText("");
            SwingFocus.later(password);
        } catch (IllegalArgumentException | AccountException e) {
            UiHelper.warn(this, e.getMessage());
        } catch (SQLException e) {
            UiHelper.error(this, e);
        }
    }

    private static final class SwingFocus {
        static void later(java.awt.Component component) {
            javax.swing.SwingUtilities.invokeLater(component::requestFocusInWindow);
        }
    }
}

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
    // Polls the database every 10 s while this window is open. It is stopped in dispose();
    // before, it kept opening a database connection every 10 s for the whole session after login.
    private javax.swing.Timer statusTimer;
    // Load the pharmacy image from src/components/imgs.
    private final java.awt.Image loginImage = loadLoginImage();

    // Loads the required data from its configured source.
    private static java.awt.Image loadLoginImage() {
        java.net.URL url = LoginFrame.class.getResource("/components/imgs/medicines.jpeg");
        return url == null ? null : new javax.swing.ImageIcon(url).getImage();
    }

    // Creates login frame with the supplied values and prepares its required state.
    public LoginFrame() {
        setUndecorated(true);
        setTitle("PharmaStock - Login");
        setIconImage(util.BrandAssets.windowIcon());
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        build();
        pack();
        setLocationRelativeTo(null);
    }

    // Configures the required controls and prepares the screen.
    private void build() {
        JPanel hero = new JPanel(new GridBagLayout()) {
            @Override

            // Draws the custom component using its current state.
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
        welcome.setForeground(Color.WHITE);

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

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(true);
        form.setBackground(Theme.SIDEBAR);
        form.setBorder(javax.swing.BorderFactory.createEmptyBorder(30, 32, 28, 32));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        JLabel usernameLabel = new JLabel("Username");
        JLabel passwordLabel = new JLabel("Password");
        usernameLabel.setForeground(Color.WHITE);
        passwordLabel.setForeground(Color.WHITE);
        hint.setForeground(new Color(226, 232, 240));
        Object[][] rows = {
            {welcome, 0},
            {serverStatus, 8},
            {usernameLabel, 16}, {usernameField, 6},
            {passwordLabel, 14}, {password, 6},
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
        statusTimer = new javax.swing.Timer(10000, e -> refreshServerStatus());
        statusTimer.start();
        getRootPane().setDefaultButton(login);
        SwingFocus.later(usernameField);
    }

    // Handles the login operation for this screen.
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

    @Override
    public void dispose() {
        if (statusTimer != null) {
            statusTimer.stop();
        }
        super.dispose();
    }

    // Reloads the latest data and refreshes the displayed controls.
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

    // Displays the requested information to the user.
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

    /** Staff password resets are Admin-managed; Admin recovery requires the saved Recovery PIN. */

    private void forgotPassword() {
        int choice = javax.swing.JOptionPane.showConfirmDialog(this,
                "<html><b>Staff accounts</b><br>"
                + "Ask your Admin to issue a temporary password. Staff cannot reset their own password here."
                + "<br><br><b>Admin account</b><br>"
                + "Continue only if you have the Admin Recovery PIN saved during setup.</html>",
                "Password recovery", javax.swing.JOptionPane.YES_NO_OPTION,
                javax.swing.JOptionPane.QUESTION_MESSAGE);
        if (choice != javax.swing.JOptionPane.YES_OPTION) {
            return;
        }
        try {
            User admin = new UserDAO().findAdmin();
            if (admin == null) {
                UiHelper.warn(this, "No Admin account was found. Contact your system administrator.");
                return;
            }
            new AdminRecoveryDialog(this, admin).setVisible(true);
        } catch (SQLException e) {
            UiHelper.error(this, e);
        }
    }

    private static final class SwingFocus {
        // Schedules focus on a component after Swing finishes the current UI update.
        static void later(java.awt.Component component) {
            javax.swing.SwingUtilities.invokeLater(component::requestFocusInWindow);
        }
    }
}

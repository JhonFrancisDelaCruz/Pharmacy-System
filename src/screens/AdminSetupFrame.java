package screens;

import dao.AccountException;
import dao.UserDAO;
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
import util.RecoveryPin;
import util.RecoveryPinPanel;
import util.Theme;
import util.UiHelper;
import util.Validator;

/**
 * First-time Admin Setup. Launched instead of the login screen while no Admin exists,
 * and never again once an Admin has been created.
 */
public class AdminSetupFrame extends JFrame {

    private final JTextField fullName = new JTextField();
    private final JPasswordField password = new JPasswordField();
    private final JPasswordField confirm = new JPasswordField();
    private final JButton complete = new JButton("Complete Setup");
    private final RecoveryPinPanel pinPanel;

    // Creates admin setup frame with the supplied values and prepares its required state.
    public AdminSetupFrame() {
        setTitle("PharmaStock - First-time setup");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        // The PIN is generated here but only saved to the database when "Complete Setup" succeeds.
        pinPanel = new RecoveryPinPanel(RecoveryPin.generate(),
                () -> fullName.getText().trim().isEmpty() ? "(Admin)" : fullName.getText().trim(),
                "I have written down or saved my Recovery PIN");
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
                g2.setPaint(new java.awt.GradientPaint(0, 0, Theme.SIDEBAR, getWidth(), getHeight(), Theme.GREEN));
                g2.fillRect(0, 0, getWidth(), getHeight());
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
        JLabel tag = new JLabel(UiHelper.wrap("Welcome! Create the one and only Admin account to get started.", 270));
        tag.setFont(Theme.font(Font.PLAIN, 14));
        tag.setForeground(java.awt.Color.WHITE);
        words.add(tag);
        hero.add(words);
        hero.setPreferredSize(new Dimension(380, 10));

        JLabel heading = new JLabel("Set up the Admin account");
        heading.setFont(Theme.font(Font.BOLD, 24));
        JLabel note = new JLabel(UiHelper.wrap("This is a one-time step. Only <b>one</b> Admin account can ever exist.", 380));
        note.setForeground(Theme.MUTED);

        Theme.field(fullName, "e.g. Maria Santos");
        Theme.field(password, "At least 8 characters");
        Theme.field(confirm, "Type the password again");
        Theme.primary(complete);
        complete.setEnabled(false);
        for (JTextField f : new JTextField[]{fullName, password, confirm}) {
            f.setPreferredSize(new Dimension(380, 38));
        }
        complete.setPreferredSize(new Dimension(380, 42));

        JPanel form = Theme.card(new GridBagLayout());
        form.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 30, 24, 30));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        Object[][] rows = {
            {heading, 0}, {note, 4},
            {new JLabel("Full name"), 14}, {fullName, 5},
            {new JLabel("Password"), 10}, {password, 5},
            {new JLabel("Confirm password"), 10}, {confirm, 5},
            {pinPanel, 18}, {complete, 14}
        };
        for (Object[] row : rows) {
            c.insets = new Insets((Integer) row[1], 0, 0, 0);
            form.add((java.awt.Component) row[0], c);
        }

        pinPanel.getCheckbox().addActionListener(e -> complete.setEnabled(pinPanel.getCheckbox().isSelected()));
        complete.addActionListener(e -> completeSetup());
        getRootPane().setDefaultButton(complete);

        JPanel right = new JPanel(new GridBagLayout());
        right.setBackground(Theme.PAGE);
        right.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 40, 24, 40));
        right.add(form);

        getContentPane().setLayout(new BorderLayout());
        add(hero, BorderLayout.WEST);
        add(right, BorderLayout.CENTER);
    }

    // Handles the complete setup operation for this screen.
    private void completeSetup() {
        if (!pinPanel.getCheckbox().isSelected()) {
            return;   // button is disabled anyway; this is a second guard
        }
        try {
            String name = Validator.required(fullName.getText(), "Full name");
            String pass = Validator.newPassword(new String(password.getPassword()), new String(confirm.getPassword()));
            new UserDAO().createAdmin(name, pass, pinPanel.getPin());
            UiHelper.info(this, "Setup complete. Sign in as Admin with the password you just chose.");
            dispose();
            new LoginFrame().setVisible(true);
        } catch (IllegalArgumentException | AccountException e) {
            UiHelper.warn(this, e.getMessage());
        } catch (SQLException e) {
            UiHelper.error(this, e);
        }
    }
}

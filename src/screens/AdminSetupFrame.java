package screens;

import dao.AccountException;
import dao.UserDAO;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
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
 * First-time Admin setup. It is shown only while the database has no Admin account.
 * The Admin credentials and Recovery PIN are saved together after validation.
 */
public class AdminSetupFrame extends JFrame {

    private final JTextField fullName = new JTextField();
    private final JPasswordField password = new JPasswordField();
    private final JPasswordField confirm = new JPasswordField();
    private final JButton complete = new JButton("Create Admin Account");
    private final RecoveryPinPanel pinPanel;

    public AdminSetupFrame() {
        setTitle("PharmaStock - Admin setup");
        setIconImage(util.BrandAssets.windowIcon());
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        pinPanel = new RecoveryPinPanel(
                RecoveryPin.generate(),
                () -> fullName.getText().trim().isEmpty() ? "PharmaStock Admin" : fullName.getText().trim(),
                "I have saved my Recovery PIN somewhere safe"
        );
        build();
        pack();
        setMinimumSize(new Dimension(980, 680));
        setLocationRelativeTo(null);
    }

    private static java.awt.Image loadSetupImage() {
        java.net.URL url = AdminSetupFrame.class.getResource("/components/imgs/medicines.jpeg");
        return url == null ? null : new javax.swing.ImageIcon(url).getImage();
    }

    private void build() {
        JPanel hero = new JPanel(new GridBagLayout()) {
            private final java.awt.Image image = loadSetupImage();

            @Override
            protected void paintComponent(Graphics graphics) {
                super.paintComponent(graphics);
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                if (image != null && image.getWidth(this) > 0 && image.getHeight(this) > 0) {
                    double scale = Math.max((double) getWidth() / image.getWidth(this),
                            (double) getHeight() / image.getHeight(this));
                    int w = (int) Math.ceil(image.getWidth(this) * scale);
                    int h = (int) Math.ceil(image.getHeight(this) * scale);
                    g.drawImage(image, (getWidth() - w) / 2, (getHeight() - h) / 2, w, h, this);
                    g.setColor(new Color(7, 35, 25, 172));
                    g.fillRect(0, 0, getWidth(), getHeight());
                } else {
                    g.setPaint(new GradientPaint(0, 0, Theme.SIDEBAR, getWidth(), getHeight(), Theme.GREEN));
                    g.fillRect(0, 0, getWidth(), getHeight());
                }
                g.dispose();
            }
        };
        hero.setOpaque(false);
        hero.setPreferredSize(new Dimension(390, 650));

        JPanel heroWords = Theme.clear(new java.awt.GridLayout(0, 1, 0, 8));
        javax.swing.ImageIcon logoIcon = util.BrandAssets.logo(76, 76);
        if (logoIcon != null) {
            heroWords.add(new JLabel(logoIcon));
        }
        JLabel brand = new JLabel("PHARMASTOCK");
        brand.setFont(Theme.font(Font.BOLD, 15));
        brand.setForeground(new Color(205, 245, 222));
        heroWords.add(brand);

        JLabel title = new JLabel("<html><div style='width:300px'>Your pharmacy.<br>One smarter system.</div></html>");
        title.setFont(Theme.font(Font.BOLD, 31));
        title.setForeground(Color.WHITE);
        heroWords.add(title);

        JLabel description = new JLabel("<html><div style='width:290px'>Set up the main administrator account to manage medicines, stock, sales, and reports.</div></html>");
        description.setFont(Theme.font(Font.PLAIN, 14));
        description.setForeground(Color.WHITE);
        heroWords.add(description);

        GridBagConstraints heroConstraints = new GridBagConstraints();
        heroConstraints.gridx = 0;
        heroConstraints.gridy = 0;
        heroConstraints.weightx = 1;
        heroConstraints.weighty = 1;
        heroConstraints.anchor = GridBagConstraints.CENTER;
        hero.add(heroWords, heroConstraints);

        JLabel heading = new JLabel("Create your Admin account");
        heading.setFont(Theme.font(Font.BOLD, 25));
        JLabel note = new JLabel(UiHelper.wrap(
                "This is a one-time setup. Create the account that will manage your PharmaStock system.", 440));
        note.setForeground(Theme.MUTED);

        Theme.field(fullName, "Enter the administrator's full name");
        Theme.field(password, "At least 8 characters");
        Theme.field(confirm, "Enter the same password again");
        Theme.primary(complete);

        Dimension fieldSize = new Dimension(440, 40);
        for (JTextField field : new JTextField[]{fullName, password, confirm}) {
            field.setPreferredSize(fieldSize);
            field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        }
        complete.setPreferredSize(new Dimension(440, 46));
        complete.setEnabled(false);
        complete.setToolTipText("Save the Admin account after saving and confirming the Recovery PIN.");

        JPanel form = Theme.card(new GridBagLayout());
        form.setBorder(javax.swing.BorderFactory.createEmptyBorder(26, 30, 26, 30));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        Object[][] rows = {
            {heading, 0},
            {note, 6},
            {new JLabel("Administrator name"), 20},
            {fullName, 6},
            {new JLabel("Create password"), 14},
            {password, 6},
            {new JLabel("Confirm password"), 14},
            {confirm, 6},
            {pinPanel, 20},
            {complete, 18}
        };
        for (Object[] row : rows) {
            c.insets = new Insets((Integer) row[1], 0, 0, 0);
            form.add((java.awt.Component) row[0], c);
        }

        pinPanel.getCheckbox().addActionListener(e ->
                complete.setEnabled(pinPanel.getCheckbox().isSelected()));
        complete.addActionListener(e -> completeSetup());
        getRootPane().setDefaultButton(complete);

        JPanel right = new JPanel(new GridBagLayout());
        right.setBackground(Theme.PAGE);
        right.setBorder(javax.swing.BorderFactory.createEmptyBorder(22, 28, 22, 28));
        right.add(form);

        getContentPane().setLayout(new BorderLayout());
        add(hero, BorderLayout.WEST);
        add(right, BorderLayout.CENTER);
    }

    private void completeSetup() {
        if (!pinPanel.getCheckbox().isSelected()) {
            UiHelper.warn(this, "Save your Recovery PIN and confirm that you have kept it somewhere safe.");
            return;
        }

        complete.setEnabled(false);
        try {
            String name = Validator.required(fullName.getText(), "Administrator name");
            String pass = Validator.newPassword(
                    new String(password.getPassword()),
                    new String(confirm.getPassword()));
            new UserDAO().createAdmin(name, pass, pinPanel.getPin());

            UiHelper.info(this,
                    "Admin account created successfully. You can now sign in using your full name and password.");
            dispose();
            new LoginFrame().setVisible(true);
        } catch (IllegalArgumentException | AccountException e) {
            UiHelper.warn(this, e.getMessage());
        } catch (SQLException e) {
            UiHelper.error(this, e);
        } finally {
            if (isDisplayable()) {
                complete.setEnabled(pinPanel.getCheckbox().isSelected());
            }
        }
    }
}

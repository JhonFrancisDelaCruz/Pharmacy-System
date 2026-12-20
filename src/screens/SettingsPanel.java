package screens;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import model.User;
import util.AppSettings;
import util.Refreshable;
import util.Theme;
import util.UiHelper;

/** Discount & Tax, Pharmacy/Inventory, and Appearance (dark mode). */
public class SettingsPanel extends JPanel implements Refreshable {

    private final AppSettings settings = AppSettings.get();
    private JSpinner seniorPct;
    private JSpinner pwdPct;
    private JCheckBox vatExempt;
    private JTextField promoPresets;
    private JTextField storeName;
    private JTextField storeAddress;
    private JTextField storeContact;
    private JSpinner lowStock;
    private JSpinner nearExpiry;
    private JCheckBox darkMode;
    private JCheckBox autoPrintReceipt;

    // Creates settings panel with the supplied values and prepares its required state.
    public SettingsPanel(User user) {
        build();
    }

    // Configures the required controls and prepares the screen.
    private void build() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(Theme.font(Font.PLAIN, 13));
        tabs.addTab("Discount & Tax", discountTab());
        tabs.addTab("Pharmacy & Inventory", generalTab());
        tabs.addTab("Appearance", appearanceTab());

        JPanel actions = Theme.clear(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton save = Theme.primary(new JButton("Save changes"));
        save.addActionListener(e -> saveAll());
        actions.add(save);

        Theme.page(this, new JLabel("Settings"),
                "Discounts, store details, inventory alerts and theme",
                actions, tabs, null);
    }

    // Handles the discount tab operation for this screen.
    private JPanel discountTab() {
        seniorPct = new JSpinner(new SpinnerNumberModel(settings.getSeniorDiscountPercent(), 0, 100, 1));
        pwdPct = new JSpinner(new SpinnerNumberModel(settings.getPwdDiscountPercent(), 0, 100, 1));
        Theme.spinner(seniorPct);
        Theme.spinner(pwdPct);
        seniorPct.setPreferredSize(new Dimension(100, 34));
        pwdPct.setPreferredSize(new Dimension(100, 34));

        vatExempt = new JCheckBox("Treat Senior / PWD sales as VAT-exempt (receipt note only)");
        vatExempt.setSelected(settings.isVatExemptSeniorPwd());
        vatExempt.setOpaque(false);
        vatExempt.setForeground(Theme.TEXT);

        promoPresets = new JTextField(settings.getPromoPresets());
        Theme.field(promoPresets, "e.g. 10,15,25");
        promoPresets.setPreferredSize(new Dimension(280, 34));

        JPanel card = Theme.card(new GridBagLayout());
        card.setBorder(javax.swing.BorderFactory.createEmptyBorder(20, 22, 20, 22));
        GridBagConstraints c = gbc();
        card.add(section("Senior / PWD discounts"), c);
        card.add(label("Senior citizen discount (%)"), c);
        card.add(seniorPct, c);
        card.add(label("PWD discount (%)"), c);
        card.add(pwdPct, c);
        card.add(gap(8), c);
        card.add(vatExempt, c);
        card.add(gap(12), c);
        card.add(section("Promo presets"), c);
        card.add(label("Quick promo % values (comma-separated)"), c);
        card.add(promoPresets, c);
        return wrap(card);
    }

    // Handles the general tab operation for this screen.
    private JPanel generalTab() {
        storeName = new JTextField(settings.getStoreName());
        storeAddress = new JTextField(settings.getStoreAddress());
        storeContact = new JTextField(settings.getStoreContact());
        Theme.field(storeName, null);
        Theme.field(storeAddress, null);
        Theme.field(storeContact, null);
        for (JTextField f : new JTextField[]{storeName, storeAddress, storeContact}) {
            f.setPreferredSize(new Dimension(320, 34));
        }

        lowStock = new JSpinner(new SpinnerNumberModel(settings.getLowStockThreshold(), 1, 9999, 1));
        nearExpiry = new JSpinner(new SpinnerNumberModel(settings.getNearExpiryDays(), 1, 365, 1));
        Theme.spinner(lowStock);
        Theme.spinner(nearExpiry);
        lowStock.setPreferredSize(new Dimension(100, 34));
        nearExpiry.setPreferredSize(new Dimension(100, 34));

        autoPrintReceipt = new JCheckBox("Automatically print receipt after each completed sale");
        autoPrintReceipt.setSelected(settings.isAutoPrintReceipt());
        autoPrintReceipt.setOpaque(false);
        autoPrintReceipt.setForeground(Theme.TEXT);

        JPanel card = Theme.card(new GridBagLayout());
        card.setBorder(javax.swing.BorderFactory.createEmptyBorder(20, 22, 20, 22));
        GridBagConstraints c = gbc();
        card.add(section("Pharmacy details — printed on receipts"), c);
        card.add(label("Pharmacy name"), c);
        card.add(storeName, c);
        card.add(label("Address"), c);
        card.add(storeAddress, c);
        card.add(label("Contact phone / email"), c);
        card.add(storeContact, c);
        card.add(gap(12), c);
        card.add(section("Inventory alerts"), c);
        card.add(label("Default low-stock threshold (units)"), c);
        card.add(lowStock, c);
        card.add(label("Near-expiry warning (days before expiry)"), c);
        card.add(nearExpiry, c);
        card.add(gap(12), c);
        card.add(section("Receipt printing"), c);
        card.add(autoPrintReceipt, c);
        card.add(label("When enabled, completed sales print directly to the Windows default printer without opening the receipt preview."), c);
        return wrap(card);
    }

    // Handles the appearance tab operation for this screen.
    private JPanel appearanceTab() {
        darkMode = new JCheckBox("Enable dark mode");
        darkMode.setSelected(settings.isDarkMode());
        darkMode.setOpaque(false);
        darkMode.setForeground(Theme.TEXT);
        darkMode.setFont(Theme.font(Font.PLAIN, 14));

        JLabel hint = new JLabel("<html>Dark mode switches the whole app to a darker palette.<br>"
                + "Your choice is saved and applied the next time you open the program.</html>");
        hint.setForeground(Theme.MUTED);
        hint.setFont(Theme.font(Font.PLAIN, 12));

        // Live preview when toggled (also saved on Save changes)
        darkMode.addActionListener(e -> {
            boolean on = darkMode.isSelected();
            // Apply palette first, then save so listeners restyle with new colors
            Theme.applyTheme(on);
            settings.setDarkMode(on);
            darkMode.setForeground(Theme.TEXT);
            hint.setForeground(Theme.MUTED);
        });

        JPanel card = Theme.card(new GridBagLayout());
        card.setBorder(javax.swing.BorderFactory.createEmptyBorder(20, 22, 20, 22));
        GridBagConstraints c = gbc();
        card.add(section("Theme"), c);
        card.add(darkMode, c);
        card.add(gap(8), c);
        card.add(hint, c);
        return wrap(card);
    }

    // Saves the supplied values to the configured data store.
    private void saveAll() {
        settings.setSeniorDiscountPercent((Integer) seniorPct.getValue());
        settings.setPwdDiscountPercent((Integer) pwdPct.getValue());
        settings.setVatExemptSeniorPwd(vatExempt.isSelected());
        settings.setPromoPresets(promoPresets.getText());
        settings.setStoreName(storeName.getText());
        settings.setStoreAddress(storeAddress.getText());
        settings.setStoreContact(storeContact.getText());
        settings.setLowStockThreshold((Integer) lowStock.getValue());
        settings.setNearExpiryDays((Integer) nearExpiry.getValue());
        settings.setAutoPrintReceipt(autoPrintReceipt.isSelected());
        if (darkMode != null) {
            Theme.applyTheme(darkMode.isSelected());
            settings.setDarkMode(darkMode.isSelected());
        }
        settings.saveAll();
        UiHelper.info(this, "Settings saved.");
    }

    @Override

    // Reloads the latest data and refreshes the displayed controls.
    public void refresh() { }

    // Handles the wrap operation for this screen.
    private static JPanel wrap(JPanel card) {
        JPanel outer = Theme.clear(new BorderLayout());
        outer.setBackground(Theme.PAGE);
        JPanel pad = Theme.clear(new BorderLayout());
        pad.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 0, 8, 0));
        pad.add(card, BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(pad);
        Theme.scroll(scroll);
        scroll.setBorder(null);
        outer.add(scroll, BorderLayout.CENTER);
        return outer;
    }

    // Handles the gbc operation for this screen.
    private static GridBagConstraints gbc() {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        c.insets = new Insets(0, 0, 6, 0);
        c.anchor = GridBagConstraints.WEST;
        return c;
    }

    // Handles the section operation for this screen.
    private static JLabel section(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.font(Font.BOLD, 15));
        l.setForeground(Theme.TEXT);
        return l;
    }

    // Handles the label operation for this screen.
    private static JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(Theme.MUTED);
        l.setFont(Theme.font(Font.PLAIN, 12));
        return l;
    }

    // Handles the gap operation for this screen.
    private static JPanel gap(int h) {
        JPanel p = Theme.clear(new FlowLayout());
        p.setPreferredSize(new Dimension(10, h));
        return p;
    }
}

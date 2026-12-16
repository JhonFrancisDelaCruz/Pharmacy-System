package util;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.io.File;
import java.io.IOException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 * Shows a Recovery PIN in large type with a "Save PIN as .TXT" button and a required checkbox.
 * Used by the first-time Admin setup and by the Admin password recovery.
 */
public class RecoveryPinPanel extends JPanel {

    private final String pin;
    private final java.util.function.Supplier<String> adminName;
    private final JCheckBox acknowledged;

    // Creates recovery pin panel with the supplied values and prepares its required state.
    public RecoveryPinPanel(String pin, java.util.function.Supplier<String> adminName, String checkboxText) {
        this.pin = pin;
        this.adminName = adminName;
        setOpaque(false);
        setLayout(new BorderLayout(0, 10));

        JLabel number = new JLabel(pin, SwingConstants.CENTER);
        number.setFont(Theme.font(java.awt.Font.BOLD, 40));
        number.setForeground(Theme.GREEN);
        JPanel box = new JPanel(new BorderLayout()) {
            // Draws the custom component using the active theme.
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(232, 245, 238));
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
                g2.setColor(Theme.GREEN);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
                g2.dispose();
            }
        };
        box.setOpaque(false);
        box.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        JLabel caption = new JLabel("YOUR RECOVERY PIN", SwingConstants.CENTER);
        caption.setFont(Theme.font(java.awt.Font.BOLD, 11));
        caption.setForeground(Theme.MUTED);
        box.add(caption, BorderLayout.NORTH);
        box.add(number, BorderLayout.CENTER);
        add(box, BorderLayout.NORTH);

        JLabel warning = new JLabel(UiHelper.wrap("This PIN is the <b>only</b> way to recover the Admin password. "
                + "It is shown now and cannot be viewed again.", 360));
        warning.setForeground(Theme.MUTED);
        JButton save = Theme.secondary(new JButton("Save PIN as .TXT"));
        save.addActionListener(e -> savePin());
        JPanel middle = Theme.clear(new BorderLayout(0, 8));
        middle.add(warning, BorderLayout.NORTH);
        JPanel saveRow = Theme.clear(new FlowLayout(FlowLayout.LEFT, 0, 0));
        saveRow.add(save);
        middle.add(saveRow, BorderLayout.CENTER);
        add(middle, BorderLayout.CENTER);

        acknowledged = new JCheckBox(checkboxText);
        acknowledged.setOpaque(false);
        acknowledged.setFont(Theme.font(java.awt.Font.BOLD, 13));
        add(acknowledged, BorderLayout.SOUTH);
    }

    // Returns the current checkbox value.
    public JCheckBox getCheckbox() {
        return acknowledged;
    }

    // Returns the current pin value.
    public String getPin() {
        return pin;
    }

    // Returns the current maximum size value.
    @Override
    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
    }

    // Saves the supplied values to the configured data store.
    private void savePin() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Save Recovery PIN");
        chooser.setFileFilter(new FileNameExtensionFilter("Text file (*.txt)", "txt"));
        chooser.setSelectedFile(new File("PharmaStock-Admin-Recovery-PIN.txt"));
        Component parent = this;
        if (chooser.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".txt")) {
            file = new File(file.getParentFile(), file.getName() + ".txt");
        }
        if (file.exists() && !UiHelper.confirm(parent, file.getName() + " already exists. Replace it?")) {
            return;
        }
        try {
            RecoveryPin.saveTo(file.toPath(), adminName.get(), pin);
            UiHelper.info(parent, "Saved to:\n" + file.getAbsolutePath()
                    + "\n\nKeep this file private, preferably on a USB drive or printed out.");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(parent, "The file could not be saved:\n" + e.getMessage(),
                    "Could not save", JOptionPane.ERROR_MESSAGE);
        }
    }
}

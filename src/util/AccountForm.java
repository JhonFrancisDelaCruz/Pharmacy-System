package util;

import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

/** Builds the layout used by the sign up and forgot password forms. */
public class AccountForm {

    private AccountForm() {
    }

    public static void build(JPanel panel, String title, String[] labels, JTextField[] inputs, JButton submit) {
        panel.removeAll();
        panel.setLayout(new GridBagLayout());
        panel.setBackground(Theme.SURFACE);
        panel.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 32, 24, 32));
        panel.setPreferredSize(null);

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;

        JLabel heading = new JLabel(title);
        heading.setFont(Theme.font(java.awt.Font.BOLD, 22));
        panel.add(heading, c);
        for (int i = 0; i < inputs.length; i++) {
            c.insets = new Insets(14, 0, 5, 0);
            panel.add(new JLabel(labels[i]), c);
            c.insets = new Insets(0, 0, 0, 0);
            Theme.field(inputs[i], null);
            inputs[i].setPreferredSize(new Dimension(300, 38));
            panel.add((JComponent) inputs[i], c);
        }
        c.insets = new Insets(22, 0, 0, 0);
        Theme.primary(submit);
        panel.add(submit, c);
    }
}

package util;

import java.awt.*;
import java.awt.geom.Area;
import java.awt.geom.RoundRectangle2D;
import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.text.JTextComponent;

/** The look of the whole program: colors, fonts and styled Swing controls. */
public class Theme {

    // mutable so Dark Mode can swap the palette without recreating every control
    public static Color PAGE = new Color(248, 250, 252);
    public static Color SURFACE = Color.WHITE;
    public static Color LINE = new Color(226, 232, 240);
    public static Color TEXT = new Color(30, 41, 59);
    public static Color MUTED = new Color(100, 116, 139);
    public static Color GREEN = new Color(37, 99, 235);
    public static Color EMERALD = new Color(16, 185, 129);
    public static Color SIDEBAR = new Color(30, 41, 59);
    public static Color RED = new Color(190, 40, 40);
    public static Color AMBER = new Color(150, 88, 0);

    private static boolean dark;
    private static Color previousPage = PAGE;
    private static Color previousSurface = SURFACE;
    private static Color previousLine = LINE;
    private static Color previousText = TEXT;
    private static Color previousMuted = MUTED;
    private static Color previousSidebar = SIDEBAR;
    private static boolean windowStylerInstalled;

    // Creates theme with the supplied values and prepares its required state.
    private Theme() {
    }

    // Returns whether the dark theme is currently active.
    public static boolean isDark() {
        return dark;
    }

    /**
     * Switches the global palette and refreshes open windows.
     * Call after AppSettings.setDarkMode so the choice is remembered.
     */
    public static void applyTheme(boolean darkMode) {
        previousPage = PAGE;
        previousSurface = SURFACE;
        previousLine = LINE;
        previousText = TEXT;
        previousMuted = MUTED;
        previousSidebar = SIDEBAR;
        dark = darkMode;
        if (darkMode) {
            PAGE = new Color(18, 20, 23);
            SURFACE = new Color(26, 29, 34);
            LINE = new Color(48, 55, 65);
            TEXT = new Color(248, 250, 252);
            MUTED = new Color(148, 163, 184);
            GREEN = new Color(14, 165, 233);
            SIDEBAR = new Color(26, 29, 34);
            RED = new Color(230, 90, 90);
            AMBER = new Color(230, 170, 60);
        } else {
            PAGE = new Color(248, 250, 252);
            SURFACE = Color.WHITE;
            LINE = new Color(226, 232, 240);
            TEXT = new Color(30, 41, 59);
            MUTED = new Color(100, 116, 139);
            GREEN = new Color(37, 99, 235);
            SIDEBAR = new Color(30, 41, 59);
            RED = new Color(190, 40, 40);
            AMBER = new Color(150, 88, 0);
        }
        install();
        refreshOpenWindows();
    }

    /** Soft selection / hover fills that work in light and dark mode. */

    public static Color selectionFill() {
        return isDark() ? new Color(14, 58, 78) : new Color(219, 234, 254);
    }

    // Returns the hover background color for the active theme.
    public static Color hoverFill() {
        return isDark() ? new Color(36, 44, 54) : new Color(241, 245, 249);
    }

    /** Re-apply UIManager colors and restyle open windows for the current palette. */

    public static void refreshOpenWindows() {
        for (Window w : Window.getWindows()) {
            if (w == null || !w.isDisplayable()) {
                continue;
            }
            restyleTree(w);
            w.invalidate();
            w.validate();
            w.repaint();
        }
    }

    /** Push current Theme colors onto common Swing controls. */

    public static void restyleTree(Component root) {
        if (root == null) {
            return;
        }

        // Text inputs and editable controls.
        if (root instanceof JTextComponent text) {
            text.setBackground(SURFACE);
            text.setForeground(TEXT);
            text.setCaretColor(TEXT);
            if (text instanceof JTextField field) {
                field.setDisabledTextColor(MUTED);
            }
            if (text instanceof JTextArea area) {
                area.setSelectionColor(selectionFill());
                area.setSelectedTextColor(TEXT);
            }
        }

        // Data views.
        if (root instanceof JTable table) {
            table.setBackground(SURFACE);
            table.setForeground(TEXT);
            table.setGridColor(LINE);
            table.setSelectionBackground(selectionFill());
            table.setSelectionForeground(TEXT);
            table.setFillsViewportHeight(true);
            if (table.getTableHeader() != null) {
                table.getTableHeader().setBackground(SURFACE);
                table.getTableHeader().setForeground(MUTED);
                table.getTableHeader().repaint();
            }
        } else if (root instanceof JList<?> list) {
            list.setBackground(SURFACE);
            list.setForeground(TEXT);
            list.setSelectionBackground(selectionFill());
            list.setSelectionForeground(TEXT);
        } else if (root instanceof JComboBox<?> combo) {
            combo(combo);
        } else if (root instanceof JSpinner spinner) {
            spinner.setBackground(SURFACE);
            spinner.setForeground(TEXT);
            if (spinner.getEditor() instanceof JSpinner.DefaultEditor editor) {
                editor.getTextField().setBackground(SURFACE);
                editor.getTextField().setForeground(TEXT);
                editor.getTextField().setCaretColor(TEXT);
            }
        } else if (root instanceof JProgressBar progress) {
            progress.setBackground(LINE);
            progress.setForeground(GREEN);
        }

        // Preserve semantic/status colors (red, amber, green, etc.), but replace
        // text colors that belonged to the previous global palette.
        if (root instanceof JLabel label) {
            Color fg = label.getForeground();
            if (!isSemanticForeground(fg)) {
                if (isPreviousMutedColor(fg) || isMutedNeutral(fg)) {
                    label.setForeground(MUTED);
                } else if (isPreviousTextColor(fg) || hasPoorDarkContrast(fg)
                        || (isPureWhite(fg) && !isInsideSidebar(label))) {
                    label.setForeground(TEXT);
                }
            }
        } else if (root instanceof JCheckBox || root instanceof JRadioButton) {
            AbstractButton button = (AbstractButton) root;
            Color fg = button.getForeground();
            if (!isSemanticForeground(fg) && (isPreviousTextColor(fg)
                    || hasPoorDarkContrast(fg)
                    || (isPureWhite(fg) && !isInsideSidebar(button)))) {
                button.setForeground(TEXT);
            }
            button.setBackground(SURFACE);
            button.setOpaque(false);
        } else if (root instanceof AbstractButton button) {
            installButtonContrastListener(button);
            Object kind = button.getClientProperty("theme.kind");
            if (kind != null) {
                button.repaint();
            } else {
                Color bg = button.getBackground();
                if (isThemeBackground(bg) || isNeutral(bg)) {
                    button.setBackground(SURFACE);
                }
                Color fg = button.getForeground();
                if (!isSemanticForeground(fg) && (isPreviousTextColor(fg)
                        || hasPoorDarkContrast(fg)
                        || (isPureWhite(fg) && !isInsideSidebar(button)))) {
                    button.setForeground(TEXT);
                }
                button.repaint();
            }
        } else if (root instanceof JTree tree) {
            tree.setBackground(SURFACE);
            tree.setForeground(TEXT);
        } else if (root instanceof JEditorPane || root instanceof JTextPane) {
            JTextComponent text = (JTextComponent) root;
            text.setBackground(SURFACE);
            text.setForeground(TEXT);
            text.setCaretColor(TEXT);
        }

        // Update containers by their previous background role, not just by a
        // narrow brightness threshold. This catches panels left dark after a switch.
        if (root instanceof JPanel panel && panel.isOpaque()) {
            if (Boolean.TRUE.equals(panel.getClientProperty("theme.sidebar"))) {
                panel.setBackground(SIDEBAR);
            } else {
                Color bg = panel.getBackground();
                if (isThemeBackground(bg) || isNeutral(bg)) {
                    panel.setBackground(resolvePanelBackground(bg));
                }
            }
        } else if (root instanceof JViewport viewport) {
            Component view = viewport.getView();
            viewport.setBackground(view instanceof JTable ? SURFACE : PAGE);
        } else if (root instanceof JScrollPane scroll) {
            scroll.setBackground(PAGE);
            scroll.getViewport().setBackground(
                    scroll.getViewport().getView() instanceof JTable ? SURFACE : PAGE);
            scroll.getVerticalScrollBar().repaint();
            scroll.getHorizontalScrollBar().repaint();
        } else if (root instanceof JTabbedPane tabs) {
            tabs.setBackground(PAGE);
            tabs.setForeground(TEXT);
        } else if (root instanceof JToolTip tip) {
            tip.setBackground(SURFACE);
            tip.setForeground(TEXT);
        } else if (root instanceof JSeparator separator) {
            separator.setForeground(LINE);
            separator.setBackground(PAGE);
        } else if (root instanceof JComponent component && component.isOpaque()
                && isThemeBackground(component.getBackground())) {
            component.setBackground(resolvePanelBackground(component.getBackground()));
        }

        // Final contrast safety net: custom panels and less-common Swing controls
        // may have a hard-coded black/charcoal foreground instead of the palette.
        // Normalize those colors in dark mode while preserving semantic/status colors
        // and the intentionally styled sidebar.
        if (isDark() && !isInsideSidebar(root)
                && !isSemanticForeground(root.getForeground())
                && hasPoorDarkContrast(root.getForeground())) {
            root.setForeground(TEXT);
        }

        if (root instanceof Container container) {
            for (Component child : container.getComponents()) {
                restyleTree(child);
            }
        }
        if (root instanceof JComponent component) {
            component.repaint();
        }
    }

    // Keep button text readable when the pointer hovers, the button is pressed,
    // or keyboard focus changes. Some Swing look-and-feels reset foreground colors
    // during these state transitions, so reapply the active theme color each time.
    private static void installButtonContrastListener(AbstractButton button) {
        if (Boolean.TRUE.equals(button.getClientProperty("theme.contrastListener"))) {
            return;
        }
        button.putClientProperty("theme.contrastListener", Boolean.TRUE);
        button.getModel().addChangeListener(e -> button.setForeground(buttonTextColor(button)));
        button.setForeground(buttonTextColor(button));
    }

    private static Color buttonTextColor(AbstractButton button) {
        Object kind = button.getClientProperty("theme.kind");
        if ("primary".equals(kind) || "nav".equals(kind)) {
            return Color.WHITE;
        }
        if ("danger".equals(kind)) {
            return RED;
        }
        if ("link".equals(kind)) {
            return GREEN;
        }
        if ("chip".equals(kind)) {
            return TEXT;
        }
        if (button instanceof JCheckBox || button instanceof JRadioButton) {
            return TEXT;
        }
        return isInsideSidebar(button) ? Color.WHITE : TEXT;
    }

    private static boolean isPreviousTextColor(Color color) {
        return color != null && color.equals(previousText);
    }

    private static boolean isPreviousMutedColor(Color color) {
        return color != null && color.equals(previousMuted);
    }

    // A hard-coded charcoal/black foreground becomes unreadable on dark surfaces.
    private static boolean hasPoorDarkContrast(Color color) {
        if (!isDark() || color == null) {
            return false;
        }
        int brightness = (color.getRed() * 299 + color.getGreen() * 587
                + color.getBlue() * 114) / 1000;
        return brightness < 145 && !isSemanticForeground(color);
    }

    private static boolean isMutedNeutral(Color color) {
        if (color == null || !isNeutral(color)) {
            return false;
        }
        int brightness = (color.getRed() + color.getGreen() + color.getBlue()) / 3;
        return brightness >= 70 && brightness < 205;
    }

    // Keep intentional accent/status text while normalizing ordinary text.
    private static boolean isSemanticForeground(Color color) {
        if (color == null) {
            return false;
        }
        if (color.equals(GREEN) || color.equals(EMERALD)
                || color.equals(RED) || color.equals(AMBER)) {
            return true;
        }
        int max = Math.max(color.getRed(), Math.max(color.getGreen(), color.getBlue()));
        int min = Math.min(color.getRed(), Math.min(color.getGreen(), color.getBlue()));
        return max - min > 55 && max > 100;
    }

    private static boolean isMutedColor(Color color) {
        return color != null && (color.equals(previousMuted)
                || (color.getRed() > 70 && color.getRed() < 190
                && Math.abs(color.getRed() - color.getGreen()) < 18
                && Math.abs(color.getGreen() - color.getBlue()) < 18));
    }

    private static boolean isPureWhite(Color color) {
        return color != null && color.getRed() > 245
                && color.getGreen() > 245 && color.getBlue() > 245;
    }

    private static boolean isInsideSidebar(Component component) {
        Component parent = component.getParent();
        while (parent != null) {
            if (parent instanceof JPanel panel
                    && (Boolean.TRUE.equals(panel.getClientProperty("theme.sidebar"))
                    || (panel.isOpaque() && previousSidebar.equals(panel.getBackground())))) {
                return true;
            }
            parent = parent.getParent();
        }
        return false;
    }

    private static boolean isNeutral(Color color) {
        return color != null
                && Math.abs(color.getRed() - color.getGreen()) < 14
                && Math.abs(color.getGreen() - color.getBlue()) < 14;
    }

    private static boolean isThemeBackground(Color color) {
        return color != null && (color.equals(previousPage)
                || color.equals(previousSurface) || color.equals(previousLine)
                || color.equals(previousSidebar));
    }

    private static Color resolvePanelBackground(Color oldBackground) {
        if (oldBackground == null) {
            return PAGE;
        }
        if (oldBackground.equals(previousSidebar)) {
            return SIDEBAR;
        }
        if (oldBackground.equals(previousSurface)) {
            return SURFACE;
        }
        if (oldBackground.equals(previousLine)) {
            return LINE;
        }
        if (oldBackground.equals(previousPage)) {
            return PAGE;
        }
        int brightness = (oldBackground.getRed() + oldBackground.getGreen()
                + oldBackground.getBlue()) / 3;
        return brightness > 225 ? SURFACE : PAGE;
    }

    // Creates a font using the application's standard typeface.
    public static Font font(int style, int size) {
        return new Font("Segoe UI", style, size);
    }

    /** Call once before any window is created. */

    public static void install() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (ReflectiveOperationException | UnsupportedLookAndFeelException e) {
            // keep the default look and feel
        }
        installWindowStyler();
        for (String key : new String[]{"Label", "Button", "TextField", "PasswordField", "ComboBox", "Table",
            "TableHeader", "Spinner", "FormattedTextField", "CheckBox", "List"}) {
            UIManager.put(key + ".font", font(Font.PLAIN, 13));
            UIManager.put(key + ".foreground", TEXT);
        }
        for (String key : new String[]{"Panel", "OptionPane", "CheckBox"}) {
            UIManager.put(key + ".background", SURFACE);
        }
        // a locked drop-down (for example the Admin account name on the login screen) stays readable
        UIManager.put("ComboBox.disabledForeground", MUTED);
        UIManager.put("ComboBox.disabledBackground", SURFACE);
        UIManager.put("OptionPane.messageFont", font(Font.PLAIN, 13));
        UIManager.put("OptionPane.buttonFont", font(Font.BOLD, 12));
        UIManager.put("Button.background", SURFACE);
        UIManager.put("Button.gradient", null);
        UIManager.put("ComboBox.background", SURFACE);
        UIManager.put("TextField.background", SURFACE);
        UIManager.put("CheckBox.icon", new CheckIcon());
        UIManager.put("CheckBox.focus", new Color(0, 0, 0, 0));
        UIManager.put("ToolTip.font", font(Font.PLAIN, 12));
        UIManager.put("ScrollPane.border", BorderFactory.createEmptyBorder());
        UIManager.put("TextField.background", SURFACE);
        UIManager.put("TextField.foreground", TEXT);
        UIManager.put("TextField.caretForeground", TEXT);
        UIManager.put("PasswordField.background", SURFACE);
        UIManager.put("PasswordField.foreground", TEXT);
        UIManager.put("PasswordField.caretForeground", TEXT);
        UIManager.put("TextArea.background", SURFACE);
        UIManager.put("TextArea.foreground", TEXT);
        UIManager.put("Table.background", SURFACE);
        UIManager.put("Table.foreground", TEXT);
        UIManager.put("Table.gridColor", LINE);
        UIManager.put("Table.selectionBackground", selectionFill());
        UIManager.put("Table.selectionForeground", TEXT);
        UIManager.put("TableHeader.background", isDark() ? new Color(24, 30, 38) : SURFACE);
        UIManager.put("TableHeader.foreground", MUTED);
        UIManager.put("List.background", SURFACE);
        UIManager.put("List.foreground", TEXT);
        UIManager.put("List.selectionBackground", selectionFill());
        UIManager.put("Viewport.background", SURFACE);
        UIManager.put("ScrollPane.background", PAGE);
        UIManager.put("TabbedPane.background", PAGE);
        UIManager.put("TabbedPane.foreground", TEXT);
        UIManager.put("OptionPane.background", SURFACE);
        UIManager.put("OptionPane.foreground", TEXT);
        UIManager.put("OptionPane.messageForeground", TEXT);
        UIManager.put("OptionPane.messageFont", font(Font.PLAIN, 13));
        UIManager.put("OptionPane.buttonFont", font(Font.BOLD, 12));
        UIManager.put("OptionPane.buttonBackground", SURFACE);
        UIManager.put("OptionPane.buttonForeground", TEXT);
        UIManager.put("OptionPane.messageAreaBorder", BorderFactory.createEmptyBorder(8, 10, 8, 10));
        UIManager.put("OptionPane.buttonAreaBorder", BorderFactory.createEmptyBorder(10, 8, 4, 8));
        UIManager.put("OptionPane.border", BorderFactory.createLineBorder(LINE));
        UIManager.put("Dialog.background", SURFACE);
        UIManager.put("RootPane.background", SURFACE);
        UIManager.put("Button.font", font(Font.BOLD, 12));
    }

    /** Apply the active palette to every modal and modeless dialog when it opens. */
    private static void installWindowStyler() {
        if (windowStylerInstalled) return;
        windowStylerInstalled = true;
        Toolkit.getDefaultToolkit().addAWTEventListener(event -> {
            if (event instanceof java.awt.event.WindowEvent windowEvent
                    && windowEvent.getID() == java.awt.event.WindowEvent.WINDOW_OPENED) {
                Window window = windowEvent.getWindow();
                SwingUtilities.invokeLater(() -> {
                    if (window instanceof JDialog dialog) {
                        dialog.getContentPane().setBackground(SURFACE);
                        dialog.getRootPane().setBackground(SURFACE);
                    }
                    restyleTree(window);
                    window.invalidate();
                    window.validate();
                    window.repaint();
                });
            }
        }, java.awt.AWTEvent.WINDOW_EVENT_MASK);
    }

    /** A rounded check box that matches the rest of the theme. */
    private static class CheckIcon implements Icon {

        @Override

        // Draws the checkbox icon according to its selected and enabled states.
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = smooth(g);
            boolean on = c instanceof AbstractButton b && b.isSelected();
            boolean enabled = c.isEnabled();
            g2.setColor(on ? (enabled ? EMERALD : LINE) : SURFACE);
            g2.fillRoundRect(x, y, 15, 15, 5, 5);
            g2.setColor(on ? (enabled ? EMERALD : LINE) : new Color(170, 180, 190));
            g2.drawRoundRect(x, y, 15, 15, 5, 5);
            if (on) {
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawPolyline(new int[]{x + 4, x + 7, x + 12}, new int[]{y + 8, y + 11, y + 5}, 3);
            }
            g2.dispose();
        }

        @Override

        // Returns the checkbox icon's drawing width.
        public int getIconWidth() {
            return 17;
        }

        @Override

        // Returns the checkbox icon's drawing height.
        public int getIconHeight() {
            return 17;
        }
    }

    // ---------- buttons ----------

    public static JButton primary(JButton b) {
        return style(b, "primary");
    }

    // Styles a button as a secondary action.
    public static JButton secondary(JButton b) {
        return style(b, "secondary");
    }

    // Styles a button as a destructive action.
    public static JButton danger(JButton b) {
        return style(b, "danger");
    }

    /**
     * Kind is read again on every paint so Dark Mode color swaps take effect
     * without recreating the button.
     */
    private static JButton style(JButton b, String kind) {
        b.putClientProperty("theme.kind", kind);
        b.setUI(new BasicButtonUI() {
            @Override

            // Draws the component using its current state and theme colors.
            public void paint(Graphics g, JComponent c) {
                String k = String.valueOf(c.getClientProperty("theme.kind"));
                Color fill;
                Color edge;
                Color text;
                if ("primary".equals(k)) {
                    fill = GREEN;
                    edge = GREEN;
                    text = Color.WHITE;
                } else if ("danger".equals(k)) {
                    fill = SURFACE;
                    edge = isDark() ? new Color(120, 50, 50) : new Color(240, 190, 190);
                    text = RED;
                } else {
                    fill = SURFACE;
                    edge = LINE;
                    text = TEXT;
                }
                ((AbstractButton) c).setForeground(text);
                Graphics2D g2 = smooth(g);
                boolean hover = ((AbstractButton) c).getModel().isRollover();
                g2.setColor(hover ? shade(fill) : fill);
                g2.fillRoundRect(0, 0, c.getWidth() - 1, c.getHeight() - 1, 10, 10);
                g2.setColor(hover ? shade(edge) : edge);
                g2.drawRoundRect(0, 0, c.getWidth() - 1, c.getHeight() - 1, 10, 10);
                g2.dispose();
                super.paint(g, c);
            }
        });
        flat(b);
        b.setFont(font(Font.BOLD, 13));
        b.setBorder(new EmptyBorder(9, 16, 9, 16));
        return b;
    }

    /** A button that looks like a text link. */

    public static JButton link(JButton b) {
        b.putClientProperty("theme.kind", "link");
        b.setUI(new BasicButtonUI() {
            @Override

            // Draws the component using its current state and theme colors.
            public void paint(Graphics g, JComponent c) {
                c.setForeground(GREEN);
                super.paint(g, c);
            }
        });
        flat(b);
        b.setForeground(GREEN);
        b.setFont(font(Font.BOLD, 12));
        b.setBorder(new EmptyBorder(4, 4, 4, 4));
        return b;
    }

    /**
     * A sidebar menu button. Set the client property "selected" to highlight it.
     * The button text is also the name of its icon (see {@link Icons}), unless the
     * client property "icon" says otherwise.
     */
    public static JButton nav(JButton b) {
        b.putClientProperty("theme.kind", "nav");
        b.setUI(new BasicButtonUI() {
            @Override

            // Draws the component using its current state and theme colors.
            public void paint(Graphics g, JComponent c) {
                boolean themeToggle = Boolean.TRUE.equals(c.getClientProperty("theme.toggle"));
                boolean selected = Boolean.TRUE.equals(c.getClientProperty("selected"));
                boolean hover = ((AbstractButton) c).getModel().isRollover();
                Graphics2D g2 = smooth(g);
                if (!themeToggle && (selected || hover)) {
                    g2.setColor(selected ? GREEN : new Color(255, 255, 255, 22));
                    g2.fillRoundRect(0, 0, c.getWidth(), c.getHeight(), 8, 8);
                }
                String icon = c.getClientProperty("icon") instanceof String name ? name
                        : ((AbstractButton) c).getText();
                int iconY = (c.getHeight() - Icons.SIZE) / 2;
                Color iconColor = selected ? Color.WHITE : new Color(255, 255, 255, 185);
                int iconX = 11;
                if (themeToggle) {
                    // The appearance control is icon-only, with no surrounding tile or button fill.
                    iconColor = new Color(110, 231, 183);
                    iconX = (c.getWidth() - Icons.SIZE) / 2;
                }
                Icons.paint(g2, icon, iconX, iconY, iconColor);
                g2.dispose();
                super.paint(g, c);
            }
        });
        flat(b);
        b.setForeground(Color.WHITE);
        b.setFont(font(Font.BOLD, 12));
        b.setHorizontalAlignment(SwingConstants.LEFT);
        boolean themeToggle = Boolean.TRUE.equals(b.getClientProperty("theme.toggle"));
        b.setBorder(themeToggle ? new EmptyBorder(4, 4, 4, 4) : new EmptyBorder(6, 34, 6, 8));
        b.setPreferredSize(themeToggle ? new Dimension(32, 32) : new Dimension(0, 32));
        return b;
    }

    /** A toggle button drawn as a selectable chip or card (used for bundle cards). */

    public static void chip(AbstractButton b) {
        b.putClientProperty("theme.kind", "chip");
        b.setUI(new BasicToggleButtonUI() {
            @Override

            // Draws the component using its current state and theme colors.
            public void paint(Graphics g, JComponent c) {
                boolean on = ((AbstractButton) c).isSelected();
                boolean hover = ((AbstractButton) c).getModel().isRollover();
                Graphics2D g2 = smooth(g);
                g2.setColor(on ? selectionFill() : hover ? hoverFill() : SURFACE);
                g2.fillRoundRect(0, 0, c.getWidth() - 1, c.getHeight() - 1, 10, 10);
                g2.setColor(on ? GREEN : LINE);
                g2.drawRoundRect(0, 0, c.getWidth() - 1, c.getHeight() - 1, 10, 10);
                g2.dispose();
                c.setForeground(TEXT);
                super.paint(g, c);
            }
        });
        b.setOpaque(false);
        b.setContentAreaFilled(false);
        b.setFocusPainted(false);
        b.setRolloverEnabled(true);
        b.setForeground(TEXT);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(new EmptyBorder(6, 12, 6, 12));
    }

    // Removes the default button background and focus decoration.
    private static void flat(JButton b) {
        b.setOpaque(false);
        b.setContentAreaFilled(false);
        b.setFocusPainted(false);
        b.setRolloverEnabled(true);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    // ---------- inputs ----------

    /** Rounded outline with an optional gray hint shown while the box is empty. */
    private static class RoundBorder extends AbstractBorder {

        private final String hint;
        private final boolean clearable;

        // Creates round border with the supplied values and prepares its required state.
        RoundBorder(String hint) {
            this(hint, false);
        }

        // Creates round border with the supplied values and prepares its required state.
        RoundBorder(String hint, boolean clearable) {
            this.hint = hint;
            this.clearable = clearable;
        }

        @Override

        // Draws the rounded border and optional field hint.
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = smooth(g);
            Shape round = new RoundRectangle2D.Float(x + .5f, y + .5f, w - 1, h - 1, 10, 10);
            Area corners = new Area(new Rectangle(x, y, w, h));
            corners.subtract(new Area(round));
            g2.setColor(background(c.getParent()));
            g2.fill(corners);
            g2.setColor(c.isFocusOwner() ? GREEN : LINE);
            g2.draw(round);
            if (c instanceof JTextField field && hint != null && field.getText().isEmpty()) {
                g2.setColor(MUTED);
                g2.setFont(field.getFont());
                g2.drawString(hint, x + 12, y + (h + g2.getFontMetrics().getAscent()) / 2 - 2);
            }
            if (clearable && c instanceof JTextField field && !field.getText().isEmpty()) {
                // a small round "x" button on the right that empties the box
                int cx = x + w - 20;
                int cy = y + h / 2;
                g2.setColor(new Color(200, 207, 214));
                g2.fillOval(cx - 8, cy - 8, 16, 16);
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(cx - 3, cy - 3, cx + 3, cy + 3);
                g2.drawLine(cx - 3, cy + 3, cx + 3, cy - 3);
            }
            g2.dispose();
        }

        @Override

        // Returns the space required around the custom border.
        public Insets getBorderInsets(Component c, Insets i) {
            i.set(8, 12, 8, clearable ? 32 : 12);
            return i;
        }

        @Override

        // Returns the space required around the custom border.
        public Insets getBorderInsets(Component c) {
            return new Insets(8, 12, 8, clearable ? 32 : 12);
        }
    }

    // Handles the field operation for this utility.
    public static void field(JTextField f, String hint) {
        f.setBorder(new RoundBorder(hint));
        f.setBackground(SURFACE);
        f.setForeground(TEXT);
        f.setCaretColor(TEXT);
        f.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override

            // Handles the focus gained operation for this utility.
            public void focusGained(java.awt.event.FocusEvent e) {
                f.setBackground(SURFACE);
                f.setForeground(TEXT);
                f.setCaretColor(TEXT);
                f.repaint();
            }
            @Override

            // Handles the focus lost operation for this utility.
            public void focusLost(java.awt.event.FocusEvent e) {
                f.setBackground(SURFACE);
                f.setForeground(TEXT);
                f.repaint();
            }
        });
    }

    /** A small down-arrow button that has no border of its own. */

    private static JButton chevron(int direction) {
        JButton arrow = new JButton() {
            @Override

            // Draws the custom component using the active theme.
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = smooth(g);
                int cx = getWidth() / 2;
                int cy = getHeight() / 2;
                int d = direction == SwingConstants.NORTH ? -1 : 1;
                g2.setColor(getModel().isRollover() ? TEXT : MUTED);
                g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawPolyline(new int[]{cx - 3, cx, cx + 3}, new int[]{cy - d * 1, cy + d * 2, cy - d * 1}, 3);
                g2.dispose();
            }
        };
        arrow.setOpaque(false);
        arrow.setContentAreaFilled(false);
        arrow.setBorder(new EmptyBorder(0, 0, 0, 0));
        arrow.setFocusable(false);
        arrow.setRolloverEnabled(true);
        arrow.setPreferredSize(new Dimension(26, 10));
        return arrow;
    }

    /**
     * A search box that works while you type: no Search button is needed. It waits a moment
     * after the last key, then runs onChange. Esc or the round x empties it.
     */
    public static void search(JTextField f, String hint, Runnable onChange) {
        field(f, hint);
        f.setBorder(new RoundBorder(hint, true));
        javax.swing.Timer delay = new javax.swing.Timer(150, e -> onChange.run());
        delay.setRepeats(false);
        f.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override

            // Handles the insert update operation for this utility.
            public void insertUpdate(javax.swing.event.DocumentEvent e) { change(); }
            @Override

            // Removes the selected record while enforcing the applicable rules.
            public void removeUpdate(javax.swing.event.DocumentEvent e) { change(); }
            @Override

            // Handles the changed update operation for this utility.
            public void changedUpdate(javax.swing.event.DocumentEvent e) { change(); }

            // Handles the change operation for this utility.
            private void change() {
                f.repaint();
                delay.restart();
            }
        });
        f.getInputMap().put(KeyStroke.getKeyStroke("ESCAPE"), "clearSearch");
        f.getActionMap().put("clearSearch", new AbstractAction() {
            @Override

            // Handles the action performed operation for this utility.
            public void actionPerformed(java.awt.event.ActionEvent e) {
                f.setText("");
            }
        });
        f.addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
            @Override

            // Handles the mouse moved operation for this utility.
            public void mouseMoved(java.awt.event.MouseEvent e) {
                boolean overX = !f.getText().isEmpty() && e.getX() > f.getWidth() - 30;
                f.setCursor(Cursor.getPredefinedCursor(overX ? Cursor.HAND_CURSOR : Cursor.TEXT_CURSOR));
            }
        });
        f.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override

            // Handles the mouse pressed operation for this utility.
            public void mousePressed(java.awt.event.MouseEvent e) {
                if (!f.getText().isEmpty() && e.getX() > f.getWidth() - 30) {
                    f.setText("");
                    f.requestFocusInWindow();
                    e.consume();
                }
            }
        });
    }

    /** Splits what was typed into lower-case words. */

    public static String[] words(String typed) {
        String trimmed = typed == null ? "" : typed.trim().toLowerCase();
        return trimmed.isEmpty() ? new String[0] : trimmed.split("\\s+");
    }

    /** True when every typed word appears somewhere in the text (any order). */

    public static boolean matchesAll(String text, String typed) {
        String low = text.toLowerCase();
        for (String word : words(typed)) {
            if (!low.contains(word)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Power search for a table: type several words and only rows that contain all of them
     * in any column are shown, for example "pain a2" or "antibiotic 9.50".
     */
    public static void searchTable(JTextField f, String hint, JTable table) {
        search(f, hint, () -> {
            if (table.getRowSorter() instanceof javax.swing.table.TableRowSorter<?> sorter) {
                String typed = f.getText();
                sorter.setRowFilter(words(typed).length == 0 ? null : new RowFilter<Object, Object>() {
                    @Override

                    // Handles the include operation for this utility.
                    public boolean include(Entry<?, ?> row) {
                        StringBuilder all = new StringBuilder();
                        for (int i = 0; i < row.getValueCount(); i++) {
                            all.append(row.getStringValue(i)).append(' ');
                        }
                        return matchesAll(all.toString(), typed);
                    }
                });
            }
        });
    }

    // Handles the combo operation for this utility.
    public static void combo(JComboBox<?> box) {
        if (box == null) {
            return;
        }
        box.setUI(new BasicComboBoxUI() {
            @Override
            protected JButton createArrowButton() {
                JButton arrow = chevron(SwingConstants.SOUTH);
                arrow.setPreferredSize(new Dimension(28, 10));
                arrow.setOpaque(false);
                arrow.setContentAreaFilled(false);
                return arrow;
            }

            @Override
            public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
                Graphics2D g2 = smooth(g);
                g2.setColor(SURFACE);
                g2.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
                g2.dispose();
            }
        });
        box.setOpaque(true);
        box.setBackground(SURFACE);
        box.setForeground(TEXT);
        box.setFont(font(Font.PLAIN, 13));
        box.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean selected, boolean focus) {
                super.getListCellRendererComponent(list, value, index, selected, false);
                setOpaque(true);
                setBorder(new EmptyBorder(5, 8, 5, 8));
                setForeground(TEXT);
                setBackground(selected && index >= 0
                        ? (isDark() ? new Color(36, 44, 54) : new Color(219, 234, 254))
                        : SURFACE);
                return this;
            }
        });
        box.setBorder(BorderFactory.createCompoundBorder(
                new RoundBorder(null), new EmptyBorder(-6, -6, -6, -4)));
        box.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        if (box.isEditable() && box.getEditor().getEditorComponent() instanceof JTextComponent editor) {
            editor.setBackground(SURFACE);
            editor.setForeground(TEXT);
            editor.setCaretColor(TEXT);
        }
        box.repaint();
    }

    // Handles the spinner operation for this utility.
    public static void spinner(JSpinner spinner) {
        spinner.setUI(new BasicSpinnerUI() {
            @Override

            // Handles the create next button operation for this utility.
            protected Component createNextButton() {
                JButton b = chevron(SwingConstants.NORTH);
                b.setName("Spinner.nextButton");
                installNextButtonListeners(b);
                return b;
            }

            @Override

            // Handles the create previous button operation for this utility.
            protected Component createPreviousButton() {
                JButton b = chevron(SwingConstants.SOUTH);
                b.setName("Spinner.previousButton");
                installPreviousButtonListeners(b);
                return b;
            }
        });
        spinner.setBorder(new RoundBorder(null));
        spinner.setBackground(SURFACE);
        if (spinner.getEditor() instanceof JSpinner.DefaultEditor editor) {
            editor.setBackground(SURFACE);
            editor.getTextField().setBorder(new EmptyBorder(0, 4, 0, 4));
            editor.getTextField().setBackground(SURFACE);
            editor.getTextField().setHorizontalAlignment(SwingConstants.CENTER);
        }
    }

    /** A text area with the same rounded outline as the text fields. */

    public static void area(JTextArea area, JScrollPane scroll) {
        area.setFont(font(Font.PLAIN, 13));
        area.setForeground(TEXT);
        area.setBorder(new EmptyBorder(6, 8, 6, 8));
        scroll.setBorder(new RoundBorder(null));
        scroll.setBackground(SURFACE);
        scroll.getViewport().setBackground(SURFACE);
    }

    /** A plain list inside a scroll pane, styled like the tables. */

    public static void list(JList<?> list, JScrollPane scroll) {
        list.setFont(font(Font.PLAIN, 13));
        list.setForeground(TEXT);
        list.setBackground(SURFACE);
        list.setSelectionBackground(selectionFill());
        list.setSelectionForeground(TEXT);
        list.setFixedCellHeight(28);
        list.setBorder(new EmptyBorder(2, 6, 2, 6));
        scroll.setBorder(new RoundBorder(null));
        scroll.setBackground(SURFACE);
        scroll.getViewport().setBackground(SURFACE);
    }

    // ---------- layout ----------

    /** A white rounded box. */

    public static JPanel card(LayoutManager layout) {
        JPanel card = new JPanel(layout) {
            @Override

            // Draws the custom component using the active theme.
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = smooth(g);
                g2.setColor(SURFACE);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
                g2.setColor(LINE);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(14, 18, 14, 18));
        return card;
    }

    // Creates a transparent panel with the requested layout.
    public static JPanel clear(LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setOpaque(false);
        return panel;
    }

    /** Standard page: heading at the top, content under it, optional footer. */

    public static void page(JPanel root, JLabel title, String subtitle, JComponent actions,
            JComponent body, JComponent footer) {
        root.removeAll();
        root.setLayout(new BorderLayout(0, 14));
        root.setBackground(PAGE);
        root.setBorder(new EmptyBorder(20, 24, 18, 24));
        root.setPreferredSize(new Dimension(860, 600));

        JPanel heading = clear(new GridLayout(0, 1, 0, 2));
        title.setFont(font(Font.BOLD, 22));
        title.setForeground(TEXT);
        JLabel under = new JLabel(subtitle);
        under.setForeground(MUTED);
        heading.add(title);
        heading.add(under);

        JPanel header = clear(new BorderLayout());
        header.add(heading, BorderLayout.WEST);
        if (actions != null) {
            JPanel holder = clear(new GridBagLayout());
            holder.add(actions);
            header.add(holder, BorderLayout.EAST);
        }
        root.add(header, BorderLayout.NORTH);
        root.add(body, BorderLayout.CENTER);
        if (footer != null) {
            root.add(footer, BorderLayout.SOUTH);
        }
    }

    /** Puts a table inside a card with a clean modern style. */

    public static JPanel table(JTable table, JScrollPane scroll) {
        table.setRowHeight(34);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(LINE);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionBackground(selectionFill());
        table.setSelectionForeground(TEXT);
        table.setFillsViewportHeight(true);
        table.setBackground(SURFACE);

        DefaultTableCellRenderer cells = new DefaultTableCellRenderer() {
            @Override

            // Returns the current table cell renderer component value.
            public Component getTableCellRendererComponent(JTable t, Object value, boolean selected,
                    boolean focus, int row, int column) {
                super.getTableCellRendererComponent(t, value, selected, false, row, column);
                String text = String.valueOf(value);
                boolean red = text.equals("Expired") || text.equals("Conflict") || text.equals("Out of stock");
                boolean status = red || text.equals("Near expiry") || text.equals("Low stock") || text.equals("Slow-moving");
                setForeground(!status ? TEXT : red ? RED : AMBER);
                setFont(font(status ? Font.BOLD : Font.PLAIN, 13));
                setBorder(new EmptyBorder(0, 10, 0, 10));
                Object flag = t.getClientProperty("flagRows");
                if (!selected && flag instanceof java.util.function.IntPredicate test
                        && test.test(t.convertRowIndexToModel(row))) {
                    setBackground(isDark() ? new Color(70, 32, 32) : new Color(253, 236, 234));
                } else if (!selected) {
                    setBackground(SURFACE);
                } else {
                    setBackground(selectionFill());
                    setForeground(TEXT);
                }
                return this;
            }
        };
        table.setDefaultRenderer(Object.class, cells);

        table.getTableHeader().setPreferredSize(new Dimension(0, 34));
        table.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override

            // Returns the current table cell renderer component value.
            public Component getTableCellRendererComponent(JTable t, Object value, boolean selected,
                    boolean focus, int row, int column) {
                super.getTableCellRendererComponent(t, value, false, false, row, column);
                setBackground(SURFACE);
                setForeground(MUTED);
                setFont(font(Font.BOLD, 12));
                setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 2, 0, LINE), new EmptyBorder(0, 10, 0, 10)));
                return this;
            }
        });

        scroll(scroll);

        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        fitColumns(table);
        table.addPropertyChangeListener("model", e -> {
            ((javax.swing.table.TableModel) e.getNewValue()).addTableModelListener(x -> fitColumns(table));
            fitColumns(table);
        });
        table.getModel().addTableModelListener(x -> fitColumns(table));

        JPanel card = card(new BorderLayout());
        card.setBorder(new EmptyBorder(6, 6, 6, 6));
        card.add(scroll);
        return card;
    }

    /**
     * Gives each column at least the width its header and cells need, so text is not cut
     * off with "...". The leftover space is shared in proportion by the table itself.
     */
    private static void fitColumns(JTable table) {
        // many rows are often added one by one, so measure only once afterwards
        if (Boolean.TRUE.equals(table.getClientProperty("fitPending"))) {
            return;
        }
        table.putClientProperty("fitPending", true);
        SwingUtilities.invokeLater(() -> {
            table.putClientProperty("fitPending", false);
            measureColumns(table);
        });
    }

    // Measures table headers and cell contents to set suitable column widths.
    private static void measureColumns(JTable table) {
        javax.swing.table.TableColumnModel columns = table.getColumnModel();
        int rows = Math.min(table.getRowCount(), 60);
        for (int c = 0; c < columns.getColumnCount(); c++) {
            javax.swing.table.TableColumn column = columns.getColumn(c);
            Component header = table.getTableHeader().getDefaultRenderer().getTableCellRendererComponent(
                    table, column.getHeaderValue(), false, false, -1, c);
            int width = header.getPreferredSize().width;
            for (int r = 0; r < rows; r++) {
                Component cell = table.prepareRenderer(table.getCellRenderer(r, c), r, c);
                width = Math.max(width, cell.getPreferredSize().width);
            }
            width += 4;
            column.setMinWidth(Math.min(width, 170));
            column.setPreferredWidth(width);
        }
    }

    /** Slim, rounded scroll bars (up/down and left/right) with no border around the pane. */

    public static void scroll(JScrollPane scroll) {
        scroll.setBorder(new EmptyBorder(0, 0, 0, 0));
        scroll.getViewport().setBackground(scroll.getViewport().getView() instanceof JTable ? SURFACE : PAGE);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        scroll.getHorizontalScrollBar().setUnitIncrement(18);
        for (JScrollBar bar : new JScrollBar[]{scroll.getVerticalScrollBar(), scroll.getHorizontalScrollBar()}) {
            bar.setPreferredSize(bar.getOrientation() == JScrollBar.VERTICAL ? new Dimension(10, 0) : new Dimension(0, 10));
            bar.setOpaque(false);
            bar.setUI(new BasicScrollBarUI() {
                @Override

                // Configures the required controls and prepares the screen.
                protected void configureScrollBarColors() {
                    thumbColor = new Color(200, 207, 214);
                    trackColor = new Color(0, 0, 0, 0);
                }
                @Override

                // Handles the create decrease button operation for this utility.
                protected JButton createDecreaseButton(int o) { return none(); }
                @Override

                // Handles the create increase button operation for this utility.
                protected JButton createIncreaseButton(int o) { return none(); }
                @Override

                // Handles the paint track operation for this utility.
                protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
                    // transparent track
                }
                @Override

                // Handles the paint thumb operation for this utility.
                protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
                    Graphics2D g2 = smooth(g);
                    g2.setColor(isDark() ? new Color(75, 85, 99) : new Color(200, 207, 214));
                    g2.fillRoundRect(r.x + 2, r.y + 2, r.width - 4, r.height - 4, 6, 6);
                    g2.dispose();
                }

                // Creates an empty button to hide a scrollbar arrow.
                private JButton none() {
                    JButton b = new JButton();
                    b.setPreferredSize(new Dimension(0, 0));
                    return b;
                }
            });
        }
    }

    /** A summary box: small title with a large number. */

    public static JPanel stat(JLabel title, JLabel value, Color color) {
        title.setFont(font(Font.BOLD, 12));
        title.setForeground(MUTED);
        value.setFont(font(Font.BOLD, 26));
        value.setForeground(color);
        JPanel card = card(null);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(12, 16, 12, 16));
        title.setAlignmentX(0f);
        value.setAlignmentX(0f);
        card.add(title);
        card.add(Box.createVerticalStrut(2));
        card.add(value);
        return card;
    }

    // Creates a graphics context with antialiasing enabled.
    private static Graphics2D smooth(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        return g2;
    }

    // Returns a slightly darker version of the supplied color.
    private static Color shade(Color c) {
        return new Color((int) (c.getRed() * .93), (int) (c.getGreen() * .93), (int) (c.getBlue() * .93));
    }

    // Finds the opaque background behind the supplied component.
    private static Color background(Component c) {
        // find the color behind a control, skipping see-through panels
        while (c != null && !c.isOpaque()) {
            if (c.getParent() != null && c instanceof JPanel p && p.getClass().isAnonymousClass()) {
                return SURFACE; // a card
            }
            c = c.getParent();
        }
        return c == null ? PAGE : c.getBackground();
    }
}

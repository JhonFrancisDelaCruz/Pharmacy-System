package util;

import java.awt.*;
import java.awt.geom.Area;
import java.awt.geom.RoundRectangle2D;
import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.*;
import javax.swing.table.DefaultTableCellRenderer;

/** The look of the whole program: colors, fonts and styled Swing controls. */
public class Theme {

    // mutable so Dark Mode can swap the palette without recreating every control
    public static Color PAGE = new Color(244, 246, 248);
    public static Color SURFACE = Color.WHITE;
    public static Color LINE = new Color(223, 228, 233);
    public static Color TEXT = new Color(28, 37, 46);
    public static Color MUTED = new Color(98, 110, 123);
    public static Color GREEN = new Color(184, 107, 69);
    public static Color SIDEBAR = new Color(58, 43, 37);
    public static Color RED = new Color(190, 40, 40);
    public static Color AMBER = new Color(150, 88, 0);

    private static boolean dark;

    private Theme() {
    }

    // Checks is dark and returns whether the condition is satisfied.
    public static boolean isDark() {
        return dark;
    }

    /**
     * Switches the global palette and refreshes open windows.
     * Call after AppSettings.setDarkMode so the choice is remembered.
     */
    public static void applyTheme(boolean darkMode) {
        dark = darkMode;
        if (darkMode) {
            PAGE = new Color(18, 22, 28);
            SURFACE = new Color(28, 34, 42);
            LINE = new Color(48, 56, 68);
            TEXT = new Color(232, 236, 241);
            MUTED = new Color(150, 160, 175);
            GREEN = new Color(224, 158, 119);
            SIDEBAR = new Color(35, 28, 25);
            RED = new Color(230, 90, 90);
            AMBER = new Color(230, 170, 60);
        } else {
            PAGE = new Color(244, 246, 248);
            SURFACE = Color.WHITE;
            LINE = new Color(223, 228, 233);
            TEXT = new Color(28, 37, 46);
            MUTED = new Color(98, 110, 123);
            GREEN = new Color(184, 107, 69);
            SIDEBAR = new Color(58, 43, 37);
            RED = new Color(190, 40, 40);
            AMBER = new Color(150, 88, 0);
        }
        install();
        refreshOpenWindows();
    }

    /** Soft selection / hover fills that work in light and dark mode. */
    // Performs selection fill as part of this class's responsibility.
    public static Color selectionFill() {
        return isDark() ? new Color(83, 55, 43) : new Color(247, 231, 220);
    }

    // Performs hover fill as part of this class's responsibility.
    public static Color hoverFill() {
        return isDark() ? new Color(36, 44, 54) : new Color(246, 248, 249);
    }

    /** Re-apply UIManager colors and restyle open windows for the current palette. */
    // Updates open windows so the latest state is displayed.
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
    // Performs restyle tree as part of this class's responsibility.
    public static void restyleTree(Component root) {
        if (root == null) {
            return;
        }
        if (root instanceof JTextField f) {
            f.setBackground(SURFACE);
            f.setForeground(TEXT);
            f.setCaretColor(TEXT);
            f.setDisabledTextColor(MUTED);
        } else if (root instanceof JTextArea a) {
            a.setBackground(SURFACE);
            a.setForeground(TEXT);
            a.setCaretColor(TEXT);
        } else if (root instanceof JTable t) {
            t.setBackground(SURFACE);
            t.setForeground(TEXT);
            t.setGridColor(LINE);
            t.setSelectionBackground(selectionFill());
            t.setSelectionForeground(TEXT);
            if (t.getTableHeader() != null) {
                t.getTableHeader().setBackground(isDark() ? new Color(24, 30, 38) : SURFACE);
                t.getTableHeader().setForeground(MUTED);
            }
        } else if (root instanceof JList<?> list) {
            list.setBackground(SURFACE);
            list.setForeground(TEXT);
            list.setSelectionBackground(selectionFill());
            list.setSelectionForeground(TEXT);
        } else if (root instanceof JCheckBox cb) {
            cb.setForeground(TEXT);
            cb.setBackground(SURFACE);
        } else if (root instanceof JLabel lab) {
            // only refresh labels that look like body/muted text, not pure white sidebar labels
            Color fg = lab.getForeground();
            if (fg != null && fg.getRed() < 250) {
                // keep intentionally white labels (sidebar); update dark/light body text
                if (fg.equals(TEXT) || fg.equals(MUTED)
                        || (fg.getRed() < 50 && fg.getGreen() < 50 && fg.getBlue() < 50)
                        || (fg.getRed() > 200 && fg.getGreen() > 200 && fg.getBlue() > 200 && fg.getRed() < 250)) {
                    lab.setForeground(TEXT);
                }
            }
        } else if (root instanceof JPanel p && p.isOpaque()) {
            // Sidebar and other panels marked as theme.sidebar keep the sidebar palette
            if (Boolean.TRUE.equals(p.getClientProperty("theme.sidebar"))) {
                p.setBackground(SIDEBAR);
            } else {
                Color bg = p.getBackground();
                if (bg != null) {
                    // page-like grays / dark pages — avoid overwriting intentional dark greens
                    int sum = bg.getRed() + bg.getGreen() + bg.getBlue();
                    boolean looksLikeSidebar = bg.getBlue() > bg.getRed() + 10
                            && bg.getBlue() > bg.getGreen() - 5 && sum < 180;
                    if (looksLikeSidebar) {
                        p.setBackground(SIDEBAR);
                    } else if (sum > 650 || sum < 120) {
                        p.setBackground(PAGE);
                    } else if (sum > 500 || (sum > 80 && sum < 200)) {
                        p.setBackground(SURFACE);
                    }
                }
            }
        } else if (root instanceof JScrollPane sp) {
            sp.getViewport().setBackground(SURFACE);
        } else if (root instanceof JTabbedPane tabs) {
            tabs.setBackground(PAGE);
            tabs.setForeground(TEXT);
        } else if (root instanceof AbstractButton btn) {
            Object kind = btn.getClientProperty("theme.kind");
            if (kind != null) {
                // primary/secondary/danger repaint from live colors
                btn.repaint();
            }
        }
        if (root instanceof Container cont) {
            for (Component child : cont.getComponents()) {
                restyleTree(child);
            }
        }
    }

    // Performs font as part of this class's responsibility.
    public static Font font(int style, int size) {
        return new Font("Segoe UI", style, size);
    }

    /** Call once before any window is created. */
    // Performs install as part of this class's responsibility.
    public static void install() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (ReflectiveOperationException | UnsupportedLookAndFeelException e) {
            // keep the default look and feel
        }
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
        UIManager.put("OptionPane.messageForeground", TEXT);
    }

    /** A rounded check box that matches the rest of the theme. */
    private static class CheckIcon implements Icon {

        @Override
        // Performs paint icon as part of this class's responsibility.
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = smooth(g);
            boolean on = c instanceof AbstractButton b && b.isSelected();
            boolean enabled = c.isEnabled();
            g2.setColor(on ? (enabled ? GREEN : LINE) : SURFACE);
            g2.fillRoundRect(x, y, 15, 15, 5, 5);
            g2.setColor(on ? (enabled ? GREEN : LINE) : new Color(170, 180, 190));
            g2.drawRoundRect(x, y, 15, 15, 5, 5);
            if (on) {
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawPolyline(new int[]{x + 4, x + 7, x + 12}, new int[]{y + 8, y + 11, y + 5}, 3);
            }
            g2.dispose();
        }

        @Override
        // Retrieves icon width for the current operation.
        public int getIconWidth() {
            return 17;
        }

        @Override
        // Retrieves icon height for the current operation.
        public int getIconHeight() {
            return 17;
        }
    }

    // ---------- buttons ----------

    public static JButton primary(JButton b) {
        return style(b, "primary");
    }

    // Performs secondary as part of this class's responsibility.
    public static JButton secondary(JButton b) {
        return style(b, "secondary");
    }

    // Performs danger as part of this class's responsibility.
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
            // Performs paint as part of this class's responsibility.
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
    // Performs link as part of this class's responsibility.
    public static JButton link(JButton b) {
        b.setUI(new BasicButtonUI() {
            @Override
            // Performs paint as part of this class's responsibility.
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
        b.setUI(new BasicButtonUI() {
            @Override
            // Performs paint as part of this class's responsibility.
            public void paint(Graphics g, JComponent c) {
                boolean selected = Boolean.TRUE.equals(c.getClientProperty("selected"));
                boolean hover = ((AbstractButton) c).getModel().isRollover();
                Graphics2D g2 = smooth(g);
                if (selected || hover) {
                    g2.setColor(selected ? GREEN : new Color(255, 255, 255, 22));
                    g2.fillRoundRect(0, 0, c.getWidth(), c.getHeight(), 8, 8);
                }
                String icon = c.getClientProperty("icon") instanceof String name ? name
                        : ((AbstractButton) c).getText();
                Icons.paint(g2, icon, 10, (c.getHeight() - Icons.SIZE) / 2,
                        selected ? Color.WHITE : new Color(255, 255, 255, 185));
                g2.dispose();
                super.paint(g, c);
            }
        });
        flat(b);
        b.setForeground(Color.WHITE);
        b.setFont(font(Font.BOLD, 12));
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setBorder(new EmptyBorder(6, 34, 6, 8));
        b.setPreferredSize(new Dimension(0, 32));
        return b;
    }

    /** A toggle button drawn as a selectable chip or card (used for bundle cards). */
    // Performs chip as part of this class's responsibility.
    public static void chip(AbstractButton b) {
        b.setUI(new BasicToggleButtonUI() {
            @Override
            // Performs paint as part of this class's responsibility.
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

    // Performs flat as part of this class's responsibility.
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

        RoundBorder(String hint) {
            this(hint, false);
        }

        RoundBorder(String hint, boolean clearable) {
            this.hint = hint;
            this.clearable = clearable;
        }

        @Override
        // Performs paint border as part of this class's responsibility.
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
        // Retrieves border insets for the current operation.
        public Insets getBorderInsets(Component c, Insets i) {
            i.set(8, 12, 8, clearable ? 32 : 12);
            return i;
        }

        @Override
        // Retrieves border insets for the current operation.
        public Insets getBorderInsets(Component c) {
            return new Insets(8, 12, 8, clearable ? 32 : 12);
        }
    }

    // Performs field as part of this class's responsibility.
    public static void field(JTextField f, String hint) {
        f.setBorder(new RoundBorder(hint));
        f.setBackground(SURFACE);
        f.setForeground(TEXT);
        f.setCaretColor(TEXT);
        f.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            // Performs focus gained as part of this class's responsibility.
            public void focusGained(java.awt.event.FocusEvent e) {
                f.setBackground(SURFACE);
                f.setForeground(TEXT);
                f.setCaretColor(TEXT);
                f.repaint();
            }
            @Override
            // Performs focus lost as part of this class's responsibility.
            public void focusLost(java.awt.event.FocusEvent e) {
                f.setBackground(SURFACE);
                f.setForeground(TEXT);
                f.repaint();
            }
        });
    }

    /** A small down-arrow button that has no border of its own. */
    // Performs chevron as part of this class's responsibility.
    private static JButton chevron(int direction) {
        JButton arrow = new JButton() {
            @Override
            // Performs paint component as part of this class's responsibility.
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
            // Performs insert update as part of this class's responsibility.
            public void insertUpdate(javax.swing.event.DocumentEvent e) { change(); }
            @Override
            // Removes the requested update while preserving related data rules.
            public void removeUpdate(javax.swing.event.DocumentEvent e) { change(); }
            @Override
            // Performs changed update as part of this class's responsibility.
            public void changedUpdate(javax.swing.event.DocumentEvent e) { change(); }

            // Performs change as part of this class's responsibility.
            private void change() {
                f.repaint();
                delay.restart();
            }
        });
        f.getInputMap().put(KeyStroke.getKeyStroke("ESCAPE"), "clearSearch");
        f.getActionMap().put("clearSearch", new AbstractAction() {
            @Override
            // Performs action performed as part of this class's responsibility.
            public void actionPerformed(java.awt.event.ActionEvent e) {
                f.setText("");
            }
        });
        f.addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
            @Override
            // Performs mouse moved as part of this class's responsibility.
            public void mouseMoved(java.awt.event.MouseEvent e) {
                boolean overX = !f.getText().isEmpty() && e.getX() > f.getWidth() - 30;
                f.setCursor(Cursor.getPredefinedCursor(overX ? Cursor.HAND_CURSOR : Cursor.TEXT_CURSOR));
            }
        });
        f.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            // Performs mouse pressed as part of this class's responsibility.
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
    // Performs words as part of this class's responsibility.
    public static String[] words(String typed) {
        String trimmed = typed == null ? "" : typed.trim().toLowerCase();
        return trimmed.isEmpty() ? new String[0] : trimmed.split("\\s+");
    }

    /** True when every typed word appears somewhere in the text (any order). */
    // Performs matches all as part of this class's responsibility.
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
                    // Performs include as part of this class's responsibility.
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

    // Performs combo as part of this class's responsibility.
    public static void combo(JComboBox<?> box) {
        box.setUI(new BasicComboBoxUI() {
            @Override
            // Prepares create arrow button and its required components.
            protected JButton createArrowButton() {
                JButton arrow = chevron(SwingConstants.SOUTH);
                arrow.setPreferredSize(new Dimension(28, 10));
                return arrow;
            }

            @Override
            // Performs paint current value background as part of this class's responsibility.
            public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
                // the rounded border already draws the background
            }
        });
        box.setBackground(SURFACE);
        box.setFont(font(Font.PLAIN, 13));
        box.setRenderer(new DefaultListCellRenderer() {
            @Override
            // Retrieves list cell renderer component for the current operation.
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean selected, boolean focus) {
                super.getListCellRendererComponent(list, value, index, selected, false);
                setBorder(new EmptyBorder(5, 8, 5, 8));
                setForeground(TEXT);
                setBackground(selected && index >= 0 ? new Color(220, 241, 232) : SURFACE);
                return this;
            }
        });
        box.setBorder(BorderFactory.createCompoundBorder(new RoundBorder(null), new EmptyBorder(-6, -6, -6, -4)));
        box.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    // Performs spinner as part of this class's responsibility.
    public static void spinner(JSpinner spinner) {
        spinner.setUI(new BasicSpinnerUI() {
            @Override
            // Prepares create next button and its required components.
            protected Component createNextButton() {
                JButton b = chevron(SwingConstants.NORTH);
                b.setName("Spinner.nextButton");
                installNextButtonListeners(b);
                return b;
            }

            @Override
            // Prepares create previous button and its required components.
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
    // Performs area as part of this class's responsibility.
    public static void area(JTextArea area, JScrollPane scroll) {
        area.setFont(font(Font.PLAIN, 13));
        area.setForeground(TEXT);
        area.setBorder(new EmptyBorder(6, 8, 6, 8));
        scroll.setBorder(new RoundBorder(null));
        scroll.setBackground(SURFACE);
        scroll.getViewport().setBackground(SURFACE);
    }

    /** A plain list inside a scroll pane, styled like the tables. */
    // Performs list as part of this class's responsibility.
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
    // Performs card as part of this class's responsibility.
    public static JPanel card(LayoutManager layout) {
        JPanel card = new JPanel(layout) {
            @Override
            // Performs paint component as part of this class's responsibility.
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

    // Removes the requested  while preserving related data rules.
    public static JPanel clear(LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setOpaque(false);
        return panel;
    }

    /** Standard page: heading at the top, content under it, optional footer. */
    // Performs page as part of this class's responsibility.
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
    // Performs table as part of this class's responsibility.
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
            // Retrieves table cell renderer component for the current operation.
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
            // Retrieves table cell renderer component for the current operation.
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

    // Performs measure columns as part of this class's responsibility.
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
    // Performs scroll as part of this class's responsibility.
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
                // Prepares configure scroll bar colors and its required components.
                protected void configureScrollBarColors() {
                    thumbColor = new Color(200, 207, 214);
                    trackColor = new Color(0, 0, 0, 0);
                }
                @Override
                // Prepares create decrease button and its required components.
                protected JButton createDecreaseButton(int o) { return none(); }
                @Override
                // Prepares create increase button and its required components.
                protected JButton createIncreaseButton(int o) { return none(); }
                @Override
                // Performs paint track as part of this class's responsibility.
                protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
                    // transparent track
                }
                @Override
                // Performs paint thumb as part of this class's responsibility.
                protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
                    Graphics2D g2 = smooth(g);
                    g2.setColor(thumbColor);
                    g2.fillRoundRect(r.x + 2, r.y + 2, r.width - 4, r.height - 4, 6, 6);
                    g2.dispose();
                }
                // Performs none as part of this class's responsibility.
                private JButton none() {
                    JButton b = new JButton();
                    b.setPreferredSize(new Dimension(0, 0));
                    return b;
                }
            });
        }
    }

    /** A summary box: small title with a large number. */
    // Performs stat as part of this class's responsibility.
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

    // Performs smooth as part of this class's responsibility.
    private static Graphics2D smooth(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        return g2;
    }

    // Performs shade as part of this class's responsibility.
    private static Color shade(Color c) {
        return new Color((int) (c.getRed() * .93), (int) (c.getGreen() * .93), (int) (c.getBlue() * .93));
    }

    // Performs background as part of this class's responsibility.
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

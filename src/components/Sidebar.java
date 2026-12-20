package components;

import util.Theme;
import util.AppSettings;

public class Sidebar extends javax.swing.JPanel {

    
    // Creates sidebar with the supplied values and prepares its required state.
    public Sidebar() {
        initComponents();
    }

    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        Dashboard = new javax.swing.JButton();
        Medicine = new javax.swing.JButton();
        Alerts = new javax.swing.JButton();
        Sales = new javax.swing.JButton();
        Suppliers = new javax.swing.JButton();
        Reports = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        jButton7 = new javax.swing.JButton();

        setBackground(util.Theme.SIDEBAR);
        setForeground(util.Theme.SIDEBAR);

        jPanel1.setBackground(util.Theme.SIDEBAR);
        jPanel1.setLayout(new java.awt.GridLayout(6, 0, 1, 3));

        Dashboard.setBackground(util.Theme.SIDEBAR);
        Dashboard.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        Dashboard.setForeground(new java.awt.Color(255, 255, 255));
        Dashboard.setText("Dashboard");
        Dashboard.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jPanel1.add(Dashboard);

        Medicine.setBackground(util.Theme.SIDEBAR);
        Medicine.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        Medicine.setForeground(new java.awt.Color(255, 255, 255));
        Medicine.setText("Medicines");
        Medicine.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jPanel1.add(Medicine);

        Alerts.setBackground(util.Theme.SIDEBAR);
        Alerts.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        Alerts.setForeground(new java.awt.Color(255, 255, 255));
        Alerts.setText("Alerts");
        Alerts.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jPanel1.add(Alerts);

        Sales.setBackground(util.Theme.SIDEBAR);
        Sales.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        Sales.setForeground(new java.awt.Color(255, 255, 255));
        Sales.setText("Sales");
        Sales.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jPanel1.add(Sales);

        Suppliers.setBackground(util.Theme.SIDEBAR);
        Suppliers.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        Suppliers.setForeground(new java.awt.Color(255, 255, 255));
        Suppliers.setText("Suppliers");
        Suppliers.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jPanel1.add(Suppliers);

        Reports.setBackground(util.Theme.SIDEBAR);
        Reports.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        Reports.setForeground(new java.awt.Color(255, 255, 255));
        Reports.setText("Reports");
        Reports.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jPanel1.add(Reports);

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("PharmaStock");

        jButton7.setBackground(util.Theme.SIDEBAR);
        jButton7.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jButton7.setForeground(new java.awt.Color(255, 255, 255));
        jButton7.setText("Logout");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap(20, Short.MAX_VALUE)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 145, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18))
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jButton7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, 232, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 313, Short.MAX_VALUE)
                .addComponent(jButton7, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(14, 14, 14))
        );
    }// </editor-fold>//GEN-END:initComponents

    private javax.swing.JButton themeToggle;
    private javax.swing.JButton[] menuButtons;
    private String[] menuNames;
    private java.util.Set<String> visibleNames = java.util.Set.of();
    private String userName = "Administrator";
    private String userRole = "Pharmacy staff";
    private javax.swing.JButton minimizeButton;
    private javax.swing.JButton exitButton;

    /**
     * Adds Minimize and Exit to the bottom of the sidebar. The main window is borderless full screen,
     * so it has no title-bar buttons of its own.
     */
    public void setWindowActions(Runnable minimize, Runnable exit) {
        minimizeButton = new javax.swing.JButton("Minimize");
        minimizeButton.putClientProperty("icon", "Minimize");
        minimizeButton.addActionListener(e -> minimize.run());
        exitButton = new javax.swing.JButton("Exit");
        exitButton.putClientProperty("icon", "Exit");
        exitButton.addActionListener(e -> exit.run());
        if (menuButtons != null) {
            restyle();   // connect() already built the layout, so rebuild it with the new buttons
            revalidate();
            repaint();
        }
    }

    /** Shows who is logged in at the bottom of the sidebar. Call before connect(). */

    public void setUser(String name, String role) {
        userName = name == null || name.isBlank() ? userName : name;
        userRole = role == null || role.isBlank() ? userRole : role;
    }

    /**
     * Connects the menu buttons to the main window. Only the screens in "allowed" get a button,
     * so a Cashier never even sees Medicines, Reports or Users.
     */
    public void connect(java.util.Set<String> allowed, String firstScreen,
            java.util.function.Consumer<String> open, Runnable logout) {
        visibleNames = allowed;
        menuNames = new String[]{"Dashboard", "Alerts", "Medicines", "Shelf map", "Reorder", "Suppliers",
            "Sales", "Receipts", "Bundles", "Reports", "Settings", "User Management", "Audit Logs", "Database Backup"};
        javax.swing.JButton[] ready = {Dashboard, Alerts, Medicine, new javax.swing.JButton("Shelf map"),
            new javax.swing.JButton("Reorder"), Suppliers, Sales, new javax.swing.JButton("Receipts"),
            new javax.swing.JButton("Bundles"), Reports,
            new javax.swing.JButton("Settings"), new javax.swing.JButton("User Management"),
            new javax.swing.JButton("Audit Logs"), new javax.swing.JButton("Database Backup")};
        menuButtons = ready;
        for (int i = 0; i < menuButtons.length; i++) {
            String name = menuNames[i];
            menuButtons[i].setText(name);
            menuButtons[i].addActionListener(e -> open.accept(name));
        }
        // the Medicines button keeps its own icon name
        Medicine.putClientProperty("icon", "Medicines");
        select(firstScreen);
        jButton7.addActionListener(e -> logout.run());
        restyle();
    }

    /** Highlights the button of the screen that is showing. */

    public void select(String name) {
        for (int i = 0; i < menuButtons.length; i++) {
            menuButtons[i].putClientProperty("selected", menuNames[i].equals(name));
        }
        repaint();
    }

    // Creates a labeled section heading for the sidebar.
    private javax.swing.JLabel section(String text) {
        javax.swing.JLabel label = new javax.swing.JLabel(text);
        label.setFont(Theme.font(java.awt.Font.BOLD, 9));
        label.setForeground(new java.awt.Color(255, 255, 255, 120));
        label.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 2, 0));
        return label;
    }

    /** Thin horizontal rule under a section header. */

    private javax.swing.JComponent sectionLine() {
        javax.swing.JComponent line = new javax.swing.JComponent() {
            // Draws the custom component using the active theme.
            @Override
            protected void paintComponent(java.awt.Graphics g) {
                java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
                g2.setColor(new java.awt.Color(255, 255, 255, 28));
                g2.drawLine(8, getHeight() / 2, getWidth() - 8, getHeight() / 2);
                g2.dispose();
            }
        };
        line.setPreferredSize(new java.awt.Dimension(10, 8));
        line.setMinimumSize(new java.awt.Dimension(10, 8));
        return line;
    }

    /** Logo mark and name at the top. */

    private javax.swing.JPanel brand() {
        javax.swing.JComponent mark = new javax.swing.JComponent() {
            // Draws the custom component using the active theme.
            @Override
            protected void paintComponent(java.awt.Graphics g) {
                java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
                g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,
                        java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.EMERALD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(java.awt.Color.WHITE);
                int cx = getWidth() / 2;
                int cy = getHeight() / 2;
                g2.fillRoundRect(cx - 2, cy - 7, 4, 14, 2, 2);
                g2.fillRoundRect(cx - 7, cy - 2, 14, 4, 2, 2);
                g2.dispose();
            }
        };
        mark.setPreferredSize(new java.awt.Dimension(26, 26));
        jLabel1.setFont(Theme.font(java.awt.Font.BOLD, 15));
        jLabel1.setForeground(java.awt.Color.WHITE);
        jLabel1.setText("PharmaStock");
        javax.swing.JPanel markHolder = Theme.clear(new java.awt.GridBagLayout());
        markHolder.add(mark);
        javax.swing.JPanel brand = Theme.clear(new java.awt.BorderLayout(8, 0));
        brand.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 4, 4, 0));
        brand.add(markHolder, java.awt.BorderLayout.WEST);
        brand.add(jLabel1, java.awt.BorderLayout.CENTER);
        return brand;
    }

    /** Round initial, name, role and a logout button. */

    private javax.swing.JPanel account() {
        String initial = userName.substring(0, 1).toUpperCase();
        javax.swing.JComponent avatar = new javax.swing.JComponent() {
            // Draws the custom component using the active theme.
            @Override
            protected void paintComponent(java.awt.Graphics g) {
                java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
                g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,
                        java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new java.awt.Color(255, 255, 255, 36));
                g2.fillOval(0, 0, getWidth() - 1, getHeight() - 1);
                g2.setColor(java.awt.Color.WHITE);
                g2.setFont(Theme.font(java.awt.Font.BOLD, 14));
                java.awt.FontMetrics fm = g2.getFontMetrics();
                g2.drawString(initial, (getWidth() - fm.stringWidth(initial)) / 2,
                        (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
                g2.dispose();
            }
        };
        avatar.setPreferredSize(new java.awt.Dimension(28, 28));
        javax.swing.JLabel name = new javax.swing.JLabel(userName);
        name.setFont(Theme.font(java.awt.Font.BOLD, 11));
        name.setForeground(java.awt.Color.WHITE);
        javax.swing.JLabel role = new javax.swing.JLabel(userRole);
        role.setFont(Theme.font(java.awt.Font.PLAIN, 10));
        role.setForeground(new java.awt.Color(255, 255, 255, 150));
        javax.swing.JPanel text = Theme.clear(new java.awt.GridLayout(0, 1));
        text.add(name);
        text.add(role);
        javax.swing.JPanel avatarHolder = Theme.clear(new java.awt.GridBagLayout());
        avatarHolder.add(avatar);
        javax.swing.JPanel who = Theme.clear(new java.awt.BorderLayout(8, 0));
        who.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 4, 0, 0));
        who.add(avatarHolder, java.awt.BorderLayout.WEST);
        who.add(text, java.awt.BorderLayout.CENTER);

        jButton7.setText("Logout");
        jButton7.putClientProperty("icon", "Logout");
        if (themeToggle == null) {
            themeToggle = new javax.swing.JButton();
            themeToggle.setFocusPainted(false);
            themeToggle.addActionListener(e -> {
                boolean dark = !AppSettings.get().isDarkMode();
                AppSettings.get().setDarkMode(dark);
                Theme.applyTheme(dark);
                updateThemeToggle();
            });
        }
        updateThemeToggle();
        javax.swing.JPanel box = Theme.clear(new java.awt.BorderLayout(0, 6));
        box.add(sectionLine(), java.awt.BorderLayout.NORTH);
        javax.swing.JPanel bottom = Theme.clear(new java.awt.BorderLayout(0, 6));
        bottom.add(who, java.awt.BorderLayout.NORTH);
        javax.swing.JPanel actions = Theme.clear(new java.awt.GridLayout(0, 1, 0, 5));
        // Only Staff/client accounts get the appearance switch; Admin keeps the original sidebar.
        if (!isAdminUser()) {
            actions.add(Theme.nav(themeToggle));
        }
        actions.add(Theme.nav(jButton7));
        if (minimizeButton != null && exitButton != null) {
            actions.add(Theme.nav(minimizeButton));
            actions.add(Theme.nav(exitButton));
        }
        bottom.add(actions, java.awt.BorderLayout.SOUTH);
        box.add(bottom, java.awt.BorderLayout.CENTER);
        return box;
    }

    // Determines whether the signed-in account is an Admin.
    private boolean isAdminUser() {
        return userRole != null && userRole.toLowerCase(java.util.Locale.ROOT).contains("admin")
                || visibleNames.contains("User Management")
                || visibleNames.contains("Audit Logs")
                || visibleNames.contains("Database Backup");
    }

    // Updates the plain-text theme button label to match the active appearance.
    private void updateThemeToggle() {
        if (themeToggle == null) return;
        boolean dark = AppSettings.get().isDarkMode();
        themeToggle.setText(dark ? "Light Mode" : "Dark Mode");
        themeToggle.setToolTipText(dark ? "Switch to light appearance" : "Switch to dark appearance");
        themeToggle.putClientProperty("icon", null);
    }

    // Finds the sidebar button associated with the requested screen.
    private javax.swing.JButton buttonFor(String name) {
        for (int i = 0; i < menuNames.length; i++) {
            if (menuNames[i].equals(name)) {
                return menuButtons[i];
            }
        }
        throw new IllegalArgumentException(name);
    }

    // Rebuilds the sidebar layout using the current theme.
    private void restyle() {
        removeAll();
        setLayout(new java.awt.BorderLayout(0, 6));
        setBackground(Theme.SIDEBAR);
        putClientProperty("theme.sidebar", Boolean.TRUE);
        setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 8, 12, 8));
        setPreferredSize(new java.awt.Dimension(168, 560));

        // Ensure every nav button has a matching icon name
        for (int i = 0; i < menuButtons.length; i++) {
            menuButtons[i].putClientProperty("icon", menuNames[i]);
        }
        jButton7.putClientProperty("icon", "Logout");

        // menu groups: heading + thin line, then the buttons (empty groups skipped)
        String[] groups = {"MAIN", "STOCK", "SALES", "SYSTEM", "ADMINISTRATION"};
        String[][] members = {{"Dashboard", "Alerts"}, {"Medicines", "Shelf map", "Reorder", "Suppliers"},
            {"Sales", "Receipts", "Bundles", "Reports"}, {"Settings"},
            {"User Management", "Audit Logs", "Database Backup"}};
        javax.swing.JPanel menu = Theme.clear(new java.awt.GridBagLayout());
        java.awt.GridBagConstraints c = new java.awt.GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.fill = java.awt.GridBagConstraints.HORIZONTAL;
        c.gridy = 0;
        for (int g = 0; g < groups.length; g++) {
            boolean any = false;
            for (String name : members[g]) {
                any |= visibleNames.contains(name);
            }
            if (!any) {
                continue;
            }
            c.insets = new java.awt.Insets(0, 0, 0, 0);
            menu.add(section(groups[g]), c);
            c.gridy++;
            menu.add(sectionLine(), c);
            c.gridy++;
            for (String name : members[g]) {
                if (!visibleNames.contains(name)) {
                    continue;
                }
                c.insets = new java.awt.Insets(0, 0, 1, 0);
                menu.add(Theme.nav(buttonFor(name)), c);
                c.gridy++;
            }
        }
        // The menu scrolls on its own, so the Admin's 14 entries never push Logout off a short screen.
        // Filler row that absorbs spare height, so the menu stays pinned under the logo on tall screens.
        c.gridx = 0;
        c.insets = new java.awt.Insets(0, 0, 0, 0);
        c.weighty = 1;
        c.fill = java.awt.GridBagConstraints.VERTICAL;
        menu.add(Theme.clear(new java.awt.BorderLayout()), c);
        javax.swing.JScrollPane menuScroll = new javax.swing.JScrollPane(menu,
                javax.swing.ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        Theme.scroll(menuScroll);   // same slim, arrow-less scrollbar as the rest of the app
        menuScroll.setOpaque(false);
        menuScroll.getViewport().setOpaque(false);
        menuScroll.getVerticalScrollBar().setPreferredSize(new java.awt.Dimension(6, 0));
        javax.swing.JPanel top = Theme.clear(new java.awt.BorderLayout(0, 4));
        top.add(brand(), java.awt.BorderLayout.NORTH);
        top.add(menuScroll, java.awt.BorderLayout.CENTER);
        add(top, java.awt.BorderLayout.CENTER);
        add(account(), java.awt.BorderLayout.SOUTH);
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton Alerts;
    private javax.swing.JButton Dashboard;
    private javax.swing.JButton Medicine;
    private javax.swing.JButton Reports;
    private javax.swing.JButton Sales;
    private javax.swing.JButton Suppliers;
    private javax.swing.JButton jButton7;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JPanel jPanel1;
    // End of variables declaration//GEN-END:variables
}

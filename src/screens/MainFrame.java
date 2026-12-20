package screens;

import components.Sidebar;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import javax.swing.JPanel;
import model.User;
import util.Refreshable;

public class MainFrame extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(MainFrame.class.getName());
    private boolean borderlessFullscreen;
    private java.awt.Rectangle windowedBounds;
    private int windowedExtendedState = java.awt.Frame.NORMAL;


    
        // Creates the main window with a default staff session.

    
    public MainFrame() {
        this(new User(1, "user", "Pharmacist", model.Role.STAFF, true, false));
    }

    // Creates the main window for the supplied signed-in user.
    public MainFrame(User user) {
        if (user.mustChangePassword()) {
            // belt and braces: the login screen already forces the change before opening this window
            throw new IllegalStateException("This account must change its temporary password first.");
        }
        // Must be set before the first pack()/show: a displayed frame cannot change its decoration.
        // The app opens like a real desktop application: full screen, no title bar or window border.
        setUndecorated(true);
        borderlessFullscreen = true;
        windowedBounds = defaultWindowedBounds();
        initComponents();
        setIconImage(util.BrandAssets.windowIcon());
        setup(user);
        installFullscreenShortcut();
    }

    /** Bounds of the screen this window sits on. */
    private java.awt.Rectangle screenBounds() {
        java.awt.GraphicsConfiguration config = getGraphicsConfiguration();
        if (config == null) {
            config = java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment()
                    .getDefaultScreenDevice().getDefaultConfiguration();
        }
        return config.getBounds();
    }

    /** A sensible normal-window size to return to when F11 leaves full screen. */
    private java.awt.Rectangle defaultWindowedBounds() {
        java.awt.Rectangle screen = screenBounds();
        int w = Math.min(1280, screen.width - 80);
        int h = Math.min(800, screen.height - 80);
        return new java.awt.Rectangle(screen.x + (screen.width - w) / 2, screen.y + (screen.height - h) / 2, w, h);
    }

    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    // Builds the form controls managed by the NetBeans Swing Form Editor.
    private void initComponents() {

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 400, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 300, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    /**
     * @param args the command line arguments
     */
    // Launches the main window on Swing's event-dispatch thread.
    public static void main(String args[]) {
        
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        
        java.awt.EventQueue.invokeLater(() -> new MainFrame().setVisible(true));
    }

    /**
     * Sidebar on the left, one screen at a time on the right.
     * Only the screens that the user's role allows are created at all.
     */
    // Creates the screens and navigation available to the signed-in user.
    private void setup(User user) {
        model.Role role = user.getRole();
        setTitle("PharmaStock - " + user.getFullName());
        getContentPane().removeAll();
        getContentPane().setLayout(new BorderLayout());

        CardLayout cards = new CardLayout();
        JPanel content = new JPanel(cards);
        java.util.Map<String, JPanel> screens = new java.util.LinkedHashMap<>();
        // order matters only for the sidebar; Dashboard first
        // Simple auth: every logged-in user gets the full app (no role gate on screens).
        String[] order = {"Dashboard", "Medicines", "Alerts", "Sales", "Receipts", "Suppliers", "Reports",
            "Reorder", "Shelf map", "Bundles", "Settings"};
        for (String name : order) {
            if (!role.canOpen(name)) {
                continue;
            }
            JPanel screen = switch (name) {
                case "Dashboard" -> new DashboardPanel();
                case "Medicines" -> new MedicinesPanel();
                case "Alerts" -> new AlertsPanel();
                case "Sales" -> new SalesPanel(user);
                case "Receipts" -> new ReceiptsPanel();
                case "Suppliers" -> new SuppliersPanel();
                case "Reports" -> new ReportsPanel();
                case "Reorder" -> new ReorderPanel();
                case "Shelf map" -> new Sheft_map();
                case "Bundles" -> new Bundles();
                case "Settings" -> new SettingsPanel(user);
                default -> new DashboardPanel();
            };
            screens.put(name, screen);
            // each screen scrolls when the window is made smaller than the screen needs
            javax.swing.JScrollPane page = new javax.swing.JScrollPane(screen,
                    javax.swing.ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                    javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
            util.Theme.scroll(page);
            content.add(page, name);
        }

        if (role.isAdmin()) {
            screens.put("User Management", new UserManagementPanel());
            screens.put("Audit Logs", new AuditLogPanel());
            screens.put("Database Backup", new DatabaseBackupPanel());
            for (String adminName : new String[]{"User Management", "Audit Logs", "Database Backup"}) {
                javax.swing.JScrollPane page = new javax.swing.JScrollPane(screens.get(adminName));
                util.Theme.scroll(page);
                content.add(page, adminName);
            }
        }
        Sidebar sidebar = new Sidebar();
        sidebar.setUser(user.getFullName(), role.getLabel());
        String home = role.getHomeScreen();
        JPanel[] activeScreen = {screens.get(home)};
        javax.swing.Timer liveRefreshTimer = new javax.swing.Timer(10000, event -> {
            // Only refresh the Dashboard automatically. Refreshing interactive tables
            // replaces their rows and clears the user's selection while they are working.
            JPanel active = activeScreen[0];
            JPanel dashboard = screens.get("Dashboard");
            if (active == dashboard && dashboard instanceof Refreshable refreshable) {
                refreshable.refresh();
            }

            // Keep Reports current in the background, but never interrupt it while open.
            JPanel reports = screens.get("Reports");
            if (reports != null && reports != active && reports instanceof Refreshable refreshable) {
                refreshable.refresh();
            }
        });
        liveRefreshTimer.setInitialDelay(5000);
        java.util.function.Consumer<String> open = name -> {
            JPanel screen = screens.get(name);
            if (screen == null) {
                return;   // not allowed for this role (or no such screen)
            }
            activeScreen[0] = screen;
            ((Refreshable) screen).refresh();
            cards.show(content, name);
            sidebar.select(name);
        };
        sidebar.connect(java.util.Set.copyOf(screens.keySet()), home, open, () -> {
            if (!util.UiHelper.confirm(this, "Are you sure you want to log out?")) {
                return;
            }
            new dao.AuditDAO().log("LOGOUT", "Signed out");
            util.Session.clear();
            liveRefreshTimer.stop();
            dispose();
            new LoginFrame().setVisible(true);
        });
        // links from other screens (ignored when the role cannot open the target)
        if (screens.get("Dashboard") instanceof DashboardPanel dashboard) {
            dashboard.setNavigator(name -> open.accept(name.equals("Shelf") ? "Shelf map" : name));
        }
        if (screens.get("Medicines") instanceof MedicinesPanel medicines
                && screens.get("Shelf map") instanceof Sheft_map shelfMap) {
            medicines.setShelfOpener(product -> {
                open.accept("Shelf map");
                shelfMap.show(product);
            });
        }

        // Keep the Exit action in the sidebar; minimizing is handled by the normal window controls
        // when the app is running in windowed mode (F11 toggles windowed/fullscreen).
        sidebar.setWindowActions(() -> {
            if (util.UiHelper.confirm(this, "Exit PharmaStock?")) {
                new dao.AuditDAO().log("LOGOUT", "Application closed");
                System.exit(0);
            }
        });

        add(sidebar, BorderLayout.WEST);
        add(content, BorderLayout.CENTER);
        setMinimumSize(new java.awt.Dimension(900, 600));
        setBounds(borderlessFullscreen ? screenBounds() : windowedBounds);
        cards.show(content, home);
        ((Refreshable) screens.get(home)).refresh();
        // The timer is stopped on logout only. F11 re-creates the native window (dispose + show),
        // which fires windowClosed, so stopping it there froze the live dashboard after one F11.
        liveRefreshTimer.start();
    }


    /** F11 switches between borderless full screen (default) and a normal window. */
    private void installFullscreenShortcut() {
        getRootPane().getInputMap(javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(javax.swing.KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_F11, 0), "toggle-fullscreen");
        getRootPane().getActionMap().put("toggle-fullscreen", new javax.swing.AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent event) {
                toggleFullscreen();
            }
        });
    }

    private void toggleFullscreen() {
        boolean toFullscreen = !borderlessFullscreen;
        java.awt.Rectangle screen = screenBounds();
        if (toFullscreen) {
            windowedBounds = getBounds();
            windowedExtendedState = getExtendedState();
        }
        setVisible(false);
        dispose();                       // decoration can only change while the window is not displayable
        setUndecorated(toFullscreen);
        borderlessFullscreen = toFullscreen;
        if (toFullscreen) {
            setExtendedState(java.awt.Frame.NORMAL);
            setBounds(screen);
        } else {
            setBounds(windowedBounds != null ? windowedBounds : defaultWindowedBounds());
            setExtendedState(windowedExtendedState);
        }
        setVisible(true);
        toFront();
        requestFocus();
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}

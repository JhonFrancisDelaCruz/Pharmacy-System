package main;

import java.sql.SQLException;
import javax.swing.JOptionPane;
import screens.LoginFrame;
import util.AppSettings;
import util.Theme;

public class Main {

    public static void main(String[] args) {
        // Apply saved light/dark preference before any window opens
        Theme.applyTheme(AppSettings.get().isDarkMode());
        java.awt.EventQueue.invokeLater(Main::start);
    }

    private static void start() {
        while (true) {
            try {
                new dao.UserDAO().activeUsers(model.Role.PHARMACIST);
                new LoginFrame().setVisible(true);
                return;
            } catch (SQLException e) {
                Object[] options = {"Retry", "Exit"};
                int choice = JOptionPane.showOptionDialog(null,
                        "Cannot connect to MySQL.\n\n"
                                + "1. Start MySQL in XAMPP\n"
                                + "2. Import database/pharmastock.sql in phpMyAdmin\n\n"
                                + e.getMessage(),
                        "Database error",
                        JOptionPane.DEFAULT_OPTION, JOptionPane.ERROR_MESSAGE,
                        null, options, options[0]);
                if (choice != 0) {
                    System.exit(0);
                }
            }
        }
    }
}

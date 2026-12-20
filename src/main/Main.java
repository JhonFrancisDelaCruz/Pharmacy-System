package main;
import dao.UserDAO;
import db.MySqlBootstrap;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import screens.AdminSetupFrame;
import screens.LoginFrame;
import util.AppSettings;
import util.Theme;
/** Entry point for the host and client laptops. */
public class Main {
        // Starts the desktop application on Swing's event-dispatch thread.

    public static void main(String[] args){Theme.applyTheme(AppSettings.get().isDarkMode());java.awt.EventQueue.invokeLater(Main::start);}

    // Handles the start operation for this class.
    private static void start(){
        MySqlBootstrap.startIfInstalled();
        while(true)try{
            db.DatabaseMigrator.migrateRoles();
            UserDAO users=new UserDAO();
            if(!users.adminExists()) {
                new AdminSetupFrame().setVisible(true);
            } else {
                int rememberedId = util.Session.getRememberedUserId();
                if (rememberedId > 0) {
                    var rememberedUser = users.findById(rememberedId);
                    if (rememberedUser != null && rememberedUser.isActive()
                            && !rememberedUser.mustChangePassword()) {
                        util.Session.start(rememberedUser);
                        new dao.AuditDAO().log("SESSION_RESTORED", "Restored remembered sign-in");
                        new screens.MainFrame(rememberedUser).setVisible(true);
                        return;
                    }
                    util.Session.clear();
                }
                new LoginFrame().setVisible(true);
            }
            return;
        }catch(SQLException e){
            Object[] options={"Retry","Exit"};
            int choice=JOptionPane.showOptionDialog(null,"Cannot connect to the PharmaStock database.\n\n"
                +"Check that the server laptop is online, both laptops share the same Wi-Fi/hotspot, "
                +"and MySQL TCP port 3306 is allowed.\n\n"+e.getMessage(),
                "Database connection unavailable",JOptionPane.DEFAULT_OPTION,JOptionPane.ERROR_MESSAGE,null,options,options[0]);
            if(choice!=0)System.exit(0);
            db.LanDatabaseConfig.discover();
        }
    }
}
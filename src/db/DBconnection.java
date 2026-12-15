package db;
import java.sql.*;
/** Opens connections to the central XAMPP MySQL database. */
public final class DBconnection {
    private static final String DATABASE=System.getProperty("db.name","pharmastock");
    private static final String USER=System.getProperty("db.user","root");
    private static final String PASSWORD=System.getProperty("db.password","");
    private DBconnection(){}
    // Retrieves connection for the current operation.
    public static Connection getConnection()throws SQLException{
        String host=LanDatabaseConfig.getHost();
        String url=System.getProperty("db.url","jdbc:mysql://"+host+":3306/"+DATABASE
            +"?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Manila&connectTimeout=3000");
        return DriverManager.getConnection(url,USER,PASSWORD);
    }
}
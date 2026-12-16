package dao;

//IMPORTS (File I/O, JDBC SQL classes, Properties loader, and Swing alert dialogs)
import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import javax.swing.JOptionPane;

public class DBConnection {

    //CONFIGURATION CONSTANTS & CONNECTION CREDENTIALS (Loaded from db.properties)
    private static final String CONFIG_FILE = "db.properties";
    private static String url;
    private static String user;
    private static String password;

    //STATIC INITIALIZER (Reads external database properties once at class load)
    static {
        Properties props = new Properties();
        try (FileInputStream fis = new FileInputStream(CONFIG_FILE)) {
            props.load(fis);
            url = props.getProperty("db.url", "jdbc:mysql://localhost:3306/enrollment_db");
            user = props.getProperty("db.user", "root");
            password = props.getProperty("db.password", "");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(
                null,
                "Missing 'db.properties' in the project root folder.\n"
                + "Copy 'db.properties.example' to 'db.properties' and set your MySQL credentials.",
                "Database Configuration Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    //CONNECTION FACTORY METHOD (Opens and returns an active MySQL JDBC connection)
    public static Connection getConnection() throws SQLException {
        if (url == null) {
            throw new SQLException("Database configuration was not loaded from " + CONFIG_FILE);
        }
        return DriverManager.getConnection(url, user, password);
    }
}
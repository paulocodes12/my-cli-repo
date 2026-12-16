package model;

//IMPORTS (Database connection helper, Password hashing utility, and JDBC SQL classes)
import dao.DBConnection;
import dao.PasswordUtil;
import java.sql.*;

// Base superclass representing any system user (inherited by Student)
public class User {

    //PRIVATE ATTRIBUTES (Encapsulation of user credentials and role)
    private int userID;
    private String username;
    private String password;
    private String role;

    //CONSTRUCTORS (Default empty constructor and parameterized setup)
    public User() {}

    public User(int userID, String username, String password, String role) {
        this.userID = userID;
        this.username = username;
        this.password = password;
        this.role = role;
    }

    //AUTHENTICATION & SESSION METHODS (UML: +login(), +logout())
    // Fetches user by username and verifies the PBKDF2 password hash in Java
    public boolean login(String username, String password) {
        String sql = "SELECT user_id, username, password, role FROM users WHERE username = ? LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String storedHash = rs.getString("password");
                    if (PasswordUtil.verifyPassword(password, storedHash)) {
                        this.userID = rs.getInt("user_id");
                        this.username = rs.getString("username");
                        this.password = storedHash;
                        this.role = rs.getString("role");
                        return true;
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Login error: " + e.getMessage());
        }
        return false;
    }

    // Clears active session attributes upon logging out
    public void logout() {
        this.userID = 0;
        this.username = null;
        this.password = null;
        this.role = null;
    }

    //ROLE-BASED ACCESS HELPER (Checks if the user has Admin privileges)
    public boolean isAdmin() {
        return "Administrator".equalsIgnoreCase(role) || "ADMIN".equalsIgnoreCase(role);
    }

    //GETTERS & SETTERS (Controlled access to private fields)
    public int getUserID() { return userID; }
    public void setUserID(int userID) { this.userID = userID; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}
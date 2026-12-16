package model;

//IMPORTS (Database connection helper, JDBC SQL classes, and Lists)
import dao.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// Inherits common user fields and methods (userID, username, password, login, logout) from User
public class Student extends User {
 
    //STATUS CONSTANTS & PRIVATE ATTRIBUTES (Encapsulation)
    private static final String ACTIVE = "ACTIVE";
    private static final String ARCHIVED = "ARCHIVED";

    private int studentID;
    private String studentNumber;
    private String name;
    private String address;
    private int yearLevel;

    //CONSTRUCTORS (Default, Full Database Load, and New Student Creation)
    public Student() {}

    // Used when loading an existing student record from the database
    public Student(int studentID, int userID, String studentNumber, String name, String address, int yearLevel) {
        this.studentID = studentID;
        setUserID(userID);
        this.studentNumber = studentNumber;
        this.name = name;
        this.address = address;
        this.yearLevel = yearLevel;
    }

    //AUTO-GENERATED STUDENT NUMBER UTILITY (Format: 2026-XXXX)
    public static String generateStudentNumber() {
        String sql = "SELECT COALESCE(MAX(student_id), 0) + 1 FROM students";
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            if (rs.next()) {
                return String.format("2026-%04d", rs.getInt(1));
            }
        } catch (SQLException e) {
            System.out.println("Generate student number error: " + e.getMessage());
        }
        return "2026-0001";
    }

    // CRUD & ARCHIVAL DATABASE OPERATIONS (UML Methods)
    public Student(int userID, String studentNumber, String name, String address, int yearLevel) {
        this(0, userID, studentNumber, name, address, yearLevel);
    }

    // UML: +addStudent() — Inserts a new active student record into MySQL
    public String addStudent() {
        Integer uid = getUserID() > 0 ? getUserID() : null;
        return runUpdate(
            "INSERT INTO students (user_id, student_number, name, address, year_level, status) VALUES (?, ?, ?, ?, ?, ?)",
            uid, studentNumber, name, address, yearLevel, ACTIVE
        );
    }

    // UML: +viewStudent() — Retrieves all non-archived students ordered by ID
    public static List<Student> viewStudent() {
        return fetchStudents(
            "SELECT student_id, user_id, student_number, name, address, year_level " +
            "FROM students WHERE status <> ? ORDER BY student_id ASC",
            ARCHIVED
        );
    }

    // Searches active students matching a keyword in student number, name, or address
    public static List<Student> searchStudents(String keyword) {
        String pattern = "%" + keyword + "%";
        return fetchStudents(
            "SELECT student_id, user_id, student_number, name, address, year_level FROM students " +
            "WHERE status <> ? AND (student_number LIKE ? OR name LIKE ? OR address LIKE ?) ORDER BY student_id ASC",
            ARCHIVED, pattern, pattern, pattern
        );
    }

    // UML: +updateStudent() — Updates an existing student's profile details
    public String updateStudent() {
        return runUpdate(
            "UPDATE students SET student_number = ?, name = ?, address = ?, year_level = ? WHERE student_id = ?",
            studentNumber, name, address, yearLevel, studentID
        );
    }

    // Proposal 7.1: Soft-deletes a student by setting status to ARCHIVED (Admin only)
    public static boolean archiveStudent(int studentID) {
        return runUpdate("UPDATE students SET status = ? WHERE student_id = ?", ARCHIVED, studentID) == null;
    }

    //JDBC EXECUTION HELPERS (Catches duplicate student_number collisions cleanly)
    private static String runUpdate(String sql, Object... params) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            return ps.executeUpdate() > 0 ? null : "No student record was saved.";
        } catch (SQLIntegrityConstraintViolationException e) {
            return "Duplicate Student Number detected. Please enter a unique Student Number.";
        } catch (SQLException e) {
            return "Database error: " + e.getMessage();
        }
    }

    // Executes SELECT queries and maps ResultSet rows into Student objects
    private static List<Student> fetchStudents(String sql, Object... params) {
        List<Student> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Student(
                        rs.getInt("student_id"),
                        rs.getInt("user_id"),
                        rs.getString("student_number"),
                        rs.getString("name"),
                        rs.getString("address"),
                        rs.getInt("year_level")
                    ));
                }
            }
        } catch (SQLException e) {
            System.out.println("Fetch students error: " + e.getMessage());
        }
        return list;
    }

    //GETTERS & SETTERS (Controlled access to private fields)
    public int getStudentID() { return studentID; }
    public void setStudentID(int studentID) { this.studentID = studentID; }

    public String getStudentNumber() { return studentNumber; }
    public void setStudentNumber(String studentNumber) { this.studentNumber = studentNumber; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public int getYearLevel() { return yearLevel; }
    public void setYearLevel(int yearLevel) { this.yearLevel = yearLevel; }
}
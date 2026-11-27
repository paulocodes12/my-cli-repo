package model;

import dao.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class Student extends User {

    private static final String ACTIVE = "ACTIVE";
    private static final String ARCHIVED = "ARCHIVED";

    private int studentID;
    private String studentNumber;
    private String name;
    private String address;
    private int yearLevel;

    public Student() {}

    // Used when loading an existing student from the database
    public Student(int studentID, int userID, String studentNumber, String name, String address, int yearLevel) {
        this.studentID = studentID;
        setUserID(userID);
        this.studentNumber = studentNumber;
        this.name = name;
        this.address = address;
        this.yearLevel = yearLevel;
    }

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

    // Used when creating a new student (delegates to the main constructor with studentID = 0)
    public Student(int userID, String studentNumber, String name, String address, int yearLevel) {
        this(0, userID, studentNumber, name, address, yearLevel);
    }

    // UML: +addStudent()
    public boolean addStudent() {
        Integer uid = getUserID() > 0 ? getUserID() : null;
        return runUpdate(
            "INSERT INTO students (user_id, student_number, name, address, year_level, status) VALUES (?, ?, ?, ?, ?, ?)",
            uid, studentNumber, name, address, yearLevel, ACTIVE
        );
    }

    // UML: +viewStudent()
    public static List<Student> viewStudent() {
        return fetchStudents(
            "SELECT student_id, user_id, student_number, name, address, year_level " +
            "FROM students WHERE status <> ? ORDER BY student_id ASC",
            ARCHIVED
        );
    }

    // Search by student number, name, or address
    public static List<Student> searchStudents(String keyword) {
        String pattern = "%" + keyword + "%";
        return fetchStudents(
            "SELECT student_id, user_id, student_number, name, address, year_level FROM students " +
            "WHERE status <> ? AND (student_number LIKE ? OR name LIKE ? OR address LIKE ?) ORDER BY student_id ASC",
            ARCHIVED, pattern, pattern, pattern
        );
    }

    // UML: +updateStudent()
    public boolean updateStudent() {
        return runUpdate(
            "UPDATE students SET student_number = ?, name = ?, address = ?, year_level = ? WHERE student_id = ?",
            studentNumber, name, address, yearLevel, studentID
        );
    }

    // Proposal 7.1: archive instead of delete
    public static boolean archiveStudent(int studentID) {
        return runUpdate("UPDATE students SET status = ? WHERE student_id = ?", ARCHIVED, studentID);
    }

    private static boolean runUpdate(String sql, Object... params) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Student SQL error: " + e.getMessage());
            return false;
        }
    }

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
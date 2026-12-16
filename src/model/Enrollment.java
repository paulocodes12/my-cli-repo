package model;

import dao.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class Enrollment {

    private int enrollmentID;
    private int studentID;
    private int sectionID;
    private String academicYear;
    private String enrollmentDate;
    private String status;

    private String studentName;
    private String sectionName;

    public Enrollment() {}

    public Enrollment(int enrollmentID, int studentID, int sectionID, String academicYear, String enrollmentDate, String status) {
        this.enrollmentID = enrollmentID;
        this.studentID = studentID;
        this.sectionID = sectionID;
        this.academicYear = academicYear;
        this.enrollmentDate = enrollmentDate;
        this.status = status;
    }

    //CRUD DATABASE OPERATIONS (UML Methods — returns null on success, or error message)
    // UML: +enrollStudent() — Inserts a new student-section enrollment record into MySQL
    public String enrollStudent() {
        return runUpdate(
            "INSERT INTO enrollments (student_id, section_id, academic_year, enrollment_date, status) VALUES (?, ?, ?, ?, ?)",
            studentID, sectionID, academicYear, enrollmentDate, status
        );
    }

    // UML: +updateStatus() — Updates an existing enrollment transaction's details or status
    public String updateStatus() {
        return runUpdate(
            "UPDATE enrollments SET student_id = ?, section_id = ?, academic_year = ?, enrollment_date = ?, status = ? WHERE enrollment_id = ?",
            studentID, sectionID, academicYear, enrollmentDate, status, enrollmentID
        );
    }

    public static List<Enrollment> viewEnrollment() {
        List<Enrollment> list = new ArrayList<>();
        String sql = "SELECT e.enrollment_id, e.student_id, e.section_id, e.academic_year, e.enrollment_date, e.status, " +
                     "CONCAT(st.student_number, ' - ', st.name) AS student_info, " +
                     "CONCAT(c.course_code, ' - ', sec.section_name) AS section_info " +
                     "FROM enrollments e " +
                     "JOIN students st ON e.student_id = st.student_id " +
                     "JOIN sections sec ON e.section_id = sec.section_id " +
                     "JOIN courses c ON sec.course_id = c.course_id " +
                     "ORDER BY e.enrollment_id DESC";

        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                Enrollment en = new Enrollment(
                    rs.getInt("enrollment_id"),
                    rs.getInt("student_id"),
                    rs.getInt("section_id"),
                    rs.getString("academic_year"),
                    rs.getString("enrollment_date"),
                    rs.getString("status")
                );
                en.setStudentName(rs.getString("student_info"));
                en.setSectionName(rs.getString("section_info"));
                list.add(en);
            }
        } catch (SQLException e) {
            System.out.println("View enrollments error: " + e.getMessage());
        }
        return list;
    }

    public static List<Enrollment> searchEnrollments(String keyword) {
        List<Enrollment> list = new ArrayList<>();
        String pattern = "%" + keyword + "%";
        String sql = "SELECT e.enrollment_id, e.student_id, e.section_id, e.academic_year, e.enrollment_date, e.status, " +
                     "CONCAT(st.student_number, ' - ', st.name) AS student_info, " +
                     "CONCAT(c.course_code, ' - ', sec.section_name) AS section_info " +
                     "FROM enrollments e " +
                     "JOIN students st ON e.student_id = st.student_id " +
                     "JOIN sections sec ON e.section_id = sec.section_id " +
                     "JOIN courses c ON sec.course_id = c.course_id " +
                     "WHERE st.student_number LIKE ? OR st.name LIKE ? OR c.course_code LIKE ? OR e.status LIKE ? " +
                     "ORDER BY e.enrollment_id DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            ps.setString(4, pattern);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Enrollment en = new Enrollment(
                        rs.getInt("enrollment_id"),
                        rs.getInt("student_id"),
                        rs.getInt("section_id"),
                        rs.getString("academic_year"),
                        rs.getString("enrollment_date"),
                        rs.getString("status")
                    );
                    en.setStudentName(rs.getString("student_info"));
                    en.setSectionName(rs.getString("section_info"));
                    list.add(en);
                }
            }
        } catch (SQLException e) {
            System.out.println("Search enrollments error: " + e.getMessage());
        }
        return list;
    }

    //JDBC EXECUTION HELPER (Catches duplicate student-section enrollments cleanly)
    private static String runUpdate(String sql, Object... params) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            return ps.executeUpdate() > 0 ? null : "No enrollment record was saved.";
        } catch (SQLIntegrityConstraintViolationException e) {
            return "This student is already enrolled in the selected section.";
        } catch (SQLException e) {
            return "Database error: " + e.getMessage();
        }
    }

    public int getEnrollmentID() { return enrollmentID; }
    public void setEnrollmentID(int enrollmentID) { this.enrollmentID = enrollmentID; }

    public int getStudentID() { return studentID; }
    public void setStudentID(int studentID) { this.studentID = studentID; }

    public int getSectionID() { return sectionID; }
    public void setSectionID(int sectionID) { this.sectionID = sectionID; }

    public String getAcademicYear() { return academicYear; }
    public void setAcademicYear(String academicYear) { this.academicYear = academicYear; }

    public String getEnrollmentDate() { return enrollmentDate; }
    public void setEnrollmentDate(String enrollmentDate) { this.enrollmentDate = enrollmentDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public String getSectionName() { return sectionName; }
    public void setSectionName(String sectionName) { this.sectionName = sectionName; }
}

package model;


//IMPORTS (Database connection helper, JDBC SQL classes, and Lists)

import dao.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class Course {

    //PRIVATE ATTRIBUTES (Encapsulation of course fields)

    private int courseID;
    private String courseCode;
    private String courseName;

    //CONSTRUCTORS (Default empty constructor and parameterized setup)

    public Course() {}

    public Course(int courseID, String courseCode, String courseName) {
        this.courseID = courseID;
        this.courseCode = courseCode;
        this.courseName = courseName;
    }

    //CRUD DATABASE OPERATIONS (UML Methods — returns null on success, or error message)
    // UML: +addCourse() — Inserts a new academic program/course into MySQL
    public String addCourse() {
        return runUpdate("INSERT INTO courses (course_code, course_name) VALUES (?, ?)", courseCode, courseName);
    }

    // UML: +updateCourse() — Updates an existing course's code and name
    public String updateCourse() {
        return runUpdate("UPDATE courses SET course_code = ?, course_name = ? WHERE course_id = ?", courseCode, courseName, courseID);
    }

    // UML: +deleteCourse() — Deletes a course if no sections depend on it
    public static String deleteCourse(int courseID) {
        return runUpdate("DELETE FROM courses WHERE course_id = ?", courseID);
    }

    // Retrieves all courses sorted alphabetically by course code
    public static List<Course> viewCourses() {
        List<Course> list = new ArrayList<>();
        String sql = "SELECT course_id, course_code, course_name FROM courses ORDER BY course_code ASC";

        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                list.add(new Course(
                    rs.getInt("course_id"),
                    rs.getString("course_code"),
                    rs.getString("course_name")
                ));
            }
        } catch (SQLException e) {
            System.out.println("View courses error: " + e.getMessage());
        }
        return list;
    }


    //JDBC EXECUTION HELPER (Distinguishes duplicate course codes from foreign-key delete blocks)
    private static String runUpdate(String sql, Object... params) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            return ps.executeUpdate() > 0 ? null : "No course record was modified.";
        } catch (SQLIntegrityConstraintViolationException e) {
            if (sql.trim().toUpperCase().startsWith("DELETE")) {
                return "Cannot delete this course because sections are still assigned to it.";
            }
            return "A course with code '" + params[0] + "' already exists.";
        } catch (SQLException e) {
            return "Database error: " + e.getMessage();
        }
    }


    // GETTERS, SETTERS & DROPDOWN DISPLAY FORMAT
  
    public int getCourseID() { return courseID; }
    public void setCourseID(int courseID) { this.courseID = courseID; }

    public String getCourseCode() { return courseCode; }
    public void setCourseCode(String courseCode) { this.courseCode = courseCode; }

    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }

    // Formats how Course objects appear inside JComboBox dropdowns
    @Override
    public String toString() {
        return courseCode + " - " + courseName;
    }
}
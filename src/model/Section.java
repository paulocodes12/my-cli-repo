package model;

//IMPORTS (Database connection helper, JDBC SQL classes, and Lists)
import dao.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class Section {

    //PRIVATE ATTRIBUTES (Encapsulation of section and foreign key fields)
    private int sectionID;
    private int courseID;
    private String courseCode;
    private String sectionName;
    private String schedule;

    //CONSTRUCTORS (Default empty constructor and parameterized setup)
    public Section() {}

    public Section(int sectionID, int courseID, String sectionName, String schedule) {
        this.sectionID = sectionID;
        this.courseID = courseID;
        this.sectionName = sectionName;
        this.schedule = schedule;
    }

    //CRUD DATABASE OPERATIONS (UML Methods)
    // UML: +addSection() — Inserts a new class section linked to a course_id
    public boolean addSection() {
        return runUpdate("INSERT INTO sections (course_id, section_name, schedule) VALUES (?, ?, ?)",
                courseID, sectionName, schedule);
    }

    // UML: +updateSection() — Updates a section's assigned course, name, or schedule
    public boolean updateSection() {
        return runUpdate("UPDATE sections SET course_id = ?, section_name = ?, schedule = ? WHERE section_id = ?",
                courseID, sectionName, schedule, sectionID);
    }

    // Retrieves all sections joined with their parent course_code
    public static List<Section> viewSections() {
        List<Section> list = new ArrayList<>();
        String sql = "SELECT s.section_id, s.course_id, c.course_code, s.section_name, s.schedule " +
                     "FROM sections s JOIN courses c ON s.course_id = c.course_id " +
                     "ORDER BY c.course_code ASC, s.section_name ASC";

        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                Section sec = new Section(
                    rs.getInt("section_id"),
                    rs.getInt("course_id"),
                    rs.getString("section_name"),
                    rs.getString("schedule")
                );
                sec.setCourseCode(rs.getString("course_code"));
                list.add(sec);
            }
        } catch (SQLException e) {
            System.out.println("View sections error: " + e.getMessage());
        }
        return list;
    }

    //JDBC EXECUTION HELPER (Reusable PreparedStatement runner)
    private static boolean runUpdate(String sql, Object... params) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Section SQL error: " + e.getMessage());
            return false;
        }
    }

    //GETTERS, SETTERS & DROPDOWN DISPLAY FORMAT
    public int getSectionID() { return sectionID; }
    public void setSectionID(int sectionID) { this.sectionID = sectionID; }

    public int getCourseID() { return courseID; }
    public void setCourseID(int courseID) { this.courseID = courseID; }

    public String getCourseCode() { return courseCode; }
    public void setCourseCode(String courseCode) { this.courseCode = courseCode; }

    public String getSectionName() { return sectionName; }
    public void setSectionName(String sectionName) { this.sectionName = sectionName; }

    public String getSchedule() { return schedule; }
    public void setSchedule(String schedule) { this.schedule = schedule; }

    // Formats how Section objects appear inside JComboBox dropdowns
    @Override
    public String toString() {
        return (courseCode != null ? courseCode + " - " : "") + sectionName + " (" + schedule + ")";
    }
}
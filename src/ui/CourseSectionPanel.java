package ui;

//IMPORTS (AWT/Swing UI components, Mouse Listeners, and Model classes)
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import model.Course;
import model.Section;

public class CourseSectionPanel extends JPanel {

    // 2. FORM INPUTS, TABLE MODELS & SELECTION STATE VARIABLES
    private final JTextField courseCodeField = new JTextField(), courseNameField = new JTextField();
    private final JTextField sectionNameField = new JTextField(), scheduleField = new JTextField();
    private final JComboBox<Course> courseComboBox = new JComboBox<>();

    private final DefaultTableModel courseModel = createModel("ID", "Code", "Course Name");
    private final DefaultTableModel sectionModel = createModel("ID", "Course", "Section", "Schedule");
    private final JTable courseTable = new JTable(courseModel);
    private final JTable sectionTable = new JTable(sectionModel);

    private int selectedCourseID = -1, selectedSectionID = -1;

    // 3. CONSTRUCTOR (Two-column split layout: Courses on left, Sections on right)
    public CourseSectionPanel() {
        setLayout(new GridLayout(1, 2, 16, 0));
        setBackground(LoginFrame.LIGHT);
        setBorder(new EmptyBorder(18, 20, 18, 20));

        add(buildCourseCard());
        add(buildSectionCard());
        refreshAll();
    }

    // 4. DATA REFRESH (Reloads Course table, Course dropdown, and Section table)
    public final void refreshAll() {
        courseModel.setRowCount(0);
        courseComboBox.removeAllItems();
        for (Course c : Course.viewCourses()) {
            courseModel.addRow(new Object[]{c.getCourseID(), c.getCourseCode(), c.getCourseName()});
            courseComboBox.addItem(c);
        }

        sectionModel.setRowCount(0);
        for (Section s : Section.viewSections()) {
            sectionModel.addRow(new Object[]{s.getSectionID(), s.getCourseCode(), s.getSectionName(), s.getSchedule()});
        }
    }

    // 5. LEFT CARD: COURSE MANAGEMENT FORM & TABLE
    private JPanel buildCourseCard() {
        JPanel form = createForm("Course Management");
        addField(form, "Course Code (e.g., BSIT, BSCS)", courseCodeField);
        addField(form, "Course Name", courseNameField);

        // CRUD buttons for courses
        JPanel btns = new JPanel(new GridLayout(1, 4, 6, 0));
        btns.setBackground(Color.WHITE);
        btns.setAlignmentX(Component.LEFT_ALIGNMENT);
        btns.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        btns.add(makeBtn("Add", LoginFrame.GOLD, () -> saveCourse(false)));
        btns.add(makeBtn("Update", new Color(34, 139, 84), () -> saveCourse(true)));
        btns.add(makeBtn("Delete", new Color(200, 50, 50), this::handleDeleteCourse));
        btns.add(makeBtn("Clear", new Color(110, 118, 130), this::clearCourseForm));
        form.add(btns);

        // Populate Course form when a table row is clicked
        styleTable(courseTable, () -> {
            int row = courseTable.getSelectedRow();
            selectedCourseID = (int) courseModel.getValueAt(row, 0);
            courseCodeField.setText(courseModel.getValueAt(row, 1).toString());
            courseNameField.setText(courseModel.getValueAt(row, 2).toString());
        });

        return wrapCard(form, courseTable);
    }

    // 6. RIGHT CARD: SECTION MANAGEMENT FORM & TABLE
    private JPanel buildSectionCard() {
        JPanel form = createForm("Section Management");
        addField(form, "Course", courseComboBox);
        addField(form, "Section Name (e.g., CS26-A)", sectionNameField);
        addField(form, "Class Schedule (e.g., MWF 8:00-9:30 AM)", scheduleField);

        // Add / Update / Clear buttons for sections
        JPanel btns = new JPanel(new GridLayout(1, 3, 6, 0));
        btns.setBackground(Color.WHITE);
        btns.setAlignmentX(Component.LEFT_ALIGNMENT);
        btns.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        btns.add(makeBtn("Add Section", LoginFrame.GOLD, () -> saveSection(false)));
        btns.add(makeBtn("Update Section", new Color(34, 139, 84), () -> saveSection(true)));
        btns.add(makeBtn("Clear", new Color(110, 118, 130), this::clearSectionForm));
        form.add(btns);

        // Populate Section form and match its Course in the dropdown when clicked
        styleTable(sectionTable, () -> {
            int row = sectionTable.getSelectedRow();
            selectedSectionID = (int) sectionModel.getValueAt(row, 0);
            String code = sectionModel.getValueAt(row, 1).toString();
            sectionNameField.setText(sectionModel.getValueAt(row, 2).toString());
            scheduleField.setText(sectionModel.getValueAt(row, 3).toString());

            for (int i = 0; i < courseComboBox.getItemCount(); i++) {
                if (courseComboBox.getItemAt(i).getCourseCode().equals(code)) {
                    courseComboBox.setSelectedIndex(i);
                    break;
                }
            }
        });

        return wrapCard(form, sectionTable);
    }

    // 7. EVENT HANDLERS (Save, Delete, and Clear actions for Courses & Sections)
    // Validates and saves a new or updated Course record
    private void saveCourse(boolean isUpdate) {
        if (isUpdate && selectedCourseID == -1) {
            msg("Select a course from the table first.");
            return;
        }
        String code = courseCodeField.getText().trim();
        String name = courseNameField.getText().trim();
        if (code.isEmpty() || name.isEmpty()) {
            msg("Enter both Course Code and Course Name.");
            return;
        }
        // Validates and saves a new or updated Course record with specific constraint messages
        Course c = new Course(isUpdate ? selectedCourseID : 0, code, name);
        String error = isUpdate ? c.updateCourse() : c.addCourse();
        if (error == null) {
            msg(isUpdate ? "Course updated!" : "Course added!");
            clearCourseForm();
            refreshAll();
        } else {
            msg(error);
        }
    }

    // Deletes the selected Course after confirmation
    private void handleDeleteCourse() {
        if (selectedCourseID == -1) {
            msg("Select a course from the table first.");
            return;
        }
        // Deletes the selected Course after confirmation and reports foreign-key blocks cleanly
        if (JOptionPane.showConfirmDialog(this, "Delete this course?", "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            String error = Course.deleteCourse(selectedCourseID);
            if (error == null) {
                msg("Course deleted.");
                clearCourseForm();
                refreshAll();
            } else {
                msg(error);
            }
        }
    }
    

    // Validates and saves a new or updated Section record
    private void saveSection(boolean isUpdate) {
        if (isUpdate && selectedSectionID == -1) {
            msg("Select a section from the table first.");
            return;
        }
        Course selected = (Course) courseComboBox.getSelectedItem();
        String secName = sectionNameField.getText().trim();
        String sched = scheduleField.getText().trim();
        if (selected == null || secName.isEmpty() || sched.isEmpty()) {
            msg("All section fields are required.");
            return;
        }
        Section s = new Section(isUpdate ? selectedSectionID : 0, selected.getCourseID(), secName, sched);
        if (isUpdate ? s.updateSection() : s.addSection()) {
            msg(isUpdate ? "Section updated!" : "Section added!");
            clearSectionForm();
            refreshAll();
        } else {
            msg("Failed to save section.");
        }
    }

    // Resets Course form fields and table selection
    private void clearCourseForm() {
        selectedCourseID = -1;
        courseCodeField.setText("");
        courseNameField.setText("");
        courseTable.clearSelection();
    }

    // Resets Section form fields and table selection
    private void clearSectionForm() {
        selectedSectionID = -1;
        sectionNameField.setText("");
        scheduleField.setText("");
        sectionTable.clearSelection();
    }

    // 8. UI STYLING & TABLE HELPERS
    private DefaultTableModel createModel(String... cols) {
        return new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    }

    private JPanel createForm(String heading) {
        JPanel form = new JPanel();
        form.setBackground(Color.WHITE);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        JLabel title = new JLabel(heading);
        title.setFont(new Font("SansSerif", Font.BOLD, 17));
        title.setForeground(LoginFrame.MAROON);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(title);
        form.add(Box.createVerticalStrut(12));
        return form;
    }

    private void addField(JPanel form, String labelText, JComponent input) {
        JLabel l = new JLabel(labelText);
        l.setFont(new Font("SansSerif", Font.BOLD, 12));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        input.setFont(new Font("SansSerif", Font.PLAIN, 13));
        input.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        input.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(l);
        form.add(input);
        form.add(Box.createVerticalStrut(10));
    }

    private JButton makeBtn(String text, Color bg, Runnable action) {
        JButton b = new JButton(text);
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFont(new Font("SansSerif", Font.BOLD, 12));
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.addActionListener(e -> action.run());
        return b;
    }

    private void styleTable(JTable table, Runnable onSelect) {
        table.setRowHeight(26);
        table.setFont(new Font("SansSerif", Font.PLAIN, 12));
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        table.getTableHeader().setBackground(LoginFrame.MAROON);
        table.getTableHeader().setForeground(Color.WHITE);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        hideIdColumn(table);
        table.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (table.getSelectedRow() >= 0) onSelect.run();
            }
        });
    }

    private void hideIdColumn(JTable table) {
        table.getColumnModel().getColumn(0).setMinWidth(0);
        table.getColumnModel().getColumn(0).setMaxWidth(0);
        table.getColumnModel().getColumn(0).setPreferredWidth(0);
    }

    private JPanel wrapCard(JPanel form, JTable table) {
        JPanel card = new JPanel(new BorderLayout(0, 12));
        card.setBackground(Color.WHITE);
        card.setBorder(new EmptyBorder(18, 18, 18, 18));
        card.add(form, BorderLayout.NORTH);
        card.add(new JScrollPane(table), BorderLayout.CENTER);
        return card;
    }

    private void msg(String text) {
        JOptionPane.showMessageDialog(this, text);
    }
}
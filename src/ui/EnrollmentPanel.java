package ui;

//IMPORTS (AWT/Swing UI components, Event Listeners, Dates, and Model classes)
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import model.Enrollment;
import model.Section;
import model.Student;

public class EnrollmentPanel extends JPanel {

    //STATE VARIABLES & BACKING LISTS (Cached dropdown objects and selected row ID)
    private List<Student> studentList = new ArrayList<>();
    private List<Section> sectionList = new ArrayList<>();
    private int selectedEnrollmentID = -1;

    //FORM INPUT & SEARCH COMPONENTS
    private JComboBox<String> studentBox = new JComboBox<>();
    private JComboBox<String> sectionBox = new JComboBox<>();
    private JTextField academicYearField = new JTextField("2026-2027");
    private JTextField dateField = new JTextField(LocalDate.now().toString());
    private JComboBox<String> statusBox = new JComboBox<>(new String[]{"Enrolled", "Pending", "Dropped"});
    private JTextField searchField = new JTextField();

    //TABLE MODEL & JTABLE CONFIGURATION (Read-only cells; ID hidden later)
    private DefaultTableModel tableModel = new DefaultTableModel(
        new String[]{"ID", "Student", "Course & Section", "Academic Year", "Date", "Status"}, 0
    ) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private JTable enrollmentTable = new JTable(tableModel);

    //CONSTRUCTOR (Initializes layout, form/table panels, initial data, and tab-switch refresh)
    public EnrollmentPanel() {
        setLayout(new BorderLayout(16, 16));
        setBackground(LoginFrame.LIGHT);
        setBorder(new EmptyBorder(18, 20, 18, 20));

        // Attach left transaction form and right enrollment records table
        add(buildFormPanel(), BorderLayout.WEST);
        add(buildTablePanel(), BorderLayout.CENTER);

        // Populate dropdowns and load existing enrollment records from MySQL
        loadDropdowns();
        loadTable(Enrollment.viewEnrollment());

        // Automatically refresh student/section lists whenever the user clicks this tab
        addComponentListener(new ComponentAdapter() {
            @Override public void componentShown(ComponentEvent e) {
                loadDropdowns();
                loadTable(Enrollment.viewEnrollment());
            }
        });
    }

    //DROPDOWN LOADER (Fetches active students and available sections into JComboBoxes)
    private void loadDropdowns() {
        studentBox.removeAllItems();
        studentList = Student.viewStudent();
        for (Student s : studentList) {
            studentBox.addItem(s.getStudentNumber() + " - " + s.getName());
        }

        sectionBox.removeAllItems();
        sectionList = Section.viewSections();
        for (Section sec : sectionList) {
            sectionBox.addItem(sec.getCourseCode() + " - " + sec.getSectionName());
        }
    }

    //LEFT PANEL: ENROLLMENT TRANSACTION FORM & ACTION BUTTONS
    private JPanel buildFormPanel() {
        JPanel form = cardPanel();
        form.setPreferredSize(new Dimension(320, 0));
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

        // Form section heading
        JLabel title = new JLabel("Enrollment Transaction");
        title.setFont(new Font("SansSerif", Font.BOLD, 17));
        title.setForeground(LoginFrame.MAROON);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Input fields for student selection, section, academic year, date, and status
        form.add(title);
        form.add(Box.createVerticalStrut(16));
        addField(form, "Student", studentBox);
        addField(form, "Course & Section", sectionBox);
        addField(form, "Academic Year", academicYearField);
        addField(form, "Enrollment Date (YYYY-MM-DD)", dateField);
        addField(form, "Status", statusBox);
        form.add(Box.createVerticalStrut(10));

        // Action buttons for creating, updating, and clearing enrollment transactions
        addFullBtn(form, "Enroll Student", LoginFrame.GOLD, () -> saveEnrollment(false));
        addFullBtn(form, "Update Selected", new Color(34, 139, 84), () -> saveEnrollment(true));
        addFullBtn(form, "Clear Form", new Color(110, 118, 130), this::clearForm);

        return form;
    }

    //RIGHT PANEL: SEARCH BAR & ENROLLMENT RECORDS DATA TABLE
    private JPanel buildTablePanel() {
        JPanel panel = cardPanel();
        panel.setLayout(new BorderLayout(0, 12));

        // Table styling, hiding internal ID column, and row click selection listener
        enrollmentTable.setRowHeight(28);
        enrollmentTable.setFont(new Font("SansSerif", Font.PLAIN, 13));
        enrollmentTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
        enrollmentTable.getTableHeader().setBackground(LoginFrame.MAROON);
        enrollmentTable.getTableHeader().setForeground(Color.WHITE);
        enrollmentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        hideIdColumn(enrollmentTable);

        enrollmentTable.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { fillFormFromSelectedRow(); }
        });

        // Search input and Search / Reset buttons
        searchField.setFont(new Font("SansSerif", Font.PLAIN, 14));
        JButton searchBtn = makeBtn("Search", LoginFrame.GOLD, 13, () -> {
            String kw = searchField.getText().trim();
            loadTable(kw.isEmpty() ? Enrollment.viewEnrollment() : Enrollment.searchEnrollments(kw));
        });
        JButton resetBtn = makeBtn("Reset", new Color(110, 118, 130), 13, () -> {
            searchField.setText("");
            loadDropdowns();
            loadTable(Enrollment.viewEnrollment());
        });

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        actions.setBackground(Color.WHITE);
        actions.add(searchBtn);
        actions.add(resetBtn);

        // Top search bar layout
        JPanel topBar = new JPanel(new BorderLayout(8, 0));
        topBar.setBackground(Color.WHITE);
        topBar.add(new JLabel("Search Enrollment: "), BorderLayout.WEST);
        topBar.add(searchField, BorderLayout.CENTER);
        topBar.add(actions, BorderLayout.EAST);

        panel.add(topBar, BorderLayout.NORTH);
        panel.add(new JScrollPane(enrollmentTable), BorderLayout.CENTER);
        return panel;
    }

    //DATA & EVENT HANDLERS (Table selection, Load, Enroll/Update, Clear)

    // Copies data from the clicked JTable row into the left form controls
    private void fillFormFromSelectedRow() {
        int row = enrollmentTable.getSelectedRow();
        if (row < 0) return;

        selectedEnrollmentID = (int) tableModel.getValueAt(row, 0);
        studentBox.setSelectedItem(tableModel.getValueAt(row, 1).toString());
        sectionBox.setSelectedItem(tableModel.getValueAt(row, 2).toString());
        academicYearField.setText(tableModel.getValueAt(row, 3).toString());
        dateField.setText(tableModel.getValueAt(row, 4).toString());
        statusBox.setSelectedItem(tableModel.getValueAt(row, 5).toString());
    }

    // Clears and repopulates the JTable with a list of Enrollment objects
    private void loadTable(List<Enrollment> enrollments) {
        tableModel.setRowCount(0);
        for (Enrollment e : enrollments) {
            tableModel.addRow(new Object[]{
                e.getEnrollmentID(),
                e.getStudentName(),
                e.getSectionName(),
                e.getAcademicYear(),
                e.getEnrollmentDate(),
                e.getStatus()
            });
        }
    }

    // Validates input and either inserts a new enrollment or updates the selected record
    private void saveEnrollment(boolean isUpdate) {
        if (isUpdate && selectedEnrollmentID == -1) {
            msg("Select an enrollment row from the table first.");
            return;
        }

        int studentIndex = studentBox.getSelectedIndex();
        int sectionIndex = sectionBox.getSelectedIndex();
        String acadYear = academicYearField.getText().trim();
        String date = dateField.getText().trim();
        String status = statusBox.getSelectedItem().toString();

        if (studentIndex < 0 || sectionIndex < 0 || acadYear.isEmpty() || date.isEmpty()) {
            msg("Please complete all enrollment fields.");
            return;
        }

        // Validate YYYY-MM-DD date format before sending to MySQL
        try {
            LocalDate.parse(date);
        } catch (DateTimeParseException ex) {
            msg("Invalid Enrollment Date. Please use YYYY-MM-DD format (e.g., 2026-12-17).");
            return;
        }

        // Map selected dropdown indices back to database student_id and section_id
        int studentID = studentList.get(studentIndex).getStudentID();
        int sectionID = sectionList.get(sectionIndex).getSectionID();

        Enrollment en = new Enrollment(
            isUpdate ? selectedEnrollmentID : 0,
            studentID,
            sectionID,
            acadYear,
            date,
            status
        );

        String error = isUpdate ? en.updateStatus() : en.enrollStudent();
        if (error == null) {
            msg(isUpdate ? "Enrollment updated successfully!" : "Student enrolled successfully!");
            clearForm();
            loadTable(Enrollment.viewEnrollment());
        } else {
            msg(error);
        }
    }

    // Resets form fields to default values and clears table selection
    private void clearForm() {
        selectedEnrollmentID = -1;
        academicYearField.setText("2026-2027");
        dateField.setText(LocalDate.now().toString());
        statusBox.setSelectedIndex(0);
        enrollmentTable.clearSelection();
    }

    //UI STYLING & UTILITY HELPERS

    // Creates a white card-style JPanel with inner padding
    private JPanel cardPanel() {
        JPanel p = new JPanel();
        p.setBackground(Color.WHITE);
        p.setBorder(new EmptyBorder(20, 20, 20, 20));
        return p;
    }

    // Adds a bold label and standardized input field to a vertical form panel
    private void addField(JPanel panel, String text, JComponent input) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.BOLD, 12));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        input.setFont(new Font("SansSerif", Font.PLAIN, 14));
        input.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        input.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(label);
        panel.add(input);
        panel.add(Box.createVerticalStrut(10));
    }

    // Builds a styled flat button with a click listener
    private JButton makeBtn(String text, Color bg, int size, Runnable action) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("SansSerif", Font.BOLD, size));
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.addActionListener(e -> action.run());
        return btn;
    }

    // Builds a full-width button for the sidebar form panel
    private void addFullBtn(JPanel panel, String text, Color bg, Runnable action) {
        JButton btn = makeBtn(text, bg, 13, action);
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        panel.add(btn);
        panel.add(Box.createVerticalStrut(8));
    }

    // Displays a standard popup alert dialog
    private void msg(String text) {
        JOptionPane.showMessageDialog(this, text);
    }

    // Hides column 0 (internal database enrollment_id) while keeping it accessible in tableModel
    private void hideIdColumn(JTable table) {
        table.getColumnModel().getColumn(0).setMinWidth(0);
        table.getColumnModel().getColumn(0).setMaxWidth(0);
        table.getColumnModel().getColumn(0).setPreferredWidth(0);
    }
}
package ui;

//IMPORTS (AWT/Swing UI components, Event Listeners, and Model classes)
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import model.Student;
import model.User;


public class DashboardFrame extends JFrame {

    //SESSION & STATE VARIABLES (Logged-in user and selected table row)
    private final User currentUser;
    private int selectedStudentID = -1;

    ////FORM INPUT & SEARCH COMPONENTS
    private JTextField studentNumberField = new JTextField();
    private JTextField nameField = new JTextField();
    private JTextField addressField = new JTextField();
    private JComboBox<Integer> yearLevelBox = new JComboBox<>(new Integer[]{1, 2, 3, 4});
    private JTextField searchField = new JTextField();

    //TABLE MODEL & JTABLE CONFIGURATION (Read-only cells; ID hidden later)
    private DefaultTableModel tableModel = new DefaultTableModel(new String[]{"ID", "Student Number", "Name", "Address", "Year"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private JTable studentTable = new JTable(tableModel);
    
    //CONSTRUCTOR (Initializes window properties, layout, and initial data)
    public DashboardFrame(User user) {
        this.currentUser = user;

        //// Main JFrame window setup
        setTitle("Student Enrollment Management System - Dashboard");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1020, 620);
        setLocationRelativeTo(null);

        
        JPanel body = new JPanel(new BorderLayout(16, 16));
        body.setBackground(LoginFrame.LIGHT);
        body.setBorder(new EmptyBorder(18, 20, 18, 20));
        body.add(buildFormPanel(), BorderLayout.WEST);
        body.add(buildTablePanel(), BorderLayout.CENTER);

        // --- INSERTED: Tabbed container for Student Profiles and Courses & Sections ---
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("SansSerif", Font.BOLD, 13));
        tabs.addTab("Student Profiles", body);

        if (currentUser.isAdmin()) {
            tabs.addTab("Courses & Sections", new CourseSectionPanel());
        }

        tabs.addTab("Enrollments", new EnrollmentPanel());
        
        // Attach top navigation header and main content body to the frame
        add(buildHeader(), BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);

        // Load active students from MySQL and auto-generate next Student Number
        loadStudents(Student.viewStudent());
        studentNumberField.setText(Student.generateStudentNumber());
    }

    //TOP HEADER BAR (System title, active user role display, and Logout)
    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(LoginFrame.MAROON);
        header.setBorder(new EmptyBorder(14, 24, 14, 24));

        // Left: Application title
        JLabel title = new JLabel("Student Enrollment Management System");
        title.setFont(new Font("SansSerif", Font.BOLD, 19));
        title.setForeground(Color.WHITE);

        // Right: Current logged-in user label and Logout button
        JLabel userLabel = new JLabel("Logged in: " + currentUser.getUsername() + " (" + currentUser.getRole() + ")");
        userLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        userLabel.setForeground(new Color(200, 215, 245));

        JButton logoutBtn = makeBtn("Logout", new Color(210, 55, 55), 12, () -> {
            currentUser.logout();
            dispose();
            new LoginFrame().setVisible(true);
        });

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        right.setOpaque(false);
        right.add(userLabel);
        right.add(logoutBtn);

        header.add(title, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    //LEFT PANEL: STUDENT PROFILE FORM & ROLE-BASED ACTION BUTTONS
    private JPanel buildFormPanel() {
        JPanel form = cardPanel();
        form.setPreferredSize(new Dimension(310, 0));
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

        // Form section heading
        JLabel title = new JLabel("Student Information");
        title.setFont(new Font("SansSerif", Font.BOLD, 17));
        title.setForeground(LoginFrame.MAROON);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Input fields for student details
        form.add(title);
        form.add(Box.createVerticalStrut(16));
        addField(form, "Student Number", studentNumberField);
        addField(form, "Full Name", nameField);
        addField(form, "Address", addressField);
        addField(form, "Year Level", yearLevelBox);
        form.add(Box.createVerticalStrut(10));

        // CRUD action buttons (Archive is restricted to Administrators only)
        addFullBtn(form, "Add Student", LoginFrame.GOLD, () -> saveStudent(false));
        addFullBtn(form, "Update Selected", new Color(34, 139, 84), () -> saveStudent(true));
        if (currentUser.isAdmin()) {
            addFullBtn(form, "Archive Selected", new Color(200, 50, 50), this::handleArchive);
        }
        addFullBtn(form, "Clear Form", new Color(110, 118, 130), this::clearForm);

        return form;
    }
    
    //RIGHT PANEL: SEARCH BAR & ACTIVE STUDENTS DATA TABLE
    private JPanel buildTablePanel() {
        JPanel panel = cardPanel();
        panel.setLayout(new BorderLayout(0, 12));

        // Initial table styling and hiding the internal primary key (ID) column
        studentTable.setRowHeight(28);
        studentTable.setFont(new Font("SansSerif", Font.PLAIN, 13));
        studentTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
        studentTable.getTableHeader().setBackground(LoginFrame.MAROON);
        studentTable.getTableHeader().setForeground(Color.WHITE);
        studentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        hideIdColumn(studentTable);

        // Search input and Search / Reset buttons
        searchField.setFont(new Font("SansSerif", Font.PLAIN, 14));
        JButton searchBtn = makeBtn("Search", LoginFrame.GOLD, 13, () -> {
            String kw = searchField.getText().trim();
            loadStudents(kw.isEmpty() ? Student.viewStudent() : Student.searchStudents(kw));
        });
        JButton resetBtn = makeBtn("Reset", new Color(110, 118, 130), 13, () -> {
            searchField.setText("");
            loadStudents(Student.viewStudent());
        });

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        actions.setBackground(Color.WHITE);
        actions.add(searchBtn);
        actions.add(resetBtn);

        // Top search bar layout
        JPanel topBar = new JPanel(new BorderLayout(8, 0));
        topBar.setBackground(Color.WHITE);
        topBar.add(new JLabel("Search Student: "), BorderLayout.WEST);
        topBar.add(searchField, BorderLayout.CENTER);
        topBar.add(actions, BorderLayout.EAST);

        // Table row click listener to populate the form when a student is selected
        studentTable.setRowHeight(28);
        studentTable.setFont(new Font("SansSerif", Font.PLAIN, 13));
        studentTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
        studentTable.getTableHeader().setBackground(LoginFrame.MAROON);
        studentTable.getTableHeader().setForeground(Color.WHITE);
        studentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        studentTable.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { fillFormFromSelectedRow(); }
        });

        panel.add(topBar, BorderLayout.NORTH);
        panel.add(new JScrollPane(studentTable), BorderLayout.CENTER);
        return panel;
    }
    //DATA & EVENT HANDLERS (Table selection, Load, Add/Update, Archive)
    // Copies data from the clicked JTable row into the left form fields
    private void fillFormFromSelectedRow() {
        int row = studentTable.getSelectedRow();
        if (row < 0) return;
        selectedStudentID = (int) tableModel.getValueAt(row, 0);
        studentNumberField.setText(tableModel.getValueAt(row, 1).toString());
        nameField.setText(tableModel.getValueAt(row, 2).toString());
        addressField.setText(String.valueOf(tableModel.getValueAt(row, 3)));
        yearLevelBox.setSelectedItem(tableModel.getValueAt(row, 4));
    }

    // Clears and repopulates the JTable with a list of Student objects
    private void loadStudents(List<Student> students) {
        tableModel.setRowCount(0);
        for (Student s : students) {
            tableModel.addRow(new Object[]{s.getStudentID(), s.getStudentNumber(), s.getName(), s.getAddress(), s.getYearLevel()});
        }
    }

    // Validates input and either inserts a new student or updates the selected record
    private void saveStudent(boolean isUpdate) {
        if (isUpdate && selectedStudentID == -1) {
            msg("Select a student row from the table first.");
            return;
        }
        String studNum = studentNumberField.getText().trim();
        String name = nameField.getText().trim();
        String address = addressField.getText().trim();
        int year = (Integer) yearLevelBox.getSelectedItem();

        if (studNum.isEmpty() || name.isEmpty() || address.isEmpty()) {
            msg("Please fill in Student Number, Name, and Address.");
            return;
        }

        // Validates input and displays specific duplicate-number or save error popups
        Student student = new Student(isUpdate ? selectedStudentID : 0, 0, studNum, name, address, year);
        String error = isUpdate ? student.updateStudent() : student.addStudent();
        if (error == null) {
            msg(isUpdate ? "Student updated successfully!" : "Student enrolled successfully!");
            clearForm();
            loadStudents(Student.viewStudent());
        } else {
            msg(error);
        }
    }

    // Soft-deletes (archives) the selected student record after confirmation (Admin only)
    private void handleArchive() {
        if (selectedStudentID == -1) {
            msg("Select a student row from the table first.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Archive this student record? It will be hidden from the list.",
                "Confirm Archive", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION && Student.archiveStudent(selectedStudentID)) {
            msg("Student archived.");
            clearForm();
            loadStudents(Student.viewStudent());
        }
    }

    // Resets all input fields, generates a new Student Number, and clears table selection
    private void clearForm() {
        selectedStudentID = -1;
        studentNumberField.setText(Student.generateStudentNumber());
        nameField.setText("");
        addressField.setText("");
        yearLevelBox.setSelectedIndex(0);
        studentTable.clearSelection();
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

    // Hides column 0 (internal database student_id) from visual display while keeping it accessible in tableModel
    private void hideIdColumn(JTable table) {
        table.getColumnModel().getColumn(0).setMinWidth(0);
        table.getColumnModel().getColumn(0).setMaxWidth(0);
        table.getColumnModel().getColumn(0).setPreferredWidth(0);
    }
}

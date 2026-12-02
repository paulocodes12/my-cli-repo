package ui;

import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import model.Enrollment;
import model.Section;
import model.Student;

public class EnrollmentPanel extends JPanel {

    private List<Student> studentList = new ArrayList<>();
    private List<Section> sectionList = new ArrayList<>();
    private int selectedEnrollmentID = -1;

    private JComboBox<String> studentBox = new JComboBox<>();
    private JComboBox<String> sectionBox = new JComboBox<>();
    private JTextField academicYearField = new JTextField("2026-2027");
    private JTextField dateField = new JTextField(LocalDate.now().toString());
    private JComboBox<String> statusBox = new JComboBox<>(new String[]{"Enrolled", "Pending", "Dropped"});
    private JTextField searchField = new JTextField();

    private DefaultTableModel tableModel = new DefaultTableModel(
        new String[]{"ID", "Student", "Course & Section", "Academic Year", "Date", "Status"}, 0
    ) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private JTable enrollmentTable = new JTable(tableModel);

    public EnrollmentPanel() {
        setLayout(new BorderLayout(16, 16));
        setBackground(LoginFrame.LIGHT);
        setBorder(new EmptyBorder(18, 20, 18, 20));

        add(buildFormPanel(), BorderLayout.WEST);
        add(buildTablePanel(), BorderLayout.CENTER);

        loadDropdowns();
        loadTable(Enrollment.viewEnrollment());

        addComponentListener(new ComponentAdapter() {
            @Override public void componentShown(ComponentEvent e) {
                loadDropdowns();
                loadTable(Enrollment.viewEnrollment());
            }
        });
    }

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

    private JPanel buildFormPanel() {
        JPanel form = cardPanel();
        form.setPreferredSize(new Dimension(320, 0));
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Enrollment Transaction");
        title.setFont(new Font("SansSerif", Font.BOLD, 17));
        title.setForeground(LoginFrame.NAVY);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        form.add(title);
        form.add(Box.createVerticalStrut(16));
        addField(form, "Student", studentBox);
        addField(form, "Course & Section", sectionBox);
        addField(form, "Academic Year", academicYearField);
        addField(form, "Enrollment Date (YYYY-MM-DD)", dateField);
        addField(form, "Status", statusBox);
        form.add(Box.createVerticalStrut(10));

        addFullBtn(form, "Enroll Student", LoginFrame.BLUE, () -> saveEnrollment(false));
        addFullBtn(form, "Update Selected", new Color(34, 139, 84), () -> saveEnrollment(true));
        addFullBtn(form, "Clear Form", new Color(110, 118, 130), this::clearForm);

        return form;
    }

    private JPanel buildTablePanel() {
        JPanel panel = cardPanel();
        panel.setLayout(new BorderLayout(0, 12));

        enrollmentTable.setRowHeight(28);
        enrollmentTable.setFont(new Font("SansSerif", Font.PLAIN, 13));
        enrollmentTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
        enrollmentTable.getTableHeader().setBackground(LoginFrame.NAVY);
        enrollmentTable.getTableHeader().setForeground(Color.WHITE);
        enrollmentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        hideIdColumn(enrollmentTable);

        enrollmentTable.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { fillFormFromSelectedRow(); }
        });

        searchField.setFont(new Font("SansSerif", Font.PLAIN, 14));
        JButton searchBtn = makeBtn("Search", LoginFrame.BLUE, 13, () -> {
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

        JPanel topBar = new JPanel(new BorderLayout(8, 0));
        topBar.setBackground(Color.WHITE);
        topBar.add(new JLabel("Search Enrollment: "), BorderLayout.WEST);
        topBar.add(searchField, BorderLayout.CENTER);
        topBar.add(actions, BorderLayout.EAST);

        panel.add(topBar, BorderLayout.NORTH);
        panel.add(new JScrollPane(enrollmentTable), BorderLayout.CENTER);
        return panel;
    }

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

        if (isUpdate ? en.updateStatus() : en.enrollStudent()) {
            msg(isUpdate ? "Enrollment updated successfully!" : "Student enrolled successfully!");
            clearForm();
            loadTable(Enrollment.viewEnrollment());
        } else {
            msg("Failed to save enrollment. Ensure date format is YYYY-MM-DD.");
        }
    }

    private void clearForm() {
        selectedEnrollmentID = -1;
        academicYearField.setText("2026-2027");
        dateField.setText(LocalDate.now().toString());
        statusBox.setSelectedIndex(0);
        enrollmentTable.clearSelection();
    }

    private JPanel cardPanel() {
        JPanel p = new JPanel();
        p.setBackground(Color.WHITE);
        p.setBorder(new EmptyBorder(20, 20, 20, 20));
        return p;
    }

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

    private void addFullBtn(JPanel panel, String text, Color bg, Runnable action) {
        JButton btn = makeBtn(text, bg, 13, action);
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        panel.add(btn);
        panel.add(Box.createVerticalStrut(8));
    }

    private void msg(String text) {
        JOptionPane.showMessageDialog(this, text);
    }

    private void hideIdColumn(JTable table) {
        table.getColumnModel().getColumn(0).setMinWidth(0);
        table.getColumnModel().getColumn(0).setMaxWidth(0);
        table.getColumnModel().getColumn(0).setPreferredWidth(0);
    }
}

package ui;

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

    private final User currentUser;
    private int selectedStudentID = -1;

    private JTextField studentNumberField = new JTextField();
    private JTextField nameField = new JTextField();
    private JTextField addressField = new JTextField();
    private JComboBox<Integer> yearLevelBox = new JComboBox<>(new Integer[]{1, 2, 3, 4});
    private JTextField searchField = new JTextField();

    private DefaultTableModel tableModel = new DefaultTableModel(new String[]{"ID", "Student Number", "Name", "Address", "Year"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private JTable studentTable = new JTable(tableModel);

    public DashboardFrame(User user) {
        this.currentUser = user;

        setTitle("Student Enrollment Management System - Dashboard");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1020, 620);
        setLocationRelativeTo(null);

        JPanel body = new JPanel(new BorderLayout(16, 16));
        body.setBackground(LoginFrame.LIGHT);
        body.setBorder(new EmptyBorder(18, 20, 18, 20));
        body.add(buildFormPanel(), BorderLayout.WEST);
        body.add(buildTablePanel(), BorderLayout.CENTER);

        add(buildHeader(), BorderLayout.NORTH);
        add(body, BorderLayout.CENTER);

        loadStudents(Student.viewStudent());
        studentNumberField.setText(Student.generateStudentNumber());
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(LoginFrame.NAVY);
        header.setBorder(new EmptyBorder(14, 24, 14, 24));

        JLabel title = new JLabel("Student Enrollment Management System");
        title.setFont(new Font("SansSerif", Font.BOLD, 19));
        title.setForeground(Color.WHITE);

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

    private JPanel buildFormPanel() {
        JPanel form = cardPanel();
        form.setPreferredSize(new Dimension(310, 0));
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Student Information");
        title.setFont(new Font("SansSerif", Font.BOLD, 17));
        title.setForeground(LoginFrame.NAVY);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        form.add(title);
        form.add(Box.createVerticalStrut(16));
        addField(form, "Student Number", studentNumberField);
        addField(form, "Full Name", nameField);
        addField(form, "Address", addressField);
        addField(form, "Year Level", yearLevelBox);
        form.add(Box.createVerticalStrut(10));

        addFullBtn(form, "Add Student", LoginFrame.BLUE, () -> saveStudent(false));
        addFullBtn(form, "Update Selected", new Color(34, 139, 84), () -> saveStudent(true));
        if (currentUser.isAdmin()) {
            addFullBtn(form, "Archive Selected", new Color(200, 50, 50), this::handleArchive);
        }
        addFullBtn(form, "Clear Form", new Color(110, 118, 130), this::clearForm);

        return form;
    }

    private JPanel buildTablePanel() {
        JPanel panel = cardPanel();
        panel.setLayout(new BorderLayout(0, 12));

        studentTable.setRowHeight(28);
        studentTable.setFont(new Font("SansSerif", Font.PLAIN, 13));
        studentTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
        studentTable.getTableHeader().setBackground(LoginFrame.NAVY);
        studentTable.getTableHeader().setForeground(Color.WHITE);
        studentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        hideIdColumn(studentTable); // <-- Add this line

        searchField.setFont(new Font("SansSerif", Font.PLAIN, 14));
        JButton searchBtn = makeBtn("Search", LoginFrame.BLUE, 13, () -> {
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

        JPanel topBar = new JPanel(new BorderLayout(8, 0));
        topBar.setBackground(Color.WHITE);
        topBar.add(new JLabel("Search Student: "), BorderLayout.WEST);
        topBar.add(searchField, BorderLayout.CENTER);
        topBar.add(actions, BorderLayout.EAST);

        studentTable.setRowHeight(28);
        studentTable.setFont(new Font("SansSerif", Font.PLAIN, 13));
        studentTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
        studentTable.getTableHeader().setBackground(LoginFrame.NAVY);
        studentTable.getTableHeader().setForeground(Color.WHITE);
        studentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        studentTable.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { fillFormFromSelectedRow(); }
        });

        panel.add(topBar, BorderLayout.NORTH);
        panel.add(new JScrollPane(studentTable), BorderLayout.CENTER);
        return panel;
    }

    private void fillFormFromSelectedRow() {
        int row = studentTable.getSelectedRow();
        if (row < 0) return;
        selectedStudentID = (int) tableModel.getValueAt(row, 0);
        studentNumberField.setText(tableModel.getValueAt(row, 1).toString());
        nameField.setText(tableModel.getValueAt(row, 2).toString());
        addressField.setText(String.valueOf(tableModel.getValueAt(row, 3)));
        yearLevelBox.setSelectedItem(tableModel.getValueAt(row, 4));
    }

    private void loadStudents(List<Student> students) {
        tableModel.setRowCount(0);
        for (Student s : students) {
            tableModel.addRow(new Object[]{s.getStudentID(), s.getStudentNumber(), s.getName(), s.getAddress(), s.getYearLevel()});
        }
    }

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

        Student student = new Student(isUpdate ? selectedStudentID : 0, 0, studNum, name, address, year);
        if (isUpdate ? student.updateStudent() : student.addStudent()) {
            msg(isUpdate ? "Student updated successfully!" : "Student enrolled successfully!");
            clearForm();
            loadStudents(Student.viewStudent());
        } else {
            msg("Failed to save student. Check if Student Number already exists.");
        }
    }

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

    private void clearForm() {
        selectedStudentID = -1;
        studentNumberField.setText(Student.generateStudentNumber());
        nameField.setText("");
        addressField.setText("");
        yearLevelBox.setSelectedIndex(0);
        studentTable.clearSelection();
    }

    // --- Helpers ---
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
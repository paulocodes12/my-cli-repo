package ui;

//IMPORTS (AWT/Swing UI components and User authentication model)
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import model.User;

// The first window of the system: the Login screen.
public class LoginFrame extends JFrame {

    //THEME COLOR CONSTANTS (Shared across LoginFrame and Dashboard panels)
    static final Color MAROON = new Color(25, 42, 86);
    static final Color GOLD = new Color(52, 120, 246);
    static final Color LIGHT = new Color(245, 247, 251);

    //LOGIN FORM INPUT & FEEDBACK COMPONENTS
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JLabel messageLabel;

    //CONSTRUCTOR (Sets up main window dimensions, split layout, and panels)
    public LoginFrame() {
        setTitle("Student Enrollment Management System - Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(780, 460);
        setLocationRelativeTo(null);   // center on screen
        setResizable(false);
        setLayout(new GridLayout(1, 2));

        // Split screen: Left branding panel + Right login form panel
        add(buildLeftPanel());
        add(buildRightPanel());
    }

    // LEFT PANEL: SYSTEM BRANDING & SCHOOL HEADER
    private JPanel buildLeftPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(MAROON);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(110, 30, 30, 30));

        //// System title, proposal label, and institution name
        JLabel title = new JLabel("<html><div style='text-align:center'>Student Enrollment<br>Management System</div></html>");
        title.setFont(new Font("SansSerif", Font.BOLD, 26));
        title.setHorizontalAlignment(SwingConstants.CENTER);
        title.setForeground(Color.WHITE);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Proposal 01");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 15));
        subtitle.setForeground(new Color(180, 195, 230));
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel school = new JLabel("UM Tagum College");
        school.setFont(new Font("SansSerif", Font.PLAIN, 13));
        school.setForeground(new Color(180, 195, 230));
        school.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(title);
        panel.add(Box.createVerticalStrut(15));
        panel.add(subtitle);
        panel.add(Box.createVerticalStrut(5));
        panel.add(school);
        return panel;
    }

    // RIGHT PANEL: CREDENTIALS FORM, LOGIN BUTTON & ERROR DISPLAY
    private JPanel buildRightPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(Color.WHITE);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(80, 50, 30, 50));

        // Welcome heading and instructions
        JLabel heading = new JLabel("Welcome back");
        heading.setFont(new Font("SansSerif", Font.BOLD, 24));
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel hint = new JLabel("Please log in to continue");
        hint.setForeground(Color.GRAY);
        hint.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Username and password input fields
        usernameField = new JTextField();
        passwordField = new JPasswordField();
        styleField(usernameField);
        styleField(passwordField);

        // Login button with Enter-key shortcut
        JButton loginButton = new JButton("Login");
        loginButton.setBackground(GOLD);
        loginButton.setForeground(Color.WHITE);
        loginButton.setFont(new Font("SansSerif", Font.BOLD, 15));
        loginButton.setOpaque(true);
        loginButton.setBorderPainted(false);
        loginButton.setFocusPainted(false);
        loginButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        loginButton.addActionListener(e -> doLogin());
        getRootPane().setDefaultButton(loginButton);   // pressing Enter clicks Login

        // Validation / authentication error message label
        messageLabel = new JLabel(" ");
        messageLabel.setForeground(new Color(200, 40, 40));
        messageLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Assemble all components vertically inside the form panel
        panel.add(heading);
        panel.add(Box.createVerticalStrut(4));
        panel.add(hint);
        panel.add(Box.createVerticalStrut(25));
        panel.add(makeLabel("Username"));
        panel.add(usernameField);
        panel.add(Box.createVerticalStrut(12));
        panel.add(makeLabel("Password"));
        panel.add(passwordField);
        panel.add(Box.createVerticalStrut(20));
        panel.add(loginButton);
        panel.add(Box.createVerticalStrut(10));
        panel.add(messageLabel);
        return panel;
    }
    
    //UI STYLING HELPERS (Consistent label and text field formatting)
    private JLabel makeLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.BOLD, 12));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private void styleField(JTextField field) {
        field.setFont(new Font("SansSerif", Font.PLAIN, 15));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    // AUTHENTICATION HANDLER (Validates credentials and opens Dashboard)
    private void doLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        // Check for empty fields before querying the database
        if (username.isEmpty() || password.isEmpty()) {
            messageLabel.setText("Please type your username and password.");
            return;
        }

        // Authenticate against MySQL users table and open DashboardFrame on success
        User user = new User();            // uses the User class from User.java
        if (user.login(username, password)) {
          dispose();
            new DashboardFrame(user).setVisible(true);
        } else {
            messageLabel.setText("Wrong username or password.");
            passwordField.setText("");
        }
    }

    //APPLICATION ENTRY POINT (Launches LoginFrame on the Swing EDT)
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}

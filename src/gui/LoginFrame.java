package gui;

import models.Role;
import models.User;
import services.AuthService;
import services.TripService;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

public class LoginFrame extends JFrame {
    private AuthService authService;
    private TripService tripService;
    private JTextField emailField;
    private JPasswordField passwordField;

    public LoginFrame(AuthService authService, TripService tripService) {
        this.authService = authService;
        this.tripService = tripService;

        setTitle("Trip Management System — Login");
        setSize(480, 520);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        getContentPane().setBackground(UIUtils.BG_DARK);
        setLayout(new BorderLayout());

        // ── Top header gradient bar ──────────────────────────────────────────
        JPanel headerPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, new Color(0, 60, 100),
                        getWidth(), 0, new Color(0, 10, 30));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        headerPanel.setPreferredSize(new Dimension(480, 100));
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setBorder(new EmptyBorder(22, 30, 22, 30));

        JLabel appTitle = new JLabel("✈  TRIP MANAGEMENT SYSTEM");
        appTitle.setFont(new Font("Segoe UI", Font.BOLD, 17));
        appTitle.setForeground(UIUtils.NEON_CYAN);
        appTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel appSub = new JLabel("University Excursion & Logistics Portal");
        appSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        appSub.setForeground(UIUtils.TEXT_SECONDARY);
        appSub.setAlignmentX(Component.LEFT_ALIGNMENT);

        headerPanel.add(appTitle);
        headerPanel.add(Box.createRigidArea(new Dimension(0, 6)));
        headerPanel.add(appSub);
        add(headerPanel, BorderLayout.NORTH);

        // ── Centre form panel ─────────────────────────────────────────────────
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBackground(UIUtils.BG_PANEL);
        formPanel.setBorder(new EmptyBorder(36, 44, 36, 44));

        JLabel signInLabel = new JLabel("Sign In to Your Account");
        signInLabel.setFont(new Font("Segoe UI", Font.BOLD, 19));
        signInLabel.setForeground(UIUtils.TEXT_PRIMARY);
        signInLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel emailLbl = makeFormLabel("Email Address");
        emailField = UIUtils.createStyledTextField();
        emailField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        emailField.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel passLbl = makeFormLabel("Password");
        passwordField = UIUtils.createStyledPasswordField();
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        passwordField.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton loginBtn = new JButton("  LOGIN  →");
        loginBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        UIUtils.styleButton(loginBtn, false);

        JLabel hint = new JLabel("Demo: teacher@uni.edu / pass123");
        hint.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        hint.setForeground(UIUtils.TEXT_SECONDARY);
        hint.setAlignmentX(Component.LEFT_ALIGNMENT);

        formPanel.add(signInLabel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 28)));
        formPanel.add(emailLbl);
        formPanel.add(Box.createRigidArea(new Dimension(0, 6)));
        formPanel.add(emailField);
        formPanel.add(Box.createRigidArea(new Dimension(0, 18)));
        formPanel.add(passLbl);
        formPanel.add(Box.createRigidArea(new Dimension(0, 6)));
        formPanel.add(passwordField);
        formPanel.add(Box.createRigidArea(new Dimension(0, 28)));
        formPanel.add(loginBtn);
        formPanel.add(Box.createRigidArea(new Dimension(0, 14)));
        formPanel.add(hint);

        add(formPanel, BorderLayout.CENTER);

        // ── Bottom status bar ─────────────────────────────────────────────────
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 8));
        footer.setBackground(UIUtils.BG_SIDEBAR);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(0, 212, 255, 25)));
        JLabel footerLbl = new JLabel("SDA Project — Section B | Talha Shahid | Ibrahim Fakhir");
        footerLbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        footerLbl.setForeground(UIUtils.TEXT_SECONDARY);
        footer.add(footerLbl);
        add(footer, BorderLayout.SOUTH);

        // ── Events ────────────────────────────────────────────────────────────
        loginBtn.addActionListener(e -> attemptLogin());
        passwordField.addActionListener(e -> attemptLogin()); // Enter key on password
        emailField.addActionListener(e -> passwordField.requestFocus());
    }

    private JLabel makeFormLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lbl.setForeground(UIUtils.TEXT_SECONDARY);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private void attemptLogin() {
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (email.isEmpty() || password.isEmpty()) {
            UIUtils.showWarning(this, "Please enter both email and password.");
            return;
        }

        if (authService.login(email, password)) {
            User currentUser = authService.getCurrentUser();
            JFrame dashboard = null;
            try {
                if (currentUser.getRole() == Role.TEACHER) {
                    dashboard = new TeacherDashboard(authService, tripService);
                } else if (currentUser.getRole() == Role.STUDENT) {
                    dashboard = new StudentDashboard(authService, tripService);
                } else if (currentUser.getRole() == Role.HOD) {
                    dashboard = new HODDashboard(authService, tripService);
                } else if (currentUser.getRole() == Role.ADMIN) {
                    dashboard = new AdminDashboard(authService, tripService);
                } else if (currentUser.getRole() == Role.DRIVER) {
                    dashboard = new DriverDashboard(authService, tripService);
                } else if (currentUser.getRole() == Role.FINANCE) {
                    dashboard = new FinanceDashboard(authService, tripService);
                } else {
                    UIUtils.showError(this, "No dashboard available for role: " + currentUser.getRole());
                    return;
                }
                dashboard.setVisible(true);
                this.dispose();
            } catch (Exception ex) {
                UIUtils.showError(this, "Failed to open dashboard: " + ex.getMessage());
                ex.printStackTrace();
            }
        } else {
            UIUtils.showError(this, "Invalid email or password. Please try again.");
            passwordField.setText("");
            passwordField.requestFocus();
        }
    }
}

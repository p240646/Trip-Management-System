package gui;

import models.*;
import services.AuthService;
import services.TripService;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class StudentDashboard extends JFrame {
    private AuthService authService;
    private TripService tripService;
    private Student student;
    private JTable tripTable;
    private DefaultTableModel tableModel;

    public StudentDashboard(AuthService authService, TripService tripService) {
        this.authService = authService;
        this.tripService = tripService;
        this.student = (Student) authService.getCurrentUser();

        setTitle("Student Dashboard — " + student.getName());
        setSize(1000, 620);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(UIUtils.BG_DARK);

        add(buildSidebar(), BorderLayout.WEST);
        add(buildMainContent(), BorderLayout.CENTER);
        refreshTripList();
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        UIUtils.styleSidebarPanel(sidebar);
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setBorder(new EmptyBorder(24, 14, 24, 14));

        JLabel appLabel = new JLabel("✈  TMS");
        appLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        appLabel.setForeground(UIUtils.NEON_CYAN);
        appLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel roleLabel = new JLabel("  STUDENT  ");
        roleLabel.setFont(new Font("Segoe UI", Font.BOLD, 10));
        roleLabel.setForeground(UIUtils.BG_DARK);
        roleLabel.setBackground(UIUtils.NEON_CYAN);
        roleLabel.setOpaque(true);
        roleLabel.setBorder(new EmptyBorder(3, 6, 3, 6));
        roleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel nameLabel = new JLabel(student.getName());
        nameLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        nameLabel.setForeground(UIUtils.TEXT_SECONDARY);
        nameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton registerBtn  = makeSidebarBtn("＋  Register for Trip");
        JButton myTripsBtn   = makeSidebarBtn("📋  My Registrations");
        JButton feedbackBtn  = makeSidebarBtn("★  Submit Feedback");
        JButton refreshBtn   = makeSidebarBtn("↻  Refresh");
        JButton logoutBtn    = makeSidebarBtn("⎋  Logout");

        registerBtn.addActionListener(e -> registerForTrip());
        myTripsBtn.addActionListener(e -> showMyRegistrations());
        feedbackBtn.addActionListener(e -> submitFeedback());
        refreshBtn.addActionListener(e -> refreshTripList());
        logoutBtn.addActionListener(e -> {
            authService.logout();
            new LoginFrame(authService, tripService).setVisible(true);
            dispose();
        });

        sidebar.add(appLabel);
        sidebar.add(Box.createRigidArea(new Dimension(0, 6)));
        sidebar.add(roleLabel);
        sidebar.add(Box.createRigidArea(new Dimension(0, 4)));
        sidebar.add(nameLabel);
        sidebar.add(Box.createRigidArea(new Dimension(0, 28)));
        sidebar.add(registerBtn);
        sidebar.add(Box.createRigidArea(new Dimension(0, 8)));
        sidebar.add(myTripsBtn);
        sidebar.add(Box.createRigidArea(new Dimension(0, 8)));
        sidebar.add(feedbackBtn);
        sidebar.add(Box.createRigidArea(new Dimension(0, 8)));
        sidebar.add(refreshBtn);
        sidebar.add(Box.createVerticalGlue());
        sidebar.add(logoutBtn);
        return sidebar;
    }

    private JPanel buildMainContent() {
        JPanel main = new JPanel(new BorderLayout(0, 16));
        UIUtils.styleMainPanel(main);
        main.setBorder(new EmptyBorder(24, 24, 24, 24));

        JLabel header = new JLabel("Available Upcoming Trips");
        UIUtils.styleHeaderLabel(header);

        JLabel hint = new JLabel("Select a trip and click 'Register for Trip' to join.");
        hint.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        hint.setForeground(UIUtils.TEXT_SECONDARY);

        JPanel topSection = new JPanel(new BorderLayout(0, 8));
        topSection.setOpaque(false);
        topSection.add(header, BorderLayout.NORTH);
        topSection.add(hint, BorderLayout.CENTER);
        main.add(topSection, BorderLayout.NORTH);

        String[] cols = {"ID", "Destination", "Travel Dates", "Cost/Student", "Seats Available", "Driver"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tripTable = new JTable(tableModel);
        UIUtils.styleTable(tripTable);
        tripTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        main.add(UIUtils.createStyledScrollPane(tripTable), BorderLayout.CENTER);
        return main;
    }

    private JButton makeSidebarBtn(String text) {
        JButton btn = new JButton(text);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        UIUtils.styleButton(btn, true);
        return btn;
    }

    private void refreshTripList() {
        tableModel.setRowCount(0);
        List<TripProposal> upcoming = tripService.getUpcomingTrips();
        for (TripProposal t : upcoming) {
            TripAssignment ta = tripService.getAssignmentForTrip(t);
            long approved = t.getRegistrations().stream()
                .filter(r -> r.getStatus().equals("APPROVED")).count();
            int seatsLeft = t.getMaxSeats() - (int) approved;
            String driver = (ta != null) ? ta.getDriver().getName() : "TBA";
            tableModel.addRow(new Object[]{
                t.getId(), t.getDestination(), t.getTravelDates(),
                "Rs." + t.getCostPerStudent(), seatsLeft + " / " + t.getMaxSeats(), driver
            });
        }
    }

    private void registerForTrip() {
        int row = tripTable.getSelectedRow();
        if (row == -1) {
            UIUtils.showWarning(this, "Please select a trip from the table first.");
            return;
        }
        String tripId = (String) tableModel.getValueAt(row, 0);
        TripProposal trip = tripService.getAllTrips().stream()
            .filter(t -> t.getId().equals(tripId)).findFirst().orElse(null);
        if (trip == null) {
            UIUtils.showError(this, "Trip not found. Please refresh.");
            return;
        }

        String docPath = JOptionPane.showInputDialog(this,
            "Enter path to your consent document (PDF/image):\n(e.g. C:/docs/consent.pdf)");
        if (docPath == null) return;
        if (docPath.trim().isEmpty()) {
            UIUtils.showError(this, "Document path is required to register for a trip.");
            return;
        }

        try {
            String result = tripService.registerForTrip(student, trip, docPath.trim());
            if (result.toLowerCase().contains("successful")) {
                UIUtils.showSuccess(this, result);
            } else {
                UIUtils.showWarning(this, result);
            }
            refreshTripList();
        } catch (Exception ex) {
            UIUtils.showError(this, "Registration failed: " + ex.getMessage());
        }
    }

    private void showMyRegistrations() {
        List<Registration> myRegs = student.getRegistrations();
        if (myRegs.isEmpty()) {
            UIUtils.showWarning(this, "You have no registrations yet. Register for a trip first.");
            return;
        }
        StringBuilder sb = new StringBuilder("<html><body style='width:360px'><b>Your Registrations:</b><br><br>");
        for (Registration r : myRegs) {
            String color = r.getStatus().equals("APPROVED") ? "#00FFB4"
                : r.getStatus().equals("REJECTED") ? "#FF3C5A" : "#FFD200";
            sb.append("<span style='color:").append(color).append("'>● </span>")
              .append(r.getTrip().getDestination())
              .append(" — ").append(r.getStatus())
              .append(" | Payment: ").append(r.getPaymentStatus())
              .append("<br>");
        }
        sb.append("</body></html>");
        JOptionPane.showMessageDialog(this, sb.toString(), "My Registrations", JOptionPane.PLAIN_MESSAGE);
    }

    private void submitFeedback() {
        List<TripProposal> completed = tripService.getCompletedTripsForStudent(student);
        if (completed.isEmpty()) {
            UIUtils.showWarning(this, "No completed trips available for feedback.");
            return;
        }
        TripProposal selected = (TripProposal) JOptionPane.showInputDialog(
            this, "Select a completed trip:", "Submit Feedback",
            JOptionPane.PLAIN_MESSAGE, null, completed.toArray(), completed.get(0));
        if (selected == null) return;

        String ratingStr = JOptionPane.showInputDialog(this, "Rate the trip (1-5 stars):");
        if (ratingStr == null) return;

        int rating;
        try {
            rating = Integer.parseInt(ratingStr.trim());
            if (rating < 1 || rating > 5) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            UIUtils.showError(this, "Rating must be a number between 1 and 5.");
            return;
        }

        String comments = JOptionPane.showInputDialog(this, "Enter your feedback comments:");
        if (comments == null) return;

        try {
            tripService.submitFeedback(student, selected, rating, comments);
            UIUtils.showSuccess(this, "Feedback submitted! Thank you for your response.");
        } catch (Exception ex) {
            UIUtils.showError(this, "Failed to submit feedback: " + ex.getMessage());
        }
    }
}

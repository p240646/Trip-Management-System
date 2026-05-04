package gui;

import models.*;
import services.AuthService;
import services.TripService;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class TeacherDashboard extends JFrame {
    private AuthService authService;
    private TripService tripService;
    private JTable tripTable;
    private DefaultTableModel tableModel;
    private Teacher teacher;

    public TeacherDashboard(AuthService authService, TripService tripService) {
        this.authService = authService;
        this.tripService = tripService;
        this.teacher = (Teacher) authService.getCurrentUser();

        setTitle("Teacher Dashboard — " + teacher.getName());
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

        JLabel roleLabel = new JLabel("  TEACHER  ");
        roleLabel.setFont(new Font("Segoe UI", Font.BOLD, 10));
        roleLabel.setForeground(UIUtils.BG_DARK);
        roleLabel.setBackground(UIUtils.NEON_TEAL);
        roleLabel.setOpaque(true);
        roleLabel.setBorder(new EmptyBorder(3, 6, 3, 6));
        roleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel nameLabel = new JLabel(teacher.getName());
        nameLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        nameLabel.setForeground(UIUtils.TEXT_SECONDARY);
        nameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JSeparator sep = new JSeparator();
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sep.setForeground(new Color(0, 212, 255, 30));
        sep.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton proposeBtn  = makeSidebarBtn("＋  Propose New Trip");
        JButton reviewBtn   = makeSidebarBtn("☑  Review Registrations");
        JButton completeBtn = makeSidebarBtn("✔  Mark Trip Completed");
        JButton logoutBtn   = makeSidebarBtn("⎋  Logout");

        proposeBtn.addActionListener(e -> showCreateTripDialog());
        reviewBtn.addActionListener(e -> showRegistrationsDialog());
        completeBtn.addActionListener(e -> markTripCompleted());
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
        sidebar.add(Box.createRigidArea(new Dimension(0, 20)));
        sidebar.add(sep);
        sidebar.add(Box.createRigidArea(new Dimension(0, 20)));
        sidebar.add(proposeBtn);
        sidebar.add(Box.createRigidArea(new Dimension(0, 8)));
        sidebar.add(reviewBtn);
        sidebar.add(Box.createRigidArea(new Dimension(0, 8)));
        sidebar.add(completeBtn);
        sidebar.add(Box.createVerticalGlue());
        sidebar.add(logoutBtn);
        return sidebar;
    }

    private JPanel buildMainContent() {
        JPanel main = new JPanel(new BorderLayout(0, 16));
        UIUtils.styleMainPanel(main);
        main.setBorder(new EmptyBorder(24, 24, 24, 24));

        // Header
        JLabel header = new JLabel("My Proposed Trips");
        UIUtils.styleHeaderLabel(header);

        // Stat cards
        JPanel statsPanel = new JPanel(new GridLayout(1, 3, 12, 0));
        statsPanel.setOpaque(false);

        // Will be updated after refresh
        JPanel topSection = new JPanel(new BorderLayout(0, 14));
        topSection.setOpaque(false);
        topSection.add(header, BorderLayout.NORTH);
        topSection.add(statsPanel, BorderLayout.CENTER);

        main.add(topSection, BorderLayout.NORTH);

        // Table
        String[] cols = {"ID", "Destination", "Travel Dates", "Status", "Cost/Student", "Seats", "Driver"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tripTable = new JTable(tableModel);
        UIUtils.styleTable(tripTable);
        tripTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        main.add(UIUtils.createStyledScrollPane(tripTable), BorderLayout.CENTER);

        // Refresh button at bottom
        JButton refreshBtn = new JButton("↻  Refresh");
        UIUtils.styleButton(refreshBtn, false);
        refreshBtn.addActionListener(e -> refreshTripList());
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.setOpaque(false);
        bottom.add(refreshBtn);
        main.add(bottom, BorderLayout.SOUTH);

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
        List<TripProposal> trips = tripService.getTripsByCreator(teacher);
        for (TripProposal t : trips) {
            TripAssignment assignment = tripService.getAssignmentForTrip(t);
            String driver = (assignment != null) ? assignment.getDriver().getName() : "Unassigned";
            tableModel.addRow(new Object[]{
                t.getId(), t.getDestination(), t.getTravelDates(),
                t.getStatus(), "Rs." + t.getCostPerStudent(), t.getMaxSeats(), driver
            });
        }
    }

    private void showCreateTripDialog() {
        JTextField destField    = UIUtils.createStyledTextField();
        JTextField datesField   = UIUtils.createStyledTextField();
        JTextField purposeField = UIUtils.createStyledTextField();
        JTextField costField    = UIUtils.createStyledTextField();
        JTextField seatsField   = UIUtils.createStyledTextField();

        Object[] msg = {
            "Destination:", destField,
            "Travel Dates (e.g. Jun 10-15):", datesField,
            "Purpose:", purposeField,
            "Cost per Student (Rs.):", costField,
            "Max Seats:", seatsField
        };

        int opt = JOptionPane.showConfirmDialog(this, msg, "Propose New Trip", JOptionPane.OK_CANCEL_OPTION);
        if (opt != JOptionPane.OK_OPTION) return;

        String dest    = destField.getText().trim();
        String dates   = datesField.getText().trim();
        String purpose = purposeField.getText().trim();

        // Validation
        if (dest.isEmpty() || dates.isEmpty() || purpose.isEmpty()) {
            UIUtils.showError(this, "Destination, Dates, and Purpose are required fields.");
            return;
        }
        double cost;
        int seats;
        try {
            cost = Double.parseDouble(costField.getText().trim());
            seats = Integer.parseInt(seatsField.getText().trim());
            if (cost <= 0 || seats <= 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            UIUtils.showError(this, "Cost and Seats must be positive numbers.");
            return;
        }

        try {
            tripService.proposeTrip(dest, dates, purpose, cost, seats, teacher);
            UIUtils.showSuccess(this, "Trip proposed successfully!\nStatus: Pending HOD Approval.");
            refreshTripList();
        } catch (Exception ex) {
            UIUtils.showError(this, "Failed to propose trip: " + ex.getMessage());
        }
    }

    private void showRegistrationsDialog() {
        try {
            List<Registration> pending = tripService.getPendingRegistrationsForTeacher(teacher);
            if (pending.isEmpty()) {
                UIUtils.showWarning(this, "No pending registrations at this time.");
                return;
            }

            Registration selected = (Registration) JOptionPane.showInputDialog(
                this, "Select a registration to review:", "Pending Registrations",
                JOptionPane.PLAIN_MESSAGE, null, pending.toArray(), pending.get(0));

            if (selected == null) return;

            Document doc = selected.getDocument();
            String docInfo = (doc != null) ? doc.getFilePath() : "No document uploaded";
            String details = "<html><body style='width:280px'>"
                + "<b>Student:</b> " + selected.getStudent().getName() + "<br>"
                + "<b>Trip:</b> " + selected.getTrip().getDestination() + "<br>"
                + "<b>Document:</b> " + docInfo + "<br>"
                + "<b>Payment:</b> " + selected.getPaymentStatus()
                + "</body></html>";

            int action = JOptionPane.showOptionDialog(this, details, "Review Registration",
                JOptionPane.YES_NO_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE, null,
                new String[]{"✔ Approve", "✖ Reject", "Cancel"}, "✔ Approve");

            if (action == 0) {
                tripService.approveRegistration(selected);
                UIUtils.showSuccess(this, "Registration APPROVED. Student notified.");
            } else if (action == 1) {
                tripService.rejectRegistration(selected);
                UIUtils.showSuccess(this, "Registration REJECTED. Student notified.");
            }
        } catch (Exception ex) {
            UIUtils.showError(this, "Error reviewing registrations: " + ex.getMessage());
        }
    }

    private void markTripCompleted() {
        int row = tripTable.getSelectedRow();
        if (row == -1) {
            UIUtils.showWarning(this, "Please select an UPCOMING trip from the table first.");
            return;
        }
        String tripId = (String) tableModel.getValueAt(row, 0);
        TripProposal t = tripService.getAllTrips().stream()
            .filter(x -> x.getId().equals(tripId)).findFirst().orElse(null);

        if (t == null) {
            UIUtils.showError(this, "Trip not found.");
            return;
        }
        if (t.getStatus() != TripStatus.UPCOMING) {
            UIUtils.showError(this, "Only UPCOMING trips can be marked as completed.");
            return;
        }
        try {
            tripService.markTripCompleted(t);
            UIUtils.showSuccess(this, "Trip marked as COMPLETED successfully.");
            refreshTripList();
        } catch (Exception ex) {
            UIUtils.showError(this, "Failed to complete trip: " + ex.getMessage());
        }
    }
}

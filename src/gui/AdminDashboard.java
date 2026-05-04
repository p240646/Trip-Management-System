package gui;

import models.*;
import services.AuthService;
import services.TripService;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.ArrayList;

public class AdminDashboard extends JFrame {
    private AuthService authService;
    private TripService tripService;
    private Admin admin;
    private JTable tripTable;
    private DefaultTableModel tableModel;
    private List<ApprovalWorkflow> pendingApprovals;

    public AdminDashboard(AuthService authService, TripService tripService) {
        this.authService = authService;
        this.tripService = tripService;
        this.admin = (Admin) authService.getCurrentUser();

        setTitle("Admin Dashboard — " + admin.getName());
        setSize(1100, 640);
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
        sidebar.setPreferredSize(new Dimension(230, 0));
        sidebar.setBorder(new EmptyBorder(24, 14, 24, 14));

        JLabel appLabel = new JLabel("✈  TMS");
        appLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        appLabel.setForeground(UIUtils.NEON_CYAN);
        appLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel roleLabel = new JLabel("  ADMIN  ");
        roleLabel.setFont(new Font("Segoe UI", Font.BOLD, 10));
        roleLabel.setForeground(UIUtils.BG_DARK);
        roleLabel.setBackground(UIUtils.NEON_GOLD);
        roleLabel.setOpaque(true);
        roleLabel.setBorder(new EmptyBorder(3, 6, 3, 6));
        roleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel nameLabel = new JLabel(admin.getName());
        nameLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        nameLabel.setForeground(UIUtils.TEXT_SECONDARY);
        nameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton finalizeBtn  = makeSidebarBtn("☑  Finalize Trip Approvals");
        JButton assignBtn    = makeSidebarBtn("🚌  Assign Driver");
        JButton allTripsBtn  = makeSidebarBtn("📋  View All Trips");
        JButton usersBtn     = makeSidebarBtn("👥  Manage Users");
        JButton refreshBtn   = makeSidebarBtn("↻  Refresh");
        JButton logoutBtn    = makeSidebarBtn("⎋  Logout");

        finalizeBtn.addActionListener(e -> reviewSelectedProposal());
        assignBtn.addActionListener(e -> assignDriver());
        allTripsBtn.addActionListener(e -> showAllTrips());
        usersBtn.addActionListener(e -> manageUsers());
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
        sidebar.add(finalizeBtn);
        sidebar.add(Box.createRigidArea(new Dimension(0, 8)));
        sidebar.add(assignBtn);
        sidebar.add(Box.createRigidArea(new Dimension(0, 8)));
        sidebar.add(allTripsBtn);
        sidebar.add(Box.createRigidArea(new Dimension(0, 8)));
        sidebar.add(usersBtn);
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

        JLabel header = new JLabel("Pending Trip Proposals — Final Admin Approval");
        UIUtils.styleHeaderLabel(header);

        // Stat cards row
        JPanel statsRow = new JPanel(new GridLayout(1, 3, 12, 0));
        statsRow.setOpaque(false);
        statsRow.add(UIUtils.createStatCard("Pending Admin Approval",
            String.valueOf(tripService.getPendingAdminApprovals().size()), UIUtils.NEON_GOLD));
        statsRow.add(UIUtils.createStatCard("Upcoming Trips",
            String.valueOf(tripService.getUpcomingTrips().size()), UIUtils.NEON_CYAN));
        statsRow.add(UIUtils.createStatCard("Total Trips",
            String.valueOf(tripService.getAllTrips().size()), UIUtils.NEON_TEAL));

        JPanel topSection = new JPanel(new BorderLayout(0, 14));
        topSection.setOpaque(false);
        topSection.add(header, BorderLayout.NORTH);
        topSection.add(statsRow, BorderLayout.CENTER);
        main.add(topSection, BorderLayout.NORTH);

        String[] cols = {"Workflow ID", "Destination", "Teacher", "HOD Comments", "Cost/Student", "Seats"};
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
        pendingApprovals = tripService.getPendingAdminApprovals();
        for (ApprovalWorkflow wf : pendingApprovals) {
            TripProposal t = wf.getTrip();
            tableModel.addRow(new Object[]{
                t.getId(), t.getDestination(), t.getCreator().getName(),
                wf.getHodComments(), "Rs." + t.getCostPerStudent(), t.getMaxSeats()
            });
        }
    }

    private void reviewSelectedProposal() {
        int row = tripTable.getSelectedRow();
        if (row == -1) {
            UIUtils.showWarning(this, "Please select a proposal from the table first.");
            return;
        }
        if (row >= pendingApprovals.size()) {
            UIUtils.showError(this, "Selection out of sync. Please refresh.");
            return;
        }

        ApprovalWorkflow wf = pendingApprovals.get(row);
        TripProposal t = wf.getTrip();

        String details = "<html><body style='width:300px'>"
            + "<b>Destination:</b> " + t.getDestination() + "<br>"
            + "<b>Dates:</b> " + t.getTravelDates() + "<br>"
            + "<b>Teacher:</b> " + t.getCreator().getName() + "<br>"
            + "<b>HOD Comments:</b> " + wf.getHodComments() + "<br>"
            + "<b>Cost/Student:</b> Rs." + t.getCostPerStudent()
            + "</body></html>";

        int action = JOptionPane.showOptionDialog(this, details,
            "Admin Final Decision — " + t.getDestination(),
            JOptionPane.YES_NO_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE, null,
            new String[]{"✔ Approve (Make UPCOMING)", "✖ Reject", "Cancel"}, "✔ Approve (Make UPCOMING)");

        if (action != 0 && action != 1) return;

        String comments = JOptionPane.showInputDialog(this, "Enter final admin comments:");
        boolean approved = (action == 0);
        try {
            tripService.processAdminApproval(wf, admin, approved, comments == null ? "" : comments);
            UIUtils.showSuccess(this, "Trip " + (approved ? "APPROVED — now UPCOMING and visible to students." : "REJECTED."));
            refreshTripList();
        } catch (Exception ex) {
            UIUtils.showError(this, "Failed to process approval: " + ex.getMessage());
        }
    }

    private void assignDriver() {
        List<TripProposal> upcoming = tripService.getUpcomingTrips();
        if (upcoming.isEmpty()) {
            UIUtils.showWarning(this, "No UPCOMING trips available. Approve a trip first.");
            return;
        }

        TripProposal selectedTrip = (TripProposal) JOptionPane.showInputDialog(
            this, "Select Trip to assign a driver:", "Assign Driver",
            JOptionPane.PLAIN_MESSAGE, null, upcoming.toArray(), upcoming.get(0));
        if (selectedTrip == null) return;

        List<User> users = authService.getAllUsers();
        List<Driver> drivers = new ArrayList<>();
        for (User u : users) {
            if (u.getRole() == Role.DRIVER) drivers.add((Driver) u);
        }
        if (drivers.isEmpty()) {
            UIUtils.showError(this, "No drivers registered in the system.");
            return;
        }

        Driver selectedDriver = (Driver) JOptionPane.showInputDialog(
            this, "Select Driver:", "Assign Driver",
            JOptionPane.PLAIN_MESSAGE, null, drivers.toArray(), drivers.get(0));
        if (selectedDriver == null) return;

        String vehicle = JOptionPane.showInputDialog(this, "Enter Vehicle Details (e.g. Bus-01, 40-seater):");
        if (vehicle == null || vehicle.trim().isEmpty()) {
            UIUtils.showError(this, "Vehicle details cannot be empty.");
            return;
        }
        try {
            tripService.assignDriver(selectedTrip, selectedDriver, vehicle.trim());
            UIUtils.showSuccess(this, "Driver " + selectedDriver.getName() + " assigned to trip " + selectedTrip.getDestination() + ".");
        } catch (Exception ex) {
            UIUtils.showError(this, "Failed to assign driver: " + ex.getMessage());
        }
    }

    private void showAllTrips() {
        List<TripProposal> all = tripService.getAllTrips();
        if (all.isEmpty()) {
            UIUtils.showWarning(this, "No trips in the system yet.");
            return;
        }
        StringBuilder sb = new StringBuilder("<html><body style='width:400px'><b>All Trips:</b><br><br>");
        for (TripProposal t : all) {
            String color = t.getStatus() == TripStatus.UPCOMING ? "#00FFB4"
                : t.getStatus() == TripStatus.COMPLETED ? "#00D4FF"
                : t.getStatus() == TripStatus.PENDING_HOD || t.getStatus() == TripStatus.PENDING_ADMIN ? "#FFD200"
                : "#FFFFFF";
            sb.append("<span style='color:").append(color).append("'>● </span>")
              .append(t.getDestination()).append(" — ").append(t.getStatus())
              .append(" (").append(t.getTravelDates()).append(")<br>");
        }
        sb.append("</body></html>");
        JOptionPane.showMessageDialog(this, sb.toString(), "All Trips — System View", JOptionPane.PLAIN_MESSAGE);
    }

    private void manageUsers() {
        List<User> users = authService.getAllUsers();
        StringBuilder sb = new StringBuilder("<html><body style='width:380px'><b>Registered Users:</b><br><br>");
        for (User u : users) {
            sb.append("• ").append(u.getName())
              .append(" &lt;").append(u.getEmail()).append("&gt;")
              .append(" [").append(u.getRole()).append("]<br>");
        }
        sb.append("</body></html>");
        JOptionPane.showMessageDialog(this, sb.toString(), "User Management — UC-21", JOptionPane.PLAIN_MESSAGE);
    }
}

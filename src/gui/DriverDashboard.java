package gui;

import models.*;
import services.AuthService;
import services.TripService;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Date;
import java.util.List;

public class DriverDashboard extends JFrame {
    private AuthService authService;
    private TripService tripService;
    private Driver driver;
    private JTable assignmentTable;
    private DefaultTableModel tableModel;
    private List<TripAssignment> assignments;

    public DriverDashboard(AuthService authService, TripService tripService) {
        this.authService = authService;
        this.tripService = tripService;
        this.driver = (Driver) authService.getCurrentUser();

        setTitle("Driver Dashboard — " + driver.getName());
        setSize(1000, 580);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(UIUtils.BG_DARK);

        add(buildSidebar(), BorderLayout.WEST);
        add(buildMainContent(), BorderLayout.CENTER);
        refreshAssignments();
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

        JLabel roleLabel = new JLabel("  DRIVER  ");
        roleLabel.setFont(new Font("Segoe UI", Font.BOLD, 10));
        roleLabel.setForeground(UIUtils.BG_DARK);
        roleLabel.setBackground(new Color(255, 140, 0));
        roleLabel.setOpaque(true);
        roleLabel.setBorder(new EmptyBorder(3, 6, 3, 6));
        roleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel nameLabel = new JLabel(driver.getName());
        nameLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        nameLabel.setForeground(UIUtils.TEXT_SECONDARY);
        nameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton departBtn   = makeSidebarBtn("🚀  Log Departure");
        JButton returnBtn   = makeSidebarBtn("🏁  Log Return");
        JButton manifestBtn = makeSidebarBtn("👥  View Passengers");
        JButton refreshBtn  = makeSidebarBtn("↻  Refresh");
        JButton logoutBtn   = makeSidebarBtn("⎋  Logout");

        departBtn.addActionListener(e -> logDeparture());
        returnBtn.addActionListener(e -> logReturn());
        manifestBtn.addActionListener(e -> viewPassengers());
        refreshBtn.addActionListener(e -> refreshAssignments());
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
        sidebar.add(departBtn);
        sidebar.add(Box.createRigidArea(new Dimension(0, 8)));
        sidebar.add(returnBtn);
        sidebar.add(Box.createRigidArea(new Dimension(0, 8)));
        sidebar.add(manifestBtn);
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

        JLabel header = new JLabel("My Assigned Trips");
        UIUtils.styleHeaderLabel(header);
        main.add(header, BorderLayout.NORTH);

        String[] cols = {"Trip ID", "Destination", "Travel Dates", "Vehicle", "Departure", "Return"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        assignmentTable = new JTable(tableModel);
        UIUtils.styleTable(assignmentTable);
        assignmentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        main.add(UIUtils.createStyledScrollPane(assignmentTable), BorderLayout.CENTER);
        return main;
    }

    private JButton makeSidebarBtn(String text) {
        JButton btn = new JButton(text);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        UIUtils.styleButton(btn, true);
        return btn;
    }

    private void refreshAssignments() {
        tableModel.setRowCount(0);
        assignments = tripService.getAssignmentsForDriver(driver);
        for (TripAssignment ta : assignments) {
            tableModel.addRow(new Object[]{
                ta.getTrip().getId(), ta.getTrip().getDestination(),
                ta.getTrip().getTravelDates(), ta.getVehicleDetails(),
                ta.getDepartureTime() != null ? ta.getDepartureTime().toString() : "Not logged",
                ta.getReturnTime() != null ? ta.getReturnTime().toString() : "Not logged"
            });
        }
        setTitle("Driver Dashboard — " + driver.getName() + "  [" + assignments.size() + " Assignments]");
    }

    private TripAssignment getSelectedAssignment() {
        int row = assignmentTable.getSelectedRow();
        if (row == -1) { UIUtils.showWarning(this, "Please select an assignment first."); return null; }
        if (row >= assignments.size()) { UIUtils.showError(this, "Selection out of sync. Refresh."); return null; }
        return assignments.get(row);
    }

    private void logDeparture() {
        TripAssignment ta = getSelectedAssignment();
        if (ta == null) return;
        if (ta.getDepartureTime() != null) { UIUtils.showWarning(this, "Departure already logged."); return; }
        ta.setDepartureTime(new Date());
        UIUtils.showSuccess(this, "Departure logged at: " + ta.getDepartureTime());
        refreshAssignments();
    }

    private void logReturn() {
        TripAssignment ta = getSelectedAssignment();
        if (ta == null) return;
        if (ta.getDepartureTime() == null) { UIUtils.showError(this, "Log departure first."); return; }
        if (ta.getReturnTime() != null) { UIUtils.showWarning(this, "Return already logged."); return; }
        ta.setReturnTime(new Date());
        UIUtils.showSuccess(this, "Return logged at: " + ta.getReturnTime());
        refreshAssignments();
    }

    private void viewPassengers() {
        TripAssignment ta = getSelectedAssignment();
        if (ta == null) return;
        List<Registration> regs = ta.getTrip().getRegistrations();
        long approved = regs.stream().filter(r -> r.getStatus().equals("APPROVED")).count();
        if (approved == 0) { UIUtils.showWarning(this, "No approved passengers yet."); return; }
        StringBuilder sb = new StringBuilder("<html><body style='width:300px'><b>Passenger Manifest — "
            + ta.getTrip().getDestination() + "</b><br><br>");
        int i = 1;
        for (Registration r : regs) {
            if (r.getStatus().equals("APPROVED")) {
                sb.append(i++).append(". ").append(r.getStudent().getName())
                  .append(" &lt;").append(r.getStudent().getEmail()).append("&gt;<br>");
            }
        }
        sb.append("<br><b>Total:</b> ").append(approved).append("</body></html>");
        JOptionPane.showMessageDialog(this, sb.toString(), "Passenger Manifest", JOptionPane.PLAIN_MESSAGE);
    }
}

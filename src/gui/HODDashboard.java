package gui;

import models.*;
import services.AuthService;
import services.TripService;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class HODDashboard extends JFrame {
    private AuthService authService;
    private TripService tripService;
    private HOD hod;
    private JTable tripTable;
    private DefaultTableModel tableModel;
    private List<ApprovalWorkflow> pendingApprovals;

    public HODDashboard(AuthService authService, TripService tripService) {
        this.authService = authService;
        this.tripService = tripService;
        this.hod = (HOD) authService.getCurrentUser();

        setTitle("HOD Dashboard — " + hod.getName());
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

        JLabel roleLabel = new JLabel("  HEAD OF DEPT  ");
        roleLabel.setFont(new Font("Segoe UI", Font.BOLD, 10));
        roleLabel.setForeground(UIUtils.BG_DARK);
        roleLabel.setBackground(UIUtils.NEON_MAGENTA);
        roleLabel.setOpaque(true);
        roleLabel.setBorder(new EmptyBorder(3, 6, 3, 6));
        roleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel nameLabel = new JLabel(hod.getName());
        nameLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        nameLabel.setForeground(UIUtils.TEXT_SECONDARY);
        nameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton reviewBtn  = makeSidebarBtn("☑  Review & Decide");
        JButton refreshBtn = makeSidebarBtn("↻  Refresh List");
        JButton logoutBtn  = makeSidebarBtn("⎋  Logout");

        reviewBtn.addActionListener(e -> reviewSelectedProposal());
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
        sidebar.add(reviewBtn);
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

        JLabel header = new JLabel("Pending Trip Proposals — HOD Review");
        UIUtils.styleHeaderLabel(header);

        JLabel hint = new JLabel("Select a row and click 'Review & Decide' to approve or reject a proposal.");
        hint.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        hint.setForeground(UIUtils.TEXT_SECONDARY);

        JPanel topSection = new JPanel(new BorderLayout(0, 8));
        topSection.setOpaque(false);
        topSection.add(header, BorderLayout.NORTH);
        topSection.add(hint, BorderLayout.CENTER);
        main.add(topSection, BorderLayout.NORTH);

        String[] cols = {"Workflow ID", "Destination", "Proposed By", "Cost/Student", "Max Seats", "Status"};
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
        pendingApprovals = tripService.getPendingHODApprovals();
        for (ApprovalWorkflow wf : pendingApprovals) {
            TripProposal t = wf.getTrip();
            tableModel.addRow(new Object[]{
                t.getId(), t.getDestination(), t.getCreator().getName(),
                "Rs." + t.getCostPerStudent(), t.getMaxSeats(), t.getStatus()
            });
        }
        if (pendingApprovals.isEmpty()) {
            // Show empty state via status bar
            setTitle("HOD Dashboard — " + hod.getName() + "  [No Pending Proposals]");
        } else {
            setTitle("HOD Dashboard — " + hod.getName() + "  [" + pendingApprovals.size() + " Pending]");
        }
    }

    private void reviewSelectedProposal() {
        int row = tripTable.getSelectedRow();
        if (row == -1) {
            UIUtils.showWarning(this, "Please select a proposal from the table first.");
            return;
        }
        if (row >= pendingApprovals.size()) {
            UIUtils.showError(this, "Selection out of sync. Please refresh the list.");
            return;
        }

        ApprovalWorkflow wf = pendingApprovals.get(row);
        TripProposal t = wf.getTrip();

        String details = "<html><body style='width:300px'>"
            + "<b>Destination:</b> " + t.getDestination() + "<br>"
            + "<b>Dates:</b> " + t.getTravelDates() + "<br>"
            + "<b>Proposed By:</b> " + t.getCreator().getName() + "<br>"
            + "<b>Cost/Student:</b> Rs." + t.getCostPerStudent() + "<br>"
            + "<b>Max Seats:</b> " + t.getMaxSeats()
            + "</body></html>";

        int action = JOptionPane.showOptionDialog(this, details, "HOD Review — " + t.getDestination(),
            JOptionPane.YES_NO_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE, null,
            new String[]{"✔ Approve", "✖ Reject", "Cancel"}, "✔ Approve");

        if (action != 0 && action != 1) return;

        String comments = JOptionPane.showInputDialog(this, "Enter your comments (optional):");
        boolean approved = (action == 0);
        try {
            tripService.processHODApproval(wf, hod, approved, comments == null ? "" : comments);
            UIUtils.showSuccess(this, "Proposal " + (approved ? "APPROVED and forwarded to Admin." : "REJECTED."));
            refreshTripList();
        } catch (Exception ex) {
            UIUtils.showError(this, "Failed to process decision: " + ex.getMessage());
        }
    }
}

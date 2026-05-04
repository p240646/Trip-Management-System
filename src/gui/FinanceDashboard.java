package gui;

import models.*;
import services.AuthService;
import services.TripService;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class FinanceDashboard extends JFrame {
    private AuthService authService;
    private TripService tripService;
    private FinanceStaff financeStaff;
    private JTable tripTable;
    private DefaultTableModel tableModel;

    public FinanceDashboard(AuthService authService, TripService tripService) {
        this.authService = authService;
        this.tripService = tripService;
        this.financeStaff = (FinanceStaff) authService.getCurrentUser();

        setTitle("Finance Dashboard — " + financeStaff.getName());
        setSize(1000, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(UIUtils.BG_DARK);

        add(buildSidebar(), BorderLayout.WEST);
        add(buildMainContent(), BorderLayout.CENTER);
        refreshTable();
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

        JLabel roleLabel = new JLabel("  FINANCE  ");
        roleLabel.setFont(new Font("Segoe UI", Font.BOLD, 10));
        roleLabel.setForeground(UIUtils.BG_DARK);
        roleLabel.setBackground(UIUtils.NEON_GOLD);
        roleLabel.setOpaque(true);
        roleLabel.setBorder(new EmptyBorder(3, 6, 3, 6));
        roleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel nameLabel = new JLabel(financeStaff.getName());
        nameLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        nameLabel.setForeground(UIUtils.TEXT_SECONDARY);
        nameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton viewBudgetBtn  = makeSidebarBtn("💰  View Trip Budget");
        JButton summaryBtn     = makeSidebarBtn("📊  Financial Summary");
        JButton refreshBtn     = makeSidebarBtn("↻  Refresh");
        JButton logoutBtn      = makeSidebarBtn("⎋  Logout");

        viewBudgetBtn.addActionListener(e -> viewSelectedBudget());
        summaryBtn.addActionListener(e -> showFinancialSummary());
        refreshBtn.addActionListener(e -> refreshTable());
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
        sidebar.add(viewBudgetBtn);
        sidebar.add(Box.createRigidArea(new Dimension(0, 8)));
        sidebar.add(summaryBtn);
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

        JLabel header = new JLabel("Financial Overview — All Trips");
        UIUtils.styleHeaderLabel(header);

        // Summary stat cards
        List<TripProposal> allTrips = tripService.getAllTrips();
        double totalExpected = 0, totalCollected = 0;
        for (TripProposal t : allTrips) {
            Budget b = tripService.getBudgetForTrip(t);
            if (b != null) {
                totalExpected += b.getTotalExpectedCost();
                totalCollected += b.getTotalCollected();
            }
        }

        JPanel statsRow = new JPanel(new GridLayout(1, 3, 12, 0));
        statsRow.setOpaque(false);
        statsRow.add(UIUtils.createStatCard("Total Expected (Rs.)",
            String.format("%.0f", totalExpected), UIUtils.NEON_CYAN));
        statsRow.add(UIUtils.createStatCard("Total Collected (Rs.)",
            String.format("%.0f", totalCollected), UIUtils.NEON_TEAL));
        statsRow.add(UIUtils.createStatCard("Pending (Rs.)",
            String.format("%.0f", totalExpected - totalCollected), UIUtils.NEON_GOLD));

        JPanel topSection = new JPanel(new BorderLayout(0, 14));
        topSection.setOpaque(false);
        topSection.add(header, BorderLayout.NORTH);
        topSection.add(statsRow, BorderLayout.CENTER);
        main.add(topSection, BorderLayout.NORTH);

        String[] cols = {"Trip ID", "Destination", "Status", "Expected (Rs.)", "Collected (Rs.)", "Pending (Rs.)"};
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

    private void refreshTable() {
        tableModel.setRowCount(0);
        List<TripProposal> trips = tripService.getAllTrips();
        for (TripProposal t : trips) {
            Budget b = tripService.getBudgetForTrip(t);
            double expected  = (b != null) ? b.getTotalExpectedCost() : 0;
            double collected = (b != null) ? b.getTotalCollected() : 0;
            double pending   = expected - collected;
            tableModel.addRow(new Object[]{
                t.getId(), t.getDestination(), t.getStatus(),
                String.format("%.0f", expected),
                String.format("%.0f", collected),
                String.format("%.0f", pending)
            });
        }
    }

    private void viewSelectedBudget() {
        int row = tripTable.getSelectedRow();
        if (row == -1) { UIUtils.showWarning(this, "Please select a trip first."); return; }

        String tripId = (String) tableModel.getValueAt(row, 0);
        TripProposal trip = tripService.getAllTrips().stream()
            .filter(t -> t.getId().equals(tripId)).findFirst().orElse(null);
        if (trip == null) { UIUtils.showError(this, "Trip not found. Refresh."); return; }

        Budget b = tripService.getBudgetForTrip(trip);
        if (b == null) {
            UIUtils.showWarning(this, "No budget record for this trip yet.\n(Budget is created after Admin approval)");
            return;
        }

        // Registration breakdown
        List<Registration> regs = trip.getRegistrations();
        long paid = regs.stream().filter(r -> r.getPaymentStatus().equals("Paid")).count();
        long partial = regs.stream().filter(r -> r.getPaymentStatus().equals("Partial")).count();
        long pending = regs.stream().filter(r -> r.getPaymentStatus().equals("Pending")).count();

        String details = "<html><body style='width:340px'>"
            + "<b style='color:#00D4FF'>Budget Report — " + trip.getDestination() + "</b><br><br>"
            + "<b>Expected Total:</b> Rs." + String.format("%.2f", b.getTotalExpectedCost()) + "<br>"
            + "<b>Collected:</b> Rs." + String.format("%.2f", b.getTotalCollected()) + "<br>"
            + "<b>Pending:</b> Rs." + String.format("%.2f", b.getPendingAmount()) + "<br><br>"
            + "<b>Registrations:</b> " + regs.size() + " total<br>"
            + "  ✔ Paid: " + paid + " students<br>"
            + "  ~ Partial: " + partial + " students<br>"
            + "  ✖ Pending: " + pending + " students"
            + "</body></html>";
        JOptionPane.showMessageDialog(this, details, "Budget Details", JOptionPane.PLAIN_MESSAGE);
    }

    private void showFinancialSummary() {
        List<TripProposal> trips = tripService.getAllTrips();
        double totalExp = 0, totalCol = 0;
        int tripsWithBudget = 0;
        for (TripProposal t : trips) {
            Budget b = tripService.getBudgetForTrip(t);
            if (b != null) {
                totalExp += b.getTotalExpectedCost();
                totalCol += b.getTotalCollected();
                tripsWithBudget++;
            }
        }
        String summary = "<html><body style='width:320px'>"
            + "<b style='color:#00D4FF'>System-Wide Financial Summary</b><br><br>"
            + "<b>Trips with Budgets:</b> " + tripsWithBudget + "<br>"
            + "<b>Total Expected Revenue:</b> Rs." + String.format("%.2f", totalExp) + "<br>"
            + "<b>Total Collected:</b> Rs." + String.format("%.2f", totalCol) + "<br>"
            + "<b>Outstanding:</b> Rs." + String.format("%.2f", totalExp - totalCol) + "<br>"
            + "<b>Collection Rate:</b> " + (totalExp > 0 ? String.format("%.1f", (totalCol / totalExp) * 100) : "0") + "%"
            + "</body></html>";
        JOptionPane.showMessageDialog(this, summary, "Financial Summary — UC-15", JOptionPane.PLAIN_MESSAGE);
    }
}

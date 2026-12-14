package com.gympro.ui;

import com.gympro.model.*;
import com.gympro.service.GymService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class GymManagementFrame extends JFrame {

    // This connects the interface to the gym system's main business logic.
    private final GymService gymService;

    // rows and column headings etc for each table
    private final DefaultTableModel memberTableModel = model("ID", "Name", "Email", "Phone", "Plan", "Expires", "Status");
    private final DefaultTableModel checkInTableModel = model("Member ID", "Member name", "Date / time");
    private final DefaultTableModel paymentTableModel = model("Member ID", "Amount (€)", "Type / duration", "Date / time");
    private final DefaultTableModel activityTableModel = model("Date / time", "Activity", "Member ID", "Details");

    // The labels show the statistics
    private final JLabel summary = new JLabel();
    private final JLabel historyCount = new JLabel();
    private final JLabel reportCount = new JLabel();

    //This filters for the activity history
    private final JComboBox<String> reportFilter = new JComboBox<>(new String[]{"All activities", "REGISTER", "ACTIVATE", "PAYMENT", "CHECK_IN", "FREEZE", "UNFREEZE", "RENEW", "CANCEL"});
    private final JTextField reportMemberFilter = new JTextField(10);
    private final JTextField historyMemberFilter = new JTextField(12);

    // for date and times
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm:ss");

    // creates the gym system window
    public GymManagementFrame(GymService service) {
        super("GymPro | Gym Membership Management");
        this.gymService = service;

        // closes the application whenever the window is closed
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setSize(1200, 750);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Dashboard", createDashboardPanel());
        tabs.addTab("Members", createMembersPanel());
        tabs.addTab("Membership Management", createMembershipsPanel());
        tabs.addTab("Check In", checkIn());
        tabs.addTab("Check-in History", checkInHistory());
        tabs.addTab("Payments", createPaymentsPanel());
        tabs.addTab("Reports / Activity", reports());
        add(tabs);

        // this loads current info inside the interface
        refreshDashboardAndTables();
    }

    // creating a table model
    private static DefaultTableModel model(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
    }

    // creating panel
    private JPanel panel() {
        JPanel p = new JPanel(new BorderLayout(12, 12));
        p.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        return p;
    }

    // creating headings
    private JLabel header(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.BOLD, 22));
        return label;
    }

    // creating tables
    private JTable table(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setRowHeight(26);
        table.setAutoCreateRowSorter(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        return table;
    }

    // This contains the dashboard overview panel
    private JPanel createDashboardPanel() {
        JPanel p = panel();
        p.add(header("GymPro — Dashboard"), BorderLayout.NORTH);
        summary.setFont(new Font("SansSerif", Font.PLAIN, 16));
        p.add(summary, BorderLayout.CENTER);
        p.add(new JLabel("New registration → Pending → Activate (record payment) → Check in. Note: Frozen, expired, pending and cancelled members cannot enter."), BorderLayout.SOUTH);
        return p;
    }

    // Handles the member registration form
    private JPanel createMembersPanel() {
        JPanel p = panel();
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 7));
        JTextField name = new JTextField(13), email = new JTextField(16), phone = new JTextField(13);
        JComboBox<String> plan = new JComboBox<>(new String[]{"Basic", "Premium", "VIP"});
        JButton add = new JButton("Register (Pending)");
        form.add(new JLabel("Name"));
        form.add(name);
        form.add(new JLabel("Email"));
        form.add(email);
        form.add(new JLabel("Phone"));
        form.add(phone);
        form.add(new JLabel("Requested plan"));
        form.add(plan);
        form.add(add);
        add.addActionListener(e -> action(() -> {

            // This sends the form to the GymService and then registrations gets validated.
            Member m = gymService.register(name.getText(), email.getText(), phone.getText(), (String) plan.getSelectedItem());
            name.setText("");
            email.setText("");
            phone.setText("");
            JOptionPane.showMessageDialog(this, "Registered: " + m.getId() + "\nStatus: PENDING\nActivate membership in the Membership Management tab before check-in.", "Registration complete", JOptionPane.INFORMATION_MESSAGE);
        }, null));
        JPanel top = new JPanel(new BorderLayout(4, 4));
        top.add(header("Member Registration"), BorderLayout.NORTH);
        top.add(form, BorderLayout.CENTER);
        p.add(top, BorderLayout.NORTH);
        p.add(new JScrollPane(table(memberTableModel)), BorderLayout.CENTER);
        p.add(new JLabel("Member IDs are automatically generated. Registration does not activate a membership."), BorderLayout.SOUTH);
        return p;
    }

    // membership management
    private JPanel createMembershipsPanel() {
        JPanel p = panel();
        JTextField id = new JTextField(10);
        JComboBox<String> plan = new JComboBox<>(new String[]{"Basic", "Premium", "VIP"});
        JSpinner months = new JSpinner(new SpinnerNumberModel(1, 1, 24, 1));
        JButton activate = new JButton("Activate + Payment"), renew = new JButton("Renew + Payment"), freeze = new JButton("Freeze"), unfreeze = new JButton("Unfreeze"), cancel = new JButton("Cancel Permanently"), view = new JButton("Details");
        JPanel inputs = new JPanel(new FlowLayout(FlowLayout.LEFT, 9, 7));
        inputs.add(new JLabel("Member ID"));
        inputs.add(id);
        inputs.add(new JLabel("Membership Plan"));
        inputs.add(plan);
        inputs.add(new JLabel("Duration (months)"));
        inputs.add(months);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 9, 7));
        for (JButton b : new JButton[]{activate, renew, freeze, unfreeze, cancel, view}) buttons.add(b);
        JPanel controls = new JPanel(new BorderLayout());
        controls.add(inputs, BorderLayout.NORTH);
        controls.add(buttons, BorderLayout.CENTER);
        JPanel top = new JPanel(new BorderLayout());
        top.add(header("Membership Management"), BorderLayout.NORTH);
        top.add(controls, BorderLayout.CENTER);
        p.add(top, BorderLayout.NORTH);

        //activation and renewal
        activate.addActionListener(e -> action(() -> gymService.activate(id.getText(), (String) plan.getSelectedItem(), (Integer) months.getValue()), "Activated. Payment recorded and expiry date has been calculated."));
        renew.addActionListener(e -> action(

                () -> gymService.renew(
                        id.getText(),
                        (String) plan.getSelectedItem(),
                        (Integer) months.getValue()
                ),

                "Membership renewed. Payment recorded."

        ));

        // Freezes active memberships
        freeze.addActionListener(e -> action(() -> gymService.freeze(id.getText()), "Membership frozen. Expiry date remains the same."));

        //restores frozen memberships
        unfreeze.addActionListener(e -> action(() -> gymService.unfreeze(id.getText()), "Membership unfrozen."));

        // handles the cancellation process
        cancel.addActionListener(e -> {
            if (JOptionPane.showConfirmDialog(this, "Permanently cancel membership " + id.getText() + "? Note: This action cannot be undone.", "Confirm permanent cancellation", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION)
                action(() -> gymService.cancel(id.getText()), "Membership permanently cancelled. History is retained.");
        });
        view.addActionListener(e -> action(() -> {
            Member m = gymService.findMember(id.getText());
            JOptionPane.showMessageDialog(this, "ID: " + m.getId() + "\nName: " + m.getName() + "\nEmail: " + m.getEmail() + "\nPhone: " + m.getPhone() + "\nPlan: " + m.getPlan().getName() + "\nRate: €" + m.getPlan().getMonthlyPrice() + "/month\nExpiry: " + (m.getExpiryDate() == null ? "Not activated" : m.getExpiryDate()) + "\nStatus: " + m.getStatus(), "Membership details", JOptionPane.INFORMATION_MESSAGE);
        }, null));
        JTable t = table(memberTableModel);

        t.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && t.getSelectedRow() >= 0) {

                int index = t.convertRowIndexToModel(
                        t.getSelectedRow()
                );

                String memberId = String.valueOf(
                        memberTableModel.getValueAt(index, 0)
                );

                id.setText(memberId);

                Member member = gymService.findMember(memberId);

                plan.setSelectedItem(
                        member.getPlan().getName()
                );
            }
        });
        p.add(new JScrollPane(t), BorderLayout.CENTER);
        p.add(new JLabel("Please select a member in the table or enter an ID. Note: Cancellation is permanent; frozen memberships may still reach their initial expiry date."), BorderLayout.SOUTH);
        return p;
    }

    // check-in Tab
    private JPanel checkIn() {
        JPanel p = panel();
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        JTextField id = new JTextField(12);
        JButton checkIn = new JButton("Check In Member");
        form.add(new JLabel("Member ID"));
        form.add(id);
        form.add(checkIn);

        checkIn.addActionListener(e -> action(() -> gymService.checkIn(id.getText()), "Check-in succesful and now recorded in history."));
        JPanel top = new JPanel(new BorderLayout());
        top.add(header("Member Check-in"), BorderLayout.NORTH);
        top.add(form, BorderLayout.CENTER);
        p.add(top, BorderLayout.NORTH);
        JTextArea info = new JTextArea("CHECK-IN POLICY\n\n1. A registered member initially starts as PENDING.\n\n2. Activate membership and record the selected plan, duration and payment.\n\n3. Member has to be ACTIVE, not frozen or expired.\n\n4. Only one check-in per member per local calendar day.\n\n5. Every successful entry is saved in Check-in History and Reports.");
        info.setEditable(false);
        info.setFont(new Font("SansSerif", Font.PLAIN, 17));
        info.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        p.add(new JScrollPane(info), BorderLayout.CENTER);
        return p;
    }


    // check in history
    private JPanel checkInHistory() {
        JPanel p = panel();
        JPanel tools = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton search = new JButton("Filter by ID"), clear = new JButton("Show All"), export = new JButton("Export CSV");
        tools.add(new JLabel("Member ID"));
        tools.add(historyMemberFilter);
        tools.add(search);
        tools.add(clear);
        tools.add(export);
        tools.add(historyCount);
        search.addActionListener(e -> refreshHistory());
        clear.addActionListener(e -> {
            historyMemberFilter.setText("");
            refreshHistory();
        });
        export.addActionListener(e -> exportTableToCsv(checkInTableModel, "checkin-history.csv"));
        JPanel top = new JPanel(new BorderLayout());
        top.add(header("Check-in History"), BorderLayout.NORTH);
        top.add(tools, BorderLayout.CENTER);
        p.add(top, BorderLayout.NORTH);
        p.add(new JScrollPane(table(checkInTableModel)), BorderLayout.CENTER);
        return p;
    }


    // payments and activity reports
    private JPanel createPaymentsPanel() {
        JPanel p = panel();
        p.add(header("Payments / Billing History"), BorderLayout.NORTH);
        p.add(new JScrollPane(table(paymentTableModel)), BorderLayout.CENTER);
        p.add(new JLabel("Amounts are recorded automatically on activation and renewal"), BorderLayout.SOUTH);
        return p;
    }

    private JPanel reports() {
        JPanel p = panel();
        JPanel tools = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        JButton filter = new JButton("Apply Filters"), clear = new JButton("Clear"), export = new JButton("Export CSV");
        tools.add(new JLabel("Activity"));
        tools.add(reportFilter);
        tools.add(new JLabel("Member ID"));
        tools.add(reportMemberFilter);
        tools.add(filter);
        tools.add(clear);
        tools.add(export);
        tools.add(reportCount);
        filter.addActionListener(e -> refreshReports());
        clear.addActionListener(e -> {
            reportFilter.setSelectedIndex(0);
            reportMemberFilter.setText("");
            refreshReports();
        });
        export.addActionListener(e -> exportTableToCsv(activityTableModel, "gympro-activity-report.csv"));
        JPanel top = new JPanel(new BorderLayout());
        top.add(header("Reports — System Activity Log"), BorderLayout.NORTH);
        top.add(tools, BorderLayout.CENTER);
        p.add(top, BorderLayout.NORTH);
        p.add(new JScrollPane(table(activityTableModel)), BorderLayout.CENTER);
        p.add(new JLabel("History of successful registration, activation, payments, renewals, freezes, unfreezes, cancellations and check-ins."), BorderLayout.SOUTH);
        return p;
    }


    private void action(Runnable operation, String message) {
        try {
            operation.run();
            refreshDashboardAndTables();
            if (message != null)
                JOptionPane.showMessageDialog(this, message, "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (RuntimeException ex) {
            refreshDashboardAndTables();
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error: action could not be completed", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void refreshDashboardAndTables() {
        summary.setText("<html><div style='padding:20px;line-height:1.75'>" +
                "<h2>Membership Overview</h2>" +
                "<p>Total registered: <b>" + gymService.getMembers().size() + "</b></p>" +
                "<p>Pending activation: <b>" + gymService.pendingCount() + "</b></p>" +
                "<p>Active: <b>" + gymService.activeCount() + "</b></p>" +
                "<p>Frozen: <b>" + gymService.frozenCount() + "</b></p>" +
                "<p>Expired: <b>" + gymService.expiredCount() + "</b></p>" +
                "<p>Cancelled: <b>" + gymService.cancelledCount() + "</b></p>" +
                "<p>Total successful check-ins: <b>" + gymService.getCheckIns().size() + "</b></p>" +
                "<p>Recorded demo payments: <b>€" + gymService.revenue() + "</b></p>" +
                "<p>Logged activities: <b>" + gymService.getActivities().size() + "</b></p></div></html>");
        memberTableModel.setRowCount(0);
        for (Member member : gymService.getMembers())
            memberTableModel.addRow(new Object[]{
                    member.getId(),
                    member.getName(),
                    member.getEmail(),
                    member.getPhone(),
                    member.getPlan().getName(),
                    member.getExpiryDate() == null
                            ? "—"
                            : member.getExpiryDate(),
                    member.getStatus()
            });
        paymentTableModel.setRowCount(0);
        for (Payment pay : gymService.getPayments())
            paymentTableModel.addRow(new Object[]{pay.memberId(), pay.amountEuros(), pay.purpose(), pay.timestamp().format(FORMAT)});
        refreshHistory();
        refreshReports();
    }

    // refresh history and reports
    private void refreshHistory() {
        String filter = historyMemberFilter.getText().trim();
        checkInTableModel.setRowCount(0);
        List<CheckIn> all = new ArrayList<>(gymService.getCheckIns());
        all.sort((a, b) -> b.checkInTime().compareTo(a.checkInTime()));
        for (CheckIn c : all)
            if (filter.isEmpty() || c.memberId().toLowerCase().contains(filter.toLowerCase())) {
                String memberName;
                try {
                    memberName = gymService.findMember(c.memberId()).getName();
                } catch (IllegalArgumentException ex) {
                    memberName = "Unknown";
                }
                checkInTableModel.addRow(new Object[]{c.memberId(), memberName, c.checkInTime().format(FORMAT)});
            }
        historyCount.setText("Entries: " + checkInTableModel.getRowCount());
    }

    private void refreshReports() {
        String action = (String) reportFilter.getSelectedItem();
        String id = reportMemberFilter.getText().trim();
        activityTableModel.setRowCount(0);
        List<ActivityHistory> all = new ArrayList<>(gymService.getActivities());
        all.sort((a, b) -> b.timestamp().compareTo(a.timestamp()));
        for (ActivityHistory a : all)
            if (("All activities".equals(action) || a.action().equals(action)) &&
                    (id.isEmpty() || a.memberId().toLowerCase().contains(id.toLowerCase())))
                activityTableModel.addRow(new Object[]{a.timestamp().format(FORMAT), a.action(), a.memberId(), a.details()});
        reportCount.setText("Events: " + activityTableModel.getRowCount());
    }

    // exporting CSV files
    private void exportTableToCsv(DefaultTableModel model, String filename) {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File(filename));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        Path target = chooser.getSelectedFile().toPath();
        if (Files.exists(target) && JOptionPane.showConfirmDialog(this, "Overwrite existing file?", "Confirm export", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION)
            return;
        StringBuilder csv = new StringBuilder();
        for (int col = 0; col < model.getColumnCount(); col++) {
            if (col > 0) csv.append(',');
            csv.append(csvCell(model.getColumnName(col)));
        }
        csv.append('\n');
        for (int row = 0; row < model.getRowCount(); row++) {
            for (int col = 0; col < model.getColumnCount(); col++) {
                if (col > 0) csv.append(',');
                csv.append(csvCell(String.valueOf(model.getValueAt(row, col))));
            }
            csv.append('\n');
        }
        try {
            Files.writeString(target, csv.toString(), StandardCharsets.UTF_8);
            JOptionPane.showMessageDialog(this, "Exported to: " + target);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Export failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static String csvCell(String text) {
        // this treats strings beginning with spreadsheet formula characters as literal text.
        if (text.matches("^[=+@\\-].*")) text = "'" + text;
        return '"' + text.replace("\"", "\"\"") + '"';
    }
}

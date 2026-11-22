package communityapp.presentation;

import communityapp.business.ServiceRequestService;
import communityapp.business.UserAccountService;
import communityapp.model.ServiceRequest;
import communityapp.model.User;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;

public class DepartmentUI extends JFrame {
    private final UserAccountService accountService;
    private final ServiceRequestService requestService;
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Issue", "Location", "Description", "Department", "Status", "Assigned Worker"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);
    private final JComboBox<String> statusBox = new JComboBox<>(
            new String[]{"OPEN", "IN_PROGRESS", "RESOLVED"});
    private final JComboBox<String> workerBox = new JComboBox<>();
    private final Map<Integer, String> workerNames = new LinkedHashMap<>();
    private final Map<String, Integer> workerIds = new LinkedHashMap<>();

    public DepartmentUI(UserAccountService accountService, ServiceRequestService requestService) {
        this.accountService = accountService;
        this.requestService = requestService;
        setTitle("Department Service Requests");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        String department = accountService.getCurrentUser().getDepartment();
        JLabel heading = new JLabel("Department: " + department);

        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        statusPanel.add(new JLabel("New status:"));
        statusPanel.add(statusBox);
        statusPanel.add(new JLabel("Worker:"));
        statusPanel.add(workerBox);

        JButton refreshButton = new JButton("Refresh");
        JButton updateButton = new JButton("Update Status");
        JButton assignButton = new JButton("Assign Worker");
        JButton reportButton = new JButton("Generate Report");
        JButton logoutButton = new JButton("Log Out");
        refreshButton.addActionListener(e -> loadRequests());
        updateButton.addActionListener(e -> updateSelectedStatus());
        assignButton.addActionListener(e -> assignSelectedWorker());
        reportButton.addActionListener(e -> generateReport());
        logoutButton.addActionListener(e -> logout());

        JPanel buttons = new JPanel();
        buttons.add(refreshButton);
        buttons.add(updateButton);
        buttons.add(assignButton);
        buttons.add(reportButton);
        buttons.add(logoutButton);

        JPanel top = new JPanel(new BorderLayout());
        top.add(heading, BorderLayout.WEST);
        top.add(statusPanel, BorderLayout.EAST);

        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        root.add(top, BorderLayout.NORTH);
        root.add(new JScrollPane(table), BorderLayout.CENTER);
        root.add(buttons, BorderLayout.SOUTH);
        setContentPane(root);
        setSize(900, 520);
        setLocationRelativeTo(null);
        loadWorkers();
        loadRequests();
    }

    private void loadWorkers() {
        workerBox.removeAllItems();
        workerNames.clear();
        workerIds.clear();
        workerBox.addItem("Select worker");
        for (User worker : requestService.listWorkers(accountService.getCurrentUser())) {
            workerNames.put(worker.getId(), worker.getName());
            workerIds.put(worker.getName(), worker.getId());
            workerBox.addItem(worker.getName());
        }
    }

    private void loadRequests() {
        model.setRowCount(0);
        String department = accountService.getCurrentUser().getDepartment();
        List<ServiceRequest> requests = requestService.listForDepartment(department);
        for (ServiceRequest request : requests) {
            String assignedWorker = request.getAssignedWorkerId() == null
                    ? "Unassigned"
                    : workerNames.getOrDefault(request.getAssignedWorkerId(), "Worker #" + request.getAssignedWorkerId());
            model.addRow(new Object[]{
                    request.getId(), request.getCategory(), request.getLocation(),
                    request.getDescription(), request.getDepartment(), request.getStatus(), assignedWorker
            });
        }
    }

    private void updateSelectedStatus() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a service request first.");
            return;
        }
        int modelRow = table.convertRowIndexToModel(row);
        int requestId = (int) model.getValueAt(modelRow, 0);
        String status = (String) statusBox.getSelectedItem();
        String error = requestService.updateStatus(
                accountService.getCurrentUser(), requestId, status);
        if (error == null) {
            JOptionPane.showMessageDialog(this, "Request status updated.");
            loadRequests();
        } else {
            JOptionPane.showMessageDialog(this, error, "Update Status", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void assignSelectedWorker() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a service request first.");
            return;
        }
        int modelRow = table.convertRowIndexToModel(row);
        int requestId = (int) model.getValueAt(modelRow, 0);
        String status = (String) model.getValueAt(modelRow, 5);
        if (!"IN_PROGRESS".equals(status)) {
            JOptionPane.showMessageDialog(this,
                    "Only in-progress service requests can be assigned.",
                    "Assign Worker", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String workerName = (String) workerBox.getSelectedItem();
        Integer workerId = workerIds.get(workerName);
        String error = workerId == null
                ? "Select a worker."
                : requestService.assignWorker(accountService.getCurrentUser(), requestId, workerId);
        if (error == null) {
            JOptionPane.showMessageDialog(this, "Worker assigned.");
            loadRequests();
        } else {
            JOptionPane.showMessageDialog(this, error, "Assign Worker", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void generateReport() {
        try {
            JTextField startField = new JTextField(10);
            JTextField endField = new JTextField(10);
            startField.setToolTipText("yyyy-MM-dd");
            endField.setToolTipText("yyyy-MM-dd");
            JPanel fields = new JPanel(new GridLayout(2, 2, 8, 8));
            fields.add(new JLabel("Start date:"));
            fields.add(startField);
            fields.add(new JLabel("End date:"));
            fields.add(endField);
            int choice = JOptionPane.showConfirmDialog(this, fields,
                    "Report Date Range", JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE);
            if (choice != JOptionPane.OK_OPTION) {
                return;
            }

            java.time.LocalDateTime start = parseStartDate(startField.getText());
            java.time.LocalDateTime end = parseEndDate(endField.getText());
            ServiceRequestService.DepartmentReport report =
                    requestService.generateDepartmentReport(
                            accountService.getCurrentUser(), start, end);
            JOptionPane.showMessageDialog(this, report.toDisplayText(),
                    "Department Report", JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException | IllegalStateException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(),
                    "Department Report", JOptionPane.ERROR_MESSAGE);
        }
    }

    private java.time.LocalDateTime parseStartDate(String text) {
        if (text == null || text.trim().isEmpty()) {
            return null;
        }
        try {
            return java.time.LocalDate.parse(text.trim(),
                    java.time.format.DateTimeFormatter.ISO_LOCAL_DATE).atStartOfDay();
        } catch (java.time.format.DateTimeParseException e) {
            throw new IllegalArgumentException("Enter start date as yyyy-MM-dd.");
        }
    }

    private java.time.LocalDateTime parseEndDate(String text) {
        if (text == null || text.trim().isEmpty()) {
            return null;
        }
        try {
            return java.time.LocalDate.parse(text.trim(),
                    java.time.format.DateTimeFormatter.ISO_LOCAL_DATE).atTime(23, 59, 59);
        } catch (java.time.format.DateTimeParseException e) {
            throw new IllegalArgumentException("Enter end date as yyyy-MM-dd.");
        }
    }

    private void logout() {
        accountService.logout();
        new LoginUI(accountService,
                new communityapp.business.EventRegistrationService(),
                requestService).setVisible(true);
        dispose();
    }
}

package communityapp.presentation;

import communityapp.business.ServiceRequestService;
import communityapp.business.UserAccountService;
import communityapp.model.ServiceRequest;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class AdminServiceRequestUI extends JDialog {
    private final UserAccountService accountService;
    private final ServiceRequestService requestService;
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Issue", "Location", "Description", "Status", "Department"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);
    private final JComboBox<String> departmentBox = new JComboBox<>(
            ServiceRequestService.DEPARTMENTS.toArray(new String[0]));

    public AdminServiceRequestUI(Frame owner, UserAccountService accountService,
                                 ServiceRequestService requestService) {
        super(owner, "Service Request Departments", true);
        this.accountService = accountService;
        this.requestService = requestService;

        JButton refreshButton = new JButton("Refresh");
        JButton assignButton = new JButton("Assign Department");
        JButton closeButton = new JButton("Close");
        refreshButton.addActionListener(e -> loadRequests());
        assignButton.addActionListener(e -> assignDepartment());
        closeButton.addActionListener(e -> dispose());

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        controls.add(new JLabel("Department:"));
        controls.add(departmentBox);

        JPanel buttons = new JPanel();
        buttons.add(refreshButton);
        buttons.add(assignButton);
        buttons.add(closeButton);

        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        root.add(controls, BorderLayout.NORTH);
        root.add(new JScrollPane(table), BorderLayout.CENTER);
        root.add(buttons, BorderLayout.SOUTH);
        setContentPane(root);
        setSize(900, 520);
        setLocationRelativeTo(owner);
        loadRequests();
    }

    private void loadRequests() {
        model.setRowCount(0);
        if (accountService.getCurrentUser() == null || !accountService.getCurrentUser().isAdmin()) {
            return;
        }
        for (ServiceRequest request : requestService.listAll()) {
            model.addRow(new Object[]{
                    request.getId(), request.getCategory(), request.getLocation(),
                    request.getDescription(), request.getStatus(), request.getDepartment()
            });
        }
    }

    private void assignDepartment() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a service request first.");
            return;
        }
        int modelRow = table.convertRowIndexToModel(row);
        int requestId = (int) model.getValueAt(modelRow, 0);
        String department = (String) departmentBox.getSelectedItem();
        String error = requestService.assignDepartment(
                accountService.getCurrentUser(), requestId, department);
        if (error == null) {
            JOptionPane.showMessageDialog(this, "Request assigned to " + department + ".");
            loadRequests();
        } else {
            JOptionPane.showMessageDialog(this, error,
                    "Assign Department", JOptionPane.ERROR_MESSAGE);
        }
    }
}

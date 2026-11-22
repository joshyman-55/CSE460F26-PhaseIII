package communityapp.presentation;

import communityapp.business.ServiceRequestService;
import communityapp.model.ServiceRequest;
import communityapp.model.User;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class ServiceRequestUI  extends JFrame {
    private final ServiceRequestService requestService;
    private final User user;

    private final JComboBox<String> categoryBox = new JComboBox<>(ServiceRequestService.CATEGORIES.toArray(new String[0]));
    private final JTextField locationField = new JTextField(25);
    private final JTextArea descriptionArea = new JTextArea(4, 25);

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Issue", "Location", "Department", "Status", "Submitted", "Last Updated"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    public ServiceRequestUI(ServiceRequestService requestService, User user) {
        this.requestService = requestService;
        this.user = user;
        setTitle("Service Requests");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel fields = new JPanel(new GridLayout(2, 2, 8, 8));
        fields.add(new JLabel("Issue type:"));
        fields.add(categoryBox);
        fields.add(new JLabel("Location:"));
        fields.add(locationField);

        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        JPanel descPanel = new JPanel(new BorderLayout(4, 4));
        descPanel.add(new JLabel("Description:"), BorderLayout.NORTH);
        descPanel.add(new JScrollPane(descriptionArea), BorderLayout.CENTER);

        JButton submitButton = new JButton("Submit Request");
        submitButton.addActionListener(e -> onSubmit());
        JPanel submitRow = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        submitRow.add(submitButton);

        JPanel form = new JPanel(new BorderLayout(8, 8));
        form.setBorder(BorderFactory.createTitledBorder("Report a City Issue"));
        form.add(fields, BorderLayout.NORTH);
        form.add(descPanel, BorderLayout.CENTER);
        form.add(submitRow, BorderLayout.SOUTH);

        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBorder(BorderFactory.createTitledBorder("All Service Requests"));
        tablePanel.add(new JScrollPane(new JTable(model)), BorderLayout.CENTER);

        JButton refreshButton = new JButton("Refresh");
        JButton closeButton = new JButton("Close");
        refreshButton.addActionListener(e -> loadRequests());
        closeButton.addActionListener(e -> dispose());
        JPanel buttons = new JPanel();
        buttons.add(refreshButton);
        buttons.add(closeButton);

        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        root.add(form, BorderLayout.NORTH);
        root.add(tablePanel, BorderLayout.CENTER);
        root.add(buttons, BorderLayout.SOUTH);
        setContentPane(root);
        setSize(820, 560);
        setLocationRelativeTo(null);
        loadRequests();
    }

    private void onSubmit() {
        String error = requestService.submit(user, (String) categoryBox.getSelectedItem(),
                locationField.getText(), descriptionArea.getText());
        if (error == null) {
            JOptionPane.showMessageDialog(this, "Request submitted! You can track it below.");
            locationField.setText("");
            descriptionArea.setText("");
            loadRequests();
        } else {
            JOptionPane.showMessageDialog(this, error, "Submit Request", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadRequests() {
        model.setRowCount(0);
        for (ServiceRequest r : requestService.listAll()) {
            model.addRow(new Object[]{r.getId(), r.getCategory(), r.getLocation(), r.getDepartment(),
                    statusLabel(r.getStatus()), r.getCreatedAt().format(ServiceRequest.DISPLAY),
                    r.getUpdatedAt().format(ServiceRequest.DISPLAY)});
        }
    }

    private String statusLabel(String status) {
        switch (status) {
            case "OPEN":
                return "Open";
            case "IN_PROGRESS":
                return "In Progress";
            case "RESOLVED":
                return "Resolved";
            default:
                return status;
        }
    }
}

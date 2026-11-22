package communityapp.presentation;

import communityapp.business.EmergencyAlertService;
import communityapp.model.EmergencyAlert;
import communityapp.model.User;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;

public class EmergencyAlertUI extends JFrame {
    private final EmergencyAlertService alertService;
    private final User citizen;
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Type", "Severity", "Title", "Message", "Detected"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);

    public EmergencyAlertUI(EmergencyAlertService alertService, User citizen) {
        this.alertService = alertService;
        this.citizen = citizen;
        setTitle("Emergency Alerts");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JButton refreshButton = new JButton("Refresh");
        JButton acknowledgeButton = new JButton("Acknowledge");
        JButton closeButton = new JButton("Close");
        refreshButton.addActionListener(e -> loadAlerts());
        acknowledgeButton.addActionListener(e -> acknowledge());
        closeButton.addActionListener(e -> dispose());

        JPanel buttons = new JPanel();
        buttons.add(refreshButton);
        buttons.add(acknowledgeButton);
        buttons.add(closeButton);

        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        root.add(new JLabel("Active weather and safety alerts"), BorderLayout.NORTH);
        root.add(new JScrollPane(table), BorderLayout.CENTER);
        root.add(buttons, BorderLayout.SOUTH);
        setContentPane(root);
        setSize(900, 480);
        setLocationRelativeTo(null);
        loadAlerts();
    }

    private void loadAlerts() {
        model.setRowCount(0);
        DateTimeFormatter display = DateTimeFormatter.ofPattern("MMM d, yyyy h:mm a");
        for (EmergencyAlert alert : alertService.listActive(citizen)) {
            model.addRow(new Object[]{
                    alert.getId(), alert.getAlertType(), alert.getSeverity(),
                    alert.getTitle(), alert.getMessage(),
                    alert.getDetectedAt().format(display)
            });
        }
    }

    private void acknowledge() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select an alert first.");
            return;
        }
        int alertId = (int) model.getValueAt(table.convertRowIndexToModel(row), 0);
        if (alertService.markRead(citizen, alertId)) {
            JOptionPane.showMessageDialog(this, "Alert acknowledged.");
        }
    }
}

package communityapp.presentation;

import communityapp.business.UserAccountService;
import communityapp.model.User;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class AdminUI extends JDialog {
    private final UserAccountService accountService;
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Name", "Email"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);

    public AdminUI(Frame owner, UserAccountService accountService) {
        super(owner, "Admin Approvals", true);
        this.accountService = accountService;

        JButton refreshButton = new JButton("Refresh");
        JButton approveButton = new JButton("Approve Selected");
        JButton closeButton = new JButton("Close");
        refreshButton.addActionListener(e -> loadRequests());
        approveButton.addActionListener(e -> approveSelected());
        closeButton.addActionListener(e -> dispose());

        JPanel buttons = new JPanel();
        buttons.add(refreshButton);
        buttons.add(approveButton);
        buttons.add(closeButton);

        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        root.add(new JLabel("Pending admin account requests"), BorderLayout.NORTH);
        root.add(new JScrollPane(table), BorderLayout.CENTER);
        root.add(buttons, BorderLayout.SOUTH);
        setContentPane(root);
        setSize(520, 300);
        setLocationRelativeTo(owner);
        loadRequests();
    }

    private void loadRequests() {
        model.setRowCount(0);
        try {
            List<User> users = accountService.getPendingAdminAccounts();
            for (User user : users) {
                model.addRow(new Object[]{user.getId(), user.getName(), user.getEmail()});
            }
        } catch (IllegalStateException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Admin Approvals", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void approveSelected() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select an admin request first.");
            return;
        }
        int accountId = (int) model.getValueAt(table.convertRowIndexToModel(row), 0);
        try {
            if (accountService.approveAdminAccount(accountId)) {
                JOptionPane.showMessageDialog(this, "Admin account approved.");
                loadRequests();
            } else {
                JOptionPane.showMessageDialog(this, "The request is no longer pending or could not be approved.",
                        "Admin Approvals", JOptionPane.ERROR_MESSAGE);
                loadRequests();
            }
        } catch (IllegalStateException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Admin Approvals", JOptionPane.ERROR_MESSAGE);
        }
    }
}

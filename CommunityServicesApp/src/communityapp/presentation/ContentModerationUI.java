package communityapp.presentation;

import communityapp.business.ContentModerationService;
import communityapp.business.UserAccountService;
import communityapp.model.FlaggedContent;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

public class ContentModerationUI extends JDialog {
    private final UserAccountService accountService;
    private final ContentModerationService moderationService;
    private final Map<Integer, FlaggedContent> items = new HashMap<>();
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Queue ID", "Type", "Content ID", "Reason", "Summary", "Flagged"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);

    public ContentModerationUI(Frame owner, UserAccountService accountService) {
        super(owner, "Flagged Content Queue", true);
        this.accountService = accountService;
        this.moderationService = new ContentModerationService();

        JButton refreshButton = new JButton("Refresh");
        JButton approveButton = new JButton("Approve");
        JButton removeButton = new JButton("Remove");
        JButton closeButton = new JButton("Close");
        refreshButton.addActionListener(e -> loadQueue());
        approveButton.addActionListener(e -> approveSelected());
        removeButton.addActionListener(e -> removeSelected());
        closeButton.addActionListener(e -> dispose());

        JPanel buttons = new JPanel();
        buttons.add(refreshButton);
        buttons.add(approveButton);
        buttons.add(removeButton);
        buttons.add(closeButton);

        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        root.add(new JLabel("Pending flagged content"), BorderLayout.NORTH);
        root.add(new JScrollPane(table), BorderLayout.CENTER);
        root.add(buttons, BorderLayout.SOUTH);
        setContentPane(root);
        setSize(900, 520);
        setLocationRelativeTo(owner);
        loadQueue();
    }

    private void loadQueue() {
        model.setRowCount(0);
        items.clear();
        DateTimeFormatter display = DateTimeFormatter.ofPattern("MMM d, yyyy h:mm a");
        try {
            for (FlaggedContent item : moderationService.listQueue(accountService.getCurrentUser())) {
                items.put(item.getId(), item);
                model.addRow(new Object[]{
                        item.getId(), item.getContentType(), item.getContentId(),
                        item.getReason(), item.getSummary(),
                        item.getFlaggedAt().format(display)
                });
            }
        } catch (IllegalStateException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(),
                    "Flagged Content", JOptionPane.ERROR_MESSAGE);
        }
    }

    private FlaggedContent getSelectedItem() {
        int row = table.getSelectedRow();
        if (row == -1) {
            return null;
        }
        int queueId = (int) model.getValueAt(table.convertRowIndexToModel(row), 0);
        return items.get(queueId);
    }

    private void approveSelected() {
        FlaggedContent item = getSelectedItem();
        if (item == null) {
            JOptionPane.showMessageDialog(this, "Select a flagged item first.");
            return;
        }
        try {
            String error = moderationService.approve(accountService.getCurrentUser(), item.getId());
            if (error == null) {
                JOptionPane.showMessageDialog(this, "Flagged item approved.");
                loadQueue();
            } else {
                JOptionPane.showMessageDialog(this, error,
                        "Flagged Content", JOptionPane.ERROR_MESSAGE);
            }
        } catch (IllegalStateException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(),
                    "Flagged Content", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void removeSelected() {
        FlaggedContent item = getSelectedItem();
        if (item == null) {
            JOptionPane.showMessageDialog(this, "Select a flagged item first.");
            return;
        }
        int choice = JOptionPane.showConfirmDialog(this,
                "Remove this " + item.getContentType().toLowerCase().replace('_', ' ') + "?",
                "Remove Flagged Content", JOptionPane.YES_NO_OPTION);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            String error = moderationService.remove(accountService.getCurrentUser(), item);
            if (error == null) {
                JOptionPane.showMessageDialog(this, "Flagged content removed.");
                loadQueue();
            } else {
                JOptionPane.showMessageDialog(this, error,
                        "Flagged Content", JOptionPane.ERROR_MESSAGE);
            }
        } catch (IllegalStateException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(),
                    "Flagged Content", JOptionPane.ERROR_MESSAGE);
        }
    }
}

package communityapp.presentation;

import communityapp.business.EventRegistrationService;
import communityapp.business.UserAccountService;
import communityapp.model.Event;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.TableRowSorter;
import java.util.regex.Pattern;
import java.util.Set;

public class EventUI extends JFrame {
    private final UserAccountService accountService;
    private final EventRegistrationService eventService;
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Event", "Date", "Location", "Capacity", "Spots Left", "Registered"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable table = new JTable(model);

    public EventUI(UserAccountService accountService, EventRegistrationService eventService) {
        this.accountService = accountService;
        this.eventService = eventService;
        setTitle("Community Events");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JLabel welcome = new JLabel("Welcome, " + accountService.getCurrentUser().getName());
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);
        JTextField searchField = new JTextField(20);
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            private void filter() {
                String text = searchField.getText().trim();
                sorter.setRowFilter(text.isEmpty() ? null : RowFilter.regexFilter("(?i)" + Pattern.quote(text), 1));
            }
            public void insertUpdate(DocumentEvent e) {
                filter();
            }
            public void removeUpdate(DocumentEvent e) {
                filter();
            }
            public void changedUpdate(DocumentEvent e) {
                filter();
            }
        });
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(searchField);
        JPanel top = new JPanel(new BorderLayout());
        top.add(welcome, BorderLayout.WEST);
        top.add(searchPanel, BorderLayout.EAST);

        JButton refreshButton = new JButton("Refresh");
        JButton logoutButton = new JButton("Log Out");
        JButton registerButton = new JButton("Register");
        JButton cancelButton = new JButton("Cancel Registration");
        registerButton.addActionListener(e -> onRegister());
        cancelButton.addActionListener(e -> onCancel());
        refreshButton.addActionListener(e -> loadEvents());
        logoutButton.addActionListener(e -> onLogout());
        JPanel buttons = new JPanel();
        buttons.add(refreshButton);
        buttons.add(registerButton);
        buttons.add(cancelButton);
        if (accountService.getCurrentUser().isAdmin()) {
            JButton manageEventsButton = new JButton("Manage Events");
            manageEventsButton.addActionListener(e -> {
                new EventManagementUI(this, accountService, eventService).setVisible(true);
                loadEvents();
            });
            buttons.add(manageEventsButton);
            JButton approvalsButton = new JButton("Admin Approvals");
            approvalsButton.addActionListener(e -> new AdminUI(this, accountService).setVisible(true));
            buttons.add(approvalsButton);
        }
        buttons.add(logoutButton);

        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        root.add(top, BorderLayout.NORTH);
        root.add(new JScrollPane(table), BorderLayout.CENTER);
        root.add(buttons, BorderLayout.SOUTH);
        setContentPane(root);
        setSize(760, 400);
        setLocationRelativeTo(null);
        loadEvents();
    }

    private void loadEvents() {
        model.setRowCount(0);
        Set<Integer> registered = eventService.getRegisteredEventIds(accountService.getCurrentUser());
        for (Event event : eventService.listEvents()) {
            model.addRow(new Object[]{event.getId(), event.getTitle(), event.getDateTime().format(Event.DISPLAY),
                    event.getLocation(), event.getCapacity(), event.getSpotsLeft(),
                    registered.contains(event.getId()) ? "Yes" : ""});
        }
    }

    private int getSelectedEventId() {
        int row = table.getSelectedRow();
        if (row == -1) {
            return -1;
        }
        int modelRow = table.convertRowIndexToModel(row);
        return (int) model.getValueAt(modelRow, 0);
    }

    private void onRegister() {
        int eventId = getSelectedEventId();
        if (eventId == -1) {
            JOptionPane.showMessageDialog(this, "Select an event first.");
            return;
        }
        String error = eventService.register(accountService.getCurrentUser(), eventId);
        if (error == null) {
            JOptionPane.showMessageDialog(this, "You're registered!");
        } else {
            JOptionPane.showMessageDialog(this, error, "Register", JOptionPane.ERROR_MESSAGE);
        }
        loadEvents();
    }

    private void onCancel() {
        int eventId = getSelectedEventId();
        if (eventId == -1) {
            JOptionPane.showMessageDialog(this, "Select an event first.");
            return;
        }
        String error = eventService.cancel(accountService.getCurrentUser(), eventId);
        if (error == null) {
            JOptionPane.showMessageDialog(this, "Your registration was cancelled.");
        } else {
            JOptionPane.showMessageDialog(this, error, "Cancel Registration", JOptionPane.ERROR_MESSAGE);
        }
        loadEvents();
    }

    private void onLogout() {
        accountService.logout();
        new LoginUI(accountService, eventService).setVisible(true);
        dispose();
    }
}

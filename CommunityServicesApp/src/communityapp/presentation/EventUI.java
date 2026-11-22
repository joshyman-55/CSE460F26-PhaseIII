package communityapp.presentation;

import communityapp.business.EventRegistrationService;
import communityapp.business.ServiceRequestService;
import communityapp.business.VolunteerRegistrationService;
import communityapp.business.TransportationService;
import communityapp.business.EmergencyAlertService;
import communityapp.business.UserAccountService;
import communityapp.model.Event;
import communityapp.model.EmergencyAlert;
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
    private final ServiceRequestService requestService;
    private final VolunteerRegistrationService volunteerService =
            new VolunteerRegistrationService();
    private final TransportationService transportationService =
            new TransportationService();
    private final EmergencyAlertService alertService =
            new EmergencyAlertService();
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Event", "Date", "Location", "Capacity", "Spots Left", "Registered"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable table = new JTable(model);
    private javax.swing.Timer alertTimer;

    public EventUI(UserAccountService accountService, EventRegistrationService eventService,
                   ServiceRequestService requestService) {
        this.accountService = accountService;
        this.eventService = eventService;
        this.requestService = requestService;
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
        if (accountService.getCurrentUser().isCitizen()) {
            JButton emergencyAlertsButton = new JButton("Emergency Alerts");
            emergencyAlertsButton.addActionListener(e ->
                    new EmergencyAlertUI(alertService,
                            accountService.getCurrentUser()).setVisible(true));
            buttons.add(emergencyAlertsButton);
            JButton serviceRequestsButton = new JButton("Service Requests");
            serviceRequestsButton.addActionListener(e ->
                    new ServiceRequestUI(requestService, accountService.getCurrentUser()).setVisible(true));
            buttons.add(serviceRequestsButton);
            JButton volunteerButton = new JButton("Volunteer Initiatives");
            volunteerButton.addActionListener(e ->
                    new VolunteerInitiativeUI(volunteerService,
                            accountService.getCurrentUser()).setVisible(true));
            buttons.add(volunteerButton);
            JButton transportationButton = new JButton("Transportation");
            transportationButton.addActionListener(e ->
                    new TransportationUI(transportationService,
                            accountService.getCurrentUser()).setVisible(true));
            buttons.add(transportationButton);
        }
        if (accountService.getCurrentUser().isAdmin()) {
            JButton broadcastAlertButton = new JButton("Broadcast Alert");
            broadcastAlertButton.addActionListener(e ->
                    new AdminEmergencyAlertUI(this, accountService, alertService).setVisible(true));
            buttons.add(broadcastAlertButton);
            JButton statisticsButton = new JButton("Statistics");
            statisticsButton.addActionListener(e ->
                    new AdminStatisticsUI(this, accountService).setVisible(true));
            buttons.add(statisticsButton);
            JButton moderationButton = new JButton("Flagged Content");
            moderationButton.addActionListener(e ->
                    new ContentModerationUI(this, accountService).setVisible(true));
            buttons.add(moderationButton);
            JButton manageEventsButton = new JButton("Manage Events");
            manageEventsButton.addActionListener(e -> {
                new EventManagementUI(this, accountService, eventService).setVisible(true);
                loadEvents();
                if (accountService.getCurrentUser().isCitizen()) {
                    checkForEmergencyAlerts();
                    alertTimer = new javax.swing.Timer(30000, timerEvent -> checkForEmergencyAlerts());
                    alertTimer.start();
                }
            });
            buttons.add(manageEventsButton);
            JButton approvalsButton = new JButton("Admin Approvals");
            approvalsButton.addActionListener(e -> new AdminUI(this, accountService).setVisible(true));
            buttons.add(approvalsButton);
            JButton serviceRequestsButton = new JButton("Service Requests");
            serviceRequestsButton.addActionListener(e ->
                    new AdminServiceRequestUI(this, accountService, requestService).setVisible(true));
            buttons.add(serviceRequestsButton);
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

    private void checkForEmergencyAlerts() {
        for (EmergencyAlert alert : alertService.listUnread(accountService.getCurrentUser())) {
            String text = "[" + alert.getSeverity() + "] " + alert.getTitle()
                    + "\n" + alert.getMessage();
            JOptionPane.showMessageDialog(this, text,
                    "Emergency Alert: " + alert.getAlertType(),
                    JOptionPane.WARNING_MESSAGE);
            alertService.markRead(accountService.getCurrentUser(), alert.getId());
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
        if (alertTimer != null) {
            alertTimer.stop();
        }
        accountService.logout();
        new LoginUI(accountService, eventService, requestService).setVisible(true);
        dispose();
    }
}

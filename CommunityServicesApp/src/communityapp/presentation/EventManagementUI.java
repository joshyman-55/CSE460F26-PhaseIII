package communityapp.presentation;

import communityapp.business.EventRegistrationService;
import communityapp.business.UserAccountService;
import communityapp.model.Event;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

public class EventManagementUI extends JDialog {
    private static final DateTimeFormatter INPUT_DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private final UserAccountService accountService;
    private final EventRegistrationService eventService;
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Event", "Date", "Location", "Capacity", "Registered"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);
    private List<Event> events = List.of();

    public EventManagementUI(Frame owner, UserAccountService accountService,
                             EventRegistrationService eventService) {
        super(owner, "Manage Events", true);
        this.accountService = accountService;
        this.eventService = eventService;

        JButton createButton = new JButton("Create Event");
        JButton editButton = new JButton("Edit Selected");
        JButton removeButton = new JButton("Remove Selected");
        JButton refreshButton = new JButton("Refresh");
        JButton closeButton = new JButton("Close");
        createButton.addActionListener(e -> showEventForm(null));
        editButton.addActionListener(e -> editSelected());
        removeButton.addActionListener(e -> removeSelected());
        refreshButton.addActionListener(e -> loadEvents());
        closeButton.addActionListener(e -> dispose());

        JPanel buttons = new JPanel();
        buttons.add(createButton);
        buttons.add(editButton);
        buttons.add(removeButton);
        buttons.add(refreshButton);
        buttons.add(closeButton);

        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        root.add(new JLabel("Create, edit, or remove community events"), BorderLayout.NORTH);
        root.add(new JScrollPane(table), BorderLayout.CENTER);
        root.add(buttons, BorderLayout.SOUTH);
        setContentPane(root);
        setSize(760, 360);
        setLocationRelativeTo(owner);
        loadEvents();
    }

    private void loadEvents() {
        model.setRowCount(0);
        try {
            events = eventService.listAllEvents(accountService.getCurrentUser());
            for (Event event : events) {
                model.addRow(new Object[]{event.getId(), event.getTitle(), event.getDateTime().format(Event.DISPLAY),
                        event.getLocation(), event.getCapacity(), event.getRegisteredCount()});
            }
        } catch (IllegalStateException e) {
            showError(e.getMessage());
        }
    }

    private Event getSelectedEvent() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select an event first.");
            return null;
        }
        int eventId = (int) model.getValueAt(table.convertRowIndexToModel(row), 0);
        return events.stream().filter(event -> event.getId() == eventId).findFirst().orElse(null);
    }

    private void editSelected() {
        Event event = getSelectedEvent();
        if (event != null) {
            showEventForm(event);
        }
    }

    private void removeSelected() {
        Event event = getSelectedEvent();
        if (event == null) {
            return;
        }
        String warning = "Remove \"" + event.getTitle() + "\"? Its " + event.getRegisteredCount()
                + " registration(s) will also be deleted.";
        int choice = JOptionPane.showConfirmDialog(this, warning, "Remove Event", JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            String error = eventService.deleteEvent(accountService.getCurrentUser(), event.getId());
            if (error == null) {
                loadEvents();
            } else {
                showError(error);
            }
        } catch (IllegalStateException e) {
            showError(e.getMessage());
        }
    }

    private void showEventForm(Event event) {
        JDialog dialog = new JDialog(this, event == null ? "Create Event" : "Edit Event", true);
        JTextField titleField = new JTextField(event == null ? "" : event.getTitle(), 24);
        JTextArea descriptionArea = new JTextArea(event == null ? "" : event.getDescription(), 4, 24);
        JTextField locationField = new JTextField(event == null ? "" : event.getLocation(), 24);
        JTextField dateField = new JTextField(event == null ? "" : event.getDateTime().format(INPUT_DATE), 24);
        JTextField capacityField = new JTextField(event == null ? "" : Integer.toString(event.getCapacity()), 24);

        JPanel form = new JPanel(new GridLayout(5, 2, 8, 8));
        form.add(new JLabel("Title:"));
        form.add(titleField);
        form.add(new JLabel("Description:"));
        form.add(new JScrollPane(descriptionArea));
        form.add(new JLabel("Location:"));
        form.add(locationField);
        form.add(new JLabel("Date and time (yyyy-MM-dd HH:mm):"));
        form.add(dateField);
        form.add(new JLabel("Capacity:"));
        form.add(capacityField);

        JButton saveButton = new JButton("Save");
        JButton cancelButton = new JButton("Cancel");
        saveButton.addActionListener(e -> {
            LocalDateTime dateTime;
            int capacity;
            try {
                dateTime = LocalDateTime.parse(dateField.getText().trim(), INPUT_DATE);
                capacity = Integer.parseInt(capacityField.getText().trim());
            } catch (DateTimeParseException | NumberFormatException ex) {
                showError("Enter a valid date/time (yyyy-MM-dd HH:mm) and whole-number capacity.");
                return;
            }

            try {
                String error = event == null
                        ? eventService.createEvent(accountService.getCurrentUser(), titleField.getText(),
                                descriptionArea.getText(), locationField.getText(), dateTime, capacity)
                        : eventService.updateEvent(accountService.getCurrentUser(), event.getId(), titleField.getText(),
                                descriptionArea.getText(), locationField.getText(), dateTime, capacity);
                if (error != null) {
                    showError(error);
                    return;
                }
                dialog.dispose();
                loadEvents();
            } catch (IllegalStateException ex) {
                showError(ex.getMessage());
            }
        });
        cancelButton.addActionListener(e -> dialog.dispose());
        JPanel buttons = new JPanel();
        buttons.add(saveButton);
        buttons.add(cancelButton);

        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        root.add(form, BorderLayout.CENTER);
        root.add(buttons, BorderLayout.SOUTH);
        dialog.setContentPane(root);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Manage Events", JOptionPane.ERROR_MESSAGE);
    }
}

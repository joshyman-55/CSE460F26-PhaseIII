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

public class EventUI extends JFrame {
    private final UserAccountService accountService;
    private final EventRegistrationService eventService;
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Event", "Date", "Location", "Capacity"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    public EventUI(UserAccountService accountService, EventRegistrationService eventService) {
        this.accountService = accountService;
        this.eventService = eventService;
        setTitle("Community Events");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JLabel welcome = new JLabel("Welcome, " + accountService.getCurrentUser().getName());
        JTable table = new JTable(model);
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);
        JTextField searchField = new JTextField(20);
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            private void filter() {
                String text = searchField.getText().trim();
                sorter.setRowFilter(text.isEmpty() ? null : RowFilter.regexFilter("(?i)" + Pattern.quote(text), 1));
            }
            public void insertUpdate(DocumentEvent e) { filter(); }
            public void removeUpdate(DocumentEvent e) { filter(); }
            public void changedUpdate(DocumentEvent e) { filter(); }
        });
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(searchField);
        JPanel top = new JPanel(new BorderLayout());
        top.add(welcome, BorderLayout.WEST);
        top.add(searchPanel, BorderLayout.EAST);

        JButton refreshButton = new JButton("Refresh");
        JButton logoutButton = new JButton("Log Out");
        refreshButton.addActionListener(e -> loadEvents());
        logoutButton.addActionListener(e -> onLogout());
        JPanel buttons = new JPanel();
        buttons.add(refreshButton);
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
        for (Event event : eventService.listEvents()) {
            model.addRow(new Object[]{event.getId(), event.getTitle(), event.getDateTime().format(Event.DISPLAY),
                    event.getLocation(), event.getCapacity()});
        }
    }

    private void onLogout() {
        accountService.logout();
        new LoginUI(accountService, eventService).setVisible(true);
        dispose();
    }
}

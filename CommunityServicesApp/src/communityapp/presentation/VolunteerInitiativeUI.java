package communityapp.presentation;

import communityapp.business.VolunteerRegistrationService;
import communityapp.model.User;
import communityapp.model.VolunteerInitiative;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.Set;

public class VolunteerInitiativeUI extends JFrame {
    private final VolunteerRegistrationService volunteerService;
    private final User user;
    private final DateTimeFormatter display = DateTimeFormatter.ofPattern("MMM d, yyyy h:mm a");
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Initiative", "Description", "Location", "Start", "End",
                    "Capacity", "Spots Left", "Signed Up"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);

    public VolunteerInitiativeUI(VolunteerRegistrationService volunteerService, User user) {
        this.volunteerService = volunteerService;
        this.user = user;
        setTitle("Volunteer Initiatives");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JButton refreshButton = new JButton("Refresh");
        JButton signupButton = new JButton("Sign Up");
        JButton cancelButton = new JButton("Cancel Signup");
        JButton closeButton = new JButton("Close");
        refreshButton.addActionListener(e -> loadInitiatives());
        signupButton.addActionListener(e -> signup());
        cancelButton.addActionListener(e -> cancelSignup());
        closeButton.addActionListener(e -> dispose());

        JPanel buttons = new JPanel();
        buttons.add(refreshButton);
        buttons.add(signupButton);
        buttons.add(cancelButton);
        buttons.add(closeButton);

        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        root.add(new JLabel("Upcoming volunteer initiatives"), BorderLayout.NORTH);
        root.add(new JScrollPane(table), BorderLayout.CENTER);
        root.add(buttons, BorderLayout.SOUTH);
        setContentPane(root);
        setSize(980, 520);
        setLocationRelativeTo(null);
        loadInitiatives();
    }

    private void loadInitiatives() {
        model.setRowCount(0);
        Set<Integer> signedUp = volunteerService.getSignedUpInitiativeIds(user);
        for (VolunteerInitiative initiative : volunteerService.listUpcoming()) {
            model.addRow(new Object[]{
                    initiative.getId(), initiative.getTitle(), initiative.getDescription(),
                    initiative.getLocation(), initiative.getStartTime().format(display),
                    initiative.getEndTime().format(display), initiative.getCapacity(),
                    initiative.getSpotsLeft(), signedUp.contains(initiative.getId()) ? "Yes" : ""
            });
        }
    }

    private int getSelectedInitiativeId() {
        int row = table.getSelectedRow();
        if (row == -1) {
            return -1;
        }
        return (int) model.getValueAt(table.convertRowIndexToModel(row), 0);
    }

    private void signup() {
        int initiativeId = getSelectedInitiativeId();
        if (initiativeId == -1) {
            JOptionPane.showMessageDialog(this, "Select a volunteer initiative first.");
            return;
        }
        String error = volunteerService.signup(user, initiativeId);
        if (error == null) {
            JOptionPane.showMessageDialog(this, "You're signed up for the initiative.");
        } else {
            JOptionPane.showMessageDialog(this, error, "Volunteer Signup", JOptionPane.ERROR_MESSAGE);
        }
        loadInitiatives();
    }

    private void cancelSignup() {
        int initiativeId = getSelectedInitiativeId();
        if (initiativeId == -1) {
            JOptionPane.showMessageDialog(this, "Select a volunteer initiative first.");
            return;
        }
        String error = volunteerService.cancel(user, initiativeId);
        if (error == null) {
            JOptionPane.showMessageDialog(this, "Your signup was cancelled.");
        } else {
            JOptionPane.showMessageDialog(this, error, "Volunteer Signup", JOptionPane.ERROR_MESSAGE);
        }
        loadInitiatives();
    }
}

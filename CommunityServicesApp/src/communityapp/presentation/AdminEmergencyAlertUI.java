package communityapp.presentation;

import communityapp.business.EmergencyAlertService;
import communityapp.business.UserAccountService;
import javax.swing.*;
import java.awt.*;

public class AdminEmergencyAlertUI extends JDialog {
    private final UserAccountService accountService;
    private final EmergencyAlertService alertService;
    private final JComboBox<String> typeBox = new JComboBox<>(
            new String[]{"Weather", "Safety", "Public Health", "Infrastructure"});
    private final JComboBox<String> severityBox = new JComboBox<>(
            new String[]{"Advisory", "Watch", "Warning", "Emergency"});
    private final JTextField titleField = new JTextField(30);
    private final JTextArea messageArea = new JTextArea(5, 30);

    public AdminEmergencyAlertUI(Frame owner, UserAccountService accountService,
                                 EmergencyAlertService alertService) {
        super(owner, "Broadcast Emergency Alert", true);
        this.accountService = accountService;
        this.alertService = alertService;
        messageArea.setLineWrap(true);
        messageArea.setWrapStyleWord(true);

        JPanel fields = new JPanel(new GridLayout(4, 2, 8, 8));
        fields.add(new JLabel("Type:"));
        fields.add(typeBox);
        fields.add(new JLabel("Severity:"));
        fields.add(severityBox);
        fields.add(new JLabel("Title:"));
        fields.add(titleField);
        fields.add(new JLabel("Message:"));
        fields.add(new JScrollPane(messageArea));

        JButton broadcastButton = new JButton("Broadcast");
        JButton cancelButton = new JButton("Cancel");
        broadcastButton.addActionListener(e -> broadcast());
        cancelButton.addActionListener(e -> dispose());
        JPanel buttons = new JPanel();
        buttons.add(broadcastButton);
        buttons.add(cancelButton);

        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        root.add(fields, BorderLayout.CENTER);
        root.add(buttons, BorderLayout.SOUTH);
        setContentPane(root);
        setSize(520, 300);
        setLocationRelativeTo(owner);
    }

    private void broadcast() {
        String error = alertService.broadcast(accountService.getCurrentUser(),
                (String) typeBox.getSelectedItem(), (String) severityBox.getSelectedItem(),
                titleField.getText(), messageArea.getText());
        if (error == null) {
            JOptionPane.showMessageDialog(this, "Emergency alert broadcast.");
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, error,
                    "Broadcast Alert", JOptionPane.ERROR_MESSAGE);
        }
    }
}

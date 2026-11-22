package communityapp.presentation;

import communityapp.business.EventRegistrationService;
import communityapp.business.ServiceRequestService;
import communityapp.business.UserAccountService;
import javax.swing.*;
import java.awt.*;

public class LoginUI extends JFrame {
    private final UserAccountService accountService;
    private final EventRegistrationService eventService;
    private final ServiceRequestService requestService;
    private final JTextField nameField = new JTextField(22);
    private final JTextField emailField = new JTextField(22);
    private final JPasswordField passwordField = new JPasswordField(22);
    private final JComboBox<String> roleField = new JComboBox<>(
            new String[]{"citizen", "admin", "manager", "worker"});
    private final JComboBox<String> departmentField = new JComboBox<>(
            new String[]{"Public Works", "Utilities", "Parks"});

    public LoginUI(UserAccountService accountService, EventRegistrationService eventService,
                    ServiceRequestService requestService) {
        this.accountService = accountService;
        this.eventService = eventService;
        this.requestService = requestService;
        setTitle("Community Services App");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel form = new JPanel(new GridLayout(5, 2, 8, 8));
        form.add(new JLabel("Name (new accounts only):"));
        form.add(nameField);
        form.add(new JLabel("Email:"));
        form.add(emailField);
        form.add(new JLabel("Password:"));
        form.add(passwordField);
        form.add(new JLabel("Role (new accounts only):"));
        form.add(roleField);
        form.add(new JLabel("Department (manager/worker only):"));
        form.add(departmentField);
        departmentField.setEnabled(false);
        roleField.addActionListener(e -> departmentField.setEnabled(
                "manager".equals(roleField.getSelectedItem()) || "worker".equals(roleField.getSelectedItem())));

        JButton loginButton = new JButton("Log In");
        JButton registerButton = new JButton("Create Account");
        loginButton.addActionListener(e -> onLogin());
        registerButton.addActionListener(e -> onRegister());
        passwordField.addActionListener(e -> onLogin());
        JPanel buttons = new JPanel();
        buttons.add(loginButton);
        buttons.add(registerButton);

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        root.add(new JLabel("Sign in to see upcoming community events"), BorderLayout.NORTH);
        root.add(form, BorderLayout.CENTER);
        root.add(buttons, BorderLayout.SOUTH);
        setContentPane(root);
        pack();
        setLocationRelativeTo(null);
    }

    private void onLogin() {
        String email = emailField.getText();
        String password = new String(passwordField.getPassword());
        if (!accountService.login(email, password)) {
            String message = accountService.isAdminApprovalPending()
                    ? "This admin account is awaiting approval from an existing admin."
                    : "Incorrect email or password.";
            JOptionPane.showMessageDialog(this, message, "Log In", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (accountService.getCurrentUser().isManager()) {
            new DepartmentUI(accountService, requestService).setVisible(true);
        } else {
            new EventUI(accountService, eventService, requestService).setVisible(true);
        }
        dispose();
    }

    private void onRegister() {
        String error = accountService.register(nameField.getText(), emailField.getText(),
                new String(passwordField.getPassword()), (String) roleField.getSelectedItem(),
                (String) departmentField.getSelectedItem());
        if (error == null) {
            String message = "admin".equals(roleField.getSelectedItem())
                    ? "Admin account created. If an admin already exists, an existing admin must approve "
                            + "this account before you can log in."
                    : "Account created. You can log in now.";
            JOptionPane.showMessageDialog(this, message);
        } else {
            JOptionPane.showMessageDialog(this, error, "Create Account", JOptionPane.ERROR_MESSAGE);
        }
    }
}

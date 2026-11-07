package communityapp.presentation;

import communityapp.business.EventRegistrationService;
import communityapp.business.UserAccountService;
import javax.swing.*;
import java.awt.*;

public class LoginUI extends JFrame {
    private final UserAccountService accountService;
    private final EventRegistrationService eventService;
    private final JTextField nameField = new JTextField(22);
    private final JTextField emailField = new JTextField(22);
    private final JPasswordField passwordField = new JPasswordField(22);

    public LoginUI(UserAccountService accountService, EventRegistrationService eventService) {
        this.accountService = accountService;
        this.eventService = eventService;
        setTitle("Community Services App");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel form = new JPanel(new GridLayout(3, 2, 8, 8));
        form.add(new JLabel("Name (new accounts only):"));
        form.add(nameField);
        form.add(new JLabel("Email:"));
        form.add(emailField);
        form.add(new JLabel("Password:"));
        form.add(passwordField);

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
            JOptionPane.showMessageDialog(this, "Incorrect email or password.", "Log In", JOptionPane.ERROR_MESSAGE);
            return;
        }
        new EventUI(accountService, eventService).setVisible(true);
        dispose();
    }

    private void onRegister() {
        String error = accountService.register(nameField.getText(), emailField.getText(),
                new String(passwordField.getPassword()));
        if (error == null) {
            JOptionPane.showMessageDialog(this, "Account created. You can log in now.");
        } else {
            JOptionPane.showMessageDialog(this, error, "Create Account", JOptionPane.ERROR_MESSAGE);
        }
    }
}

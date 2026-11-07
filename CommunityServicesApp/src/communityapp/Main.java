package communityapp;

import communityapp.business.EventRegistrationService;
import communityapp.business.UserAccountService;
import communityapp.presentation.LoginUI;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        UserAccountService accountService = new UserAccountService();
        EventRegistrationService eventService = new EventRegistrationService();
        SwingUtilities.invokeLater(() -> new LoginUI(accountService, eventService).setVisible(true));
    }
}

package communityapp;

import communityapp.business.EventRegistrationService;
import communityapp.business.ServiceRequestService;
import communityapp.business.UserAccountService;
import communityapp.presentation.LoginUI;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        UserAccountService accountService = new UserAccountService();
        EventRegistrationService eventService = new EventRegistrationService();
        ServiceRequestService requestService = new ServiceRequestService();
        SwingUtilities.invokeLater(() ->
                new LoginUI(accountService, eventService, requestService).setVisible(true));
    }
}

package communityapp.business;

import communityapp.dataaccess.EmergencyAlertDAO;
import communityapp.model.EmergencyAlert;
import communityapp.model.User;
import java.util.List;

public class EmergencyAlertService {
    private final EmergencyAlertDAO alertDAO = new EmergencyAlertDAO();

    public List<EmergencyAlert> listUnread(User citizen) {
        if (citizen == null || !citizen.isCitizen()) {
            return List.of();
        }
        return alertDAO.findUnreadByUser(citizen.getId());
    }

    public List<EmergencyAlert> listActive(User citizen) {
        if (citizen == null || !citizen.isCitizen()) {
            return List.of();
        }
        return alertDAO.findAllActive();
    }

    public boolean markRead(User citizen, int alertId) {
        return citizen != null && citizen.isCitizen()
                && alertDAO.markRead(citizen.getId(), alertId);
    }

    public String broadcast(User admin, String type, String severity,
                            String title, String message) {
        if (admin == null || !admin.isAdmin()) {
            return "Only admins can broadcast emergency alerts.";
        }
        if (type == null || type.isBlank() || severity == null || severity.isBlank()
                || title == null || title.isBlank() || message == null || message.isBlank()) {
            return "Alert type, severity, title, and message are required.";
        }
        return alertDAO.create(type.trim(), severity.trim(), title.trim(), message.trim())
                ? null : "Could not broadcast the emergency alert.";
    }
}

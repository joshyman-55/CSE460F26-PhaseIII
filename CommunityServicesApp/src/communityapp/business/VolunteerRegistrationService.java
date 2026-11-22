package communityapp.business;

import communityapp.dataaccess.VolunteerDAO;
import communityapp.model.User;
import communityapp.model.VolunteerInitiative;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

public class VolunteerRegistrationService {
    private final VolunteerDAO volunteerDAO = new VolunteerDAO();

    public List<VolunteerInitiative> listUpcoming() {
        return volunteerDAO.findUpcoming();
    }

    public Set<Integer> getSignedUpInitiativeIds(User user) {
        if (user == null) {
            return Set.of();
        }
        return volunteerDAO.findInitiativeIdsByUser(user.getId());
    }

    public String signup(User user, int initiativeId) {
        if (user == null || !user.isCitizen()) {
            return "Only citizens can sign up for volunteer initiatives.";
        }
        VolunteerInitiative initiative = volunteerDAO.findById(initiativeId);
        if (initiative == null || initiative.getEndTime().isBefore(LocalDateTime.now())) {
            return "This volunteer initiative is no longer available.";
        }
        if (getSignedUpInitiativeIds(user).contains(initiativeId)) {
            return "You're already signed up for this initiative.";
        }
        if (initiative.isFull()) {
            return "This volunteer initiative is full.";
        }
        return volunteerDAO.signup(user.getId(), initiativeId)
                ? null : "Could not complete the signup.";
    }

    public String cancel(User user, int initiativeId) {
        if (user == null || !user.isCitizen()) {
            return "Only citizens can manage volunteer signups.";
        }
        if (!getSignedUpInitiativeIds(user).contains(initiativeId)) {
            return "You're not signed up for this initiative.";
        }
        return volunteerDAO.cancel(user.getId(), initiativeId)
                ? null : "Could not cancel the signup.";
    }
}

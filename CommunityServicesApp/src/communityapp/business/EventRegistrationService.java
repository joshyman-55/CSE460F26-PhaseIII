package communityapp.business;

import communityapp.dataaccess.EventDAO;
import communityapp.dataaccess.RegistrationDAO;
import communityapp.model.Event;
import communityapp.model.User;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class EventRegistrationService {
    private final EventDAO eventDAO = new EventDAO();
    private final RegistrationDAO registrationDAO = new RegistrationDAO();

    public List<Event> listEvents() {
        LocalDateTime now = LocalDateTime.now();
        return eventDAO.findAll().stream()
                .filter(event -> event.getDateTime().isAfter(now))
                .collect(Collectors.toList());
    }
    public Set<Integer> getRegisteredEventIds(User user) {
        return registrationDAO.findEventIdsByUser(user.getId());
    }

    public String register(User user, int eventId) {
        if (user == null) {
            return "Please log in first";
        }
        Event event = eventDAO.findById(eventId);
        if (event == null || !event.getDateTime().isAfter(LocalDateTime.now())) {
            return "This event is no longer available.";
        }
        if (getRegisteredEventIds(user).contains(eventId)) {
            return "You're already registered for this event. Please pick another event.";
        }
        if (event.isFull()) {
            return "Sorry, this event is full. Please pick another event.";
        }
        return registrationDAO.insert(user.getId(), eventId) ? null : "Could not register. Check the database connection.";
    }

    public String cancel(User user, int eventId) {
        if (user == null) {
            return "Please login first.";
        }
        if(!getRegisteredEventIds(user).contains(eventId)) {
            return "You're not registered for this event.";
        }
        return registrationDAO.delete(user.getId(), eventId) ? null : "Could not cancel. Check the database connection.";
    }
}

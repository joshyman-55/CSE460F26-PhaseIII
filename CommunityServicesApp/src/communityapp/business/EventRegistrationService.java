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

    public List<Event> listAllEvents(User user) {
        requireAdmin(user);
        return eventDAO.findAll();
    }

    public String createEvent(User user, String title, String description, String location,
                              LocalDateTime dateTime, int capacity) {
        requireAdmin(user);
        String error = validateEvent(title, location, dateTime, capacity);
        if (error != null) {
            return error;
        }
        return eventDAO.insert(new Event(0, title.trim(), description, location.trim(), dateTime, capacity, 0))
                ? null : "Could not create the event.";
    }

    public String updateEvent(User user, int eventId, String title, String description, String location,
                              LocalDateTime dateTime, int capacity) {
        requireAdmin(user);
        String error = validateEvent(title, location, dateTime, capacity);
        if (error != null) {
            return error;
        }
        Event existing = eventDAO.findById(eventId);
        if (existing == null) {
            return "This event no longer exists.";
        }
        if (capacity < existing.getRegisteredCount()) {
            return "Capacity cannot be lower than the number of registered participants ("
                    + existing.getRegisteredCount() + ").";
        }
        Event updated = new Event(eventId, title.trim(), description, location.trim(), dateTime, capacity,
                existing.getRegisteredCount());
        return eventDAO.update(updated) ? null : "Could not update the event. It may have been removed.";
    }

    public String deleteEvent(User user, int eventId) {
        requireAdmin(user);
        return eventDAO.delete(eventId) ? null : "This event no longer exists.";
    }

    private void requireAdmin(User user) {
        if (user == null || !user.isAdmin()) {
            throw new IllegalStateException("Only an approved admin can manage events.");
        }
    }

    private String validateEvent(String title, String location, LocalDateTime dateTime, int capacity) {
        if (title == null || title.isBlank() || location == null || location.isBlank() || dateTime == null) {
            return "Event title, location, and date/time are required.";
        }
        if (title.trim().length() > 150 || location.trim().length() > 150) {
            return "Event title and location must be 150 characters or fewer.";
        }
        if (capacity < 1) {
            return "Capacity must be at least 1.";
        }
        if (!dateTime.isAfter(LocalDateTime.now())) {
            return "Event date and time must be in the future.";
        }
        return null;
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

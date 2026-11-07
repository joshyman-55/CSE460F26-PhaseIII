package communityapp.business;

import communityapp.dataaccess.EventDAO;
import communityapp.model.Event;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

public class EventRegistrationService {
    private final EventDAO eventDAO = new EventDAO();

    public List<Event> listEvents() {
        LocalDateTime now = LocalDateTime.now();
        return eventDAO.findAll().stream()
                .filter(event -> event.getDateTime().isAfter(now))
                .collect(Collectors.toList());
    }
}

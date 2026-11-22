package communityapp.business;

import communityapp.dataaccess.EventDAO;
import communityapp.dataaccess.ServiceRequestDAO;
import communityapp.dataaccess.VolunteerDAO;
import communityapp.model.Event;
import communityapp.model.ServiceRequest;
import communityapp.model.User;
import communityapp.model.VolunteerInitiative;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class AdminStatisticsService {
    private final EventDAO eventDAO = new EventDAO();
    private final VolunteerDAO volunteerDAO = new VolunteerDAO();
    private final ServiceRequestDAO requestDAO = new ServiceRequestDAO();

    public Statistics getStatistics(User admin) {
        if (admin == null || !admin.isAdmin()) {
            throw new IllegalStateException("Only admins can view statistics.");
        }

        List<Event> events = eventDAO.findAll();
        List<VolunteerInitiative> initiatives = volunteerDAO.findAll();
        List<ServiceRequest> requests = requestDAO.findAll();

        int eventRegistrations = events.stream().mapToInt(Event::getRegisteredCount).sum();
        int volunteerSignups = initiatives.stream().mapToInt(VolunteerInitiative::getParticipantCount).sum();

        Map<String, Integer> requestStatuses = new LinkedHashMap<>();
        requestStatuses.put("OPEN", 0);
        requestStatuses.put("IN_PROGRESS", 0);
        requestStatuses.put("RESOLVED", 0);
        for (ServiceRequest request : requests) {
            requestStatuses.put(request.getStatus(),
                    requestStatuses.getOrDefault(request.getStatus(), 0) + 1);
        }

        long resolvedCount = requests.stream().filter(r -> "RESOLVED".equals(r.getStatus())).count();
        long totalResolutionMinutes = requests.stream()
                .filter(r -> "RESOLVED".equals(r.getStatus()))
                .filter(r -> r.getCreatedAt() != null && r.getUpdatedAt() != null)
                .mapToLong(r -> Duration.between(r.getCreatedAt(), r.getUpdatedAt()).toMinutes())
                .sum();

        return new Statistics(events.size(), eventRegistrations, initiatives.size(),
                volunteerSignups, requests.size(), resolvedCount,
                resolvedCount == 0 ? 0 : totalResolutionMinutes / resolvedCount,
                requestStatuses);
    }

    public static class Statistics {
        private final int eventCount;
        private final int eventRegistrations;
        private final int initiativeCount;
        private final int volunteerSignups;
        private final int serviceRequestCount;
        private final long resolvedRequestCount;
        private final long averageResolutionMinutes;
        private final Map<String, Integer> requestStatuses;

        public Statistics(int eventCount, int eventRegistrations, int initiativeCount,
                          int volunteerSignups, int serviceRequestCount,
                          long resolvedRequestCount, long averageResolutionMinutes,
                          Map<String, Integer> requestStatuses) {
            this.eventCount = eventCount;
            this.eventRegistrations = eventRegistrations;
            this.initiativeCount = initiativeCount;
            this.volunteerSignups = volunteerSignups;
            this.serviceRequestCount = serviceRequestCount;
            this.resolvedRequestCount = resolvedRequestCount;
            this.averageResolutionMinutes = averageResolutionMinutes;
            this.requestStatuses = requestStatuses;
        }

        public int getEventCount() { return eventCount; }
        public int getEventRegistrations() { return eventRegistrations; }
        public int getInitiativeCount() { return initiativeCount; }
        public int getVolunteerSignups() { return volunteerSignups; }
        public int getServiceRequestCount() { return serviceRequestCount; }
        public long getResolvedRequestCount() { return resolvedRequestCount; }
        public long getAverageResolutionMinutes() { return averageResolutionMinutes; }
        public Map<String, Integer> getRequestStatuses() { return requestStatuses; }
    }
}

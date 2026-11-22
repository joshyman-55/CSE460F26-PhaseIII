package communityapp.business;

import communityapp.dataaccess.ServiceRequestDAO;
import communityapp.dataaccess.UserDAO;
import communityapp.model.ServiceRequest;
import communityapp.model.User;
import java.util.Arrays;
import java.util.List;
public class ServiceRequestService {
    public static final List<String> CATEGORIES = Arrays.asList(
            "Pothole", "Streetlight Out", "Graffiti", "Water Leak", "Park Damage", "Other");
    public static final List<String> DEPARTMENTS = Arrays.asList("Public Works", "Utilities", "Parks");
    public static final List<String> STATUSES = Arrays.asList("OPEN", "IN_PROGRESS", "RESOLVED");

    private final ServiceRequestDAO requestDAO = new ServiceRequestDAO();
    private final UserDAO userDAO = new UserDAO();

    public String submit(User user, String category, String location, String description) {
        if (user == null) {
            return "Please log in first.";
        }
        if (!user.isCitizen()) {
            return "Only citizens can submit service requests.";
        }
        location = location == null ? "" : location.trim();
        description = description == null ? "" : description.trim();
        if (category == null || !CATEGORIES.contains(category)) {
            return "Choose an issue type.";
        }
        if (location.isEmpty() || description.isEmpty()) {
            return "Location and description are required.";
        }
        if (location.length() > 150) {
            return "Location must be 150 characters or fewer.";
        }
        ServiceRequest request = new ServiceRequest(0, user.getId(), category, location, description,
                "OPEN", departmentFor(category), null, null);
        return requestDAO.insert(request) ? null : "Could not submit. Check the database connection.";
    }

    private String departmentFor(String category) {
        switch (category) {
            case "Water Leak":
                return "Utilities";
            case "Park Damage":
                return "Parks";
            default:
                return "Public Works";
        }
    }

    public List<ServiceRequest> listForUser(User user) {
        return requestDAO.findByUser(user.getId());
    }

    public List<ServiceRequest> listForDepartment(String department) {
        return requestDAO.findByDepartment(department);
    }

    public List<ServiceRequest> listAll() {
        return requestDAO.findAll();
    }

    public DepartmentReport generateDepartmentReport(User manager) {
        return generateDepartmentReport(manager, null, null);
    }

    public DepartmentReport generateDepartmentReport(User manager,
                                                      java.time.LocalDateTime start,
                                                      java.time.LocalDateTime end) {
        if (manager == null || !manager.isManager()) {
            throw new IllegalStateException("Only managers can generate department reports.");
        }
        if (start != null && end != null && end.isBefore(start)) {
            throw new IllegalArgumentException("The end date cannot be before the start date.");
        }
        List<ServiceRequest> requests = requestDAO.findByDepartment(manager.getDepartment()).stream()
                .filter(request -> request.getCreatedAt() != null)
                .filter(request -> start == null || !request.getCreatedAt().isBefore(start))
                .filter(request -> end == null || !request.getCreatedAt().isAfter(end))
                .toList();
        long resolvedCount = requests.stream()
                .filter(request -> "RESOLVED".equals(request.getStatus()))
                .count();
        long totalMinutes = requests.stream()
                .filter(request -> "RESOLVED".equals(request.getStatus()))
                .filter(request -> request.getCreatedAt() != null && request.getUpdatedAt() != null)
                .mapToLong(request -> java.time.Duration.between(
                        request.getCreatedAt(), request.getUpdatedAt()).toMinutes())
                .sum();
        long averageMinutes = resolvedCount == 0 ? 0
                : totalMinutes / resolvedCount;
        DepartmentReport report = new DepartmentReport(manager.getDepartment(), requests.size(),
                resolvedCount, averageMinutes);
        report.setDateRange(start, end);
        return report;
    }

    public static class DepartmentReport {
        private final String department;
        private final int receivedCount;
        private final long resolvedCount;
        private final long averageResolutionMinutes;
        private java.time.LocalDateTime start;
        private java.time.LocalDateTime end;

        public DepartmentReport(String department, int receivedCount, long resolvedCount,
                                long averageResolutionMinutes) {
            this.department = department;
            this.receivedCount = receivedCount;
            this.resolvedCount = resolvedCount;
            this.averageResolutionMinutes = averageResolutionMinutes;
        }

        public void setDateRange(java.time.LocalDateTime start, java.time.LocalDateTime end) {
            this.start = start;
            this.end = end;
        }

        public String toDisplayText() {
            long hours = averageResolutionMinutes / 60;
            long minutes = averageResolutionMinutes % 60;
            String range = "Date range: "
                    + (start == null ? "Any start" : start.toLocalDate())
                    + " to "
                    + (end == null ? "Any end" : end.toLocalDate());
            return "Department: " + department
                    + "\n" + range
                    + "\nRequests received: " + receivedCount
                    + "\nRequests resolved: " + resolvedCount
                    + "\nAverage resolution time: " + hours + "h " + minutes + "m";
        }
    }

    public String updateStatus(int requestId, String newStatus) {
        if (!STATUSES.contains(newStatus)) {
            return "Invalid status.";
        }
        return requestDAO.updateStatus(requestId, newStatus) ? null : "Could not update the status.";
    }

    public String updateStatus(User user, int requestId, String newStatus) {
        if (user == null || !user.isManager()) {
            return "Only managers can update service request statuses.";
        }
        if (!STATUSES.contains(newStatus)) {
            return "Invalid status.";
        }
        return requestDAO.updateStatus(requestId, newStatus, user.getDepartment())
                ? null : "Could not update. The request is not in your department.";
    }

    public List<User> listWorkers(User manager) {
        if (manager == null || !manager.isManager()) {
            return List.of();
        }
        return userDAO.findWorkersByDepartment(manager.getDepartment());
    }

    public String assignWorker(User manager, int requestId, int workerId) {
        if (manager == null || !manager.isManager()) {
            return "Only managers can assign service requests.";
        }
        if (workerId <= 0) {
            return "Select a worker.";
        }
        return requestDAO.assignWorker(requestId, workerId, manager.getDepartment())
                ? null : "The worker or service request is not in this department.";
    }

    public String assignDepartment(int requestId, String department) {
        if (!DEPARTMENTS.contains(department)) {
            return "Invalid department.";
        }
        return requestDAO.updateDepartment(requestId, department) ? null : "Could not assign the department.";
    }

    public String assignDepartment(User admin, int requestId, String department) {
        if (admin == null || !admin.isAdmin()) {
            return "Only admins can assign service requests to departments.";
        }
        if (!DEPARTMENTS.contains(department)) {
            return "Invalid department.";
        }
        return requestDAO.updateDepartment(requestId, department)
                ? null : "Could not assign the department.";
    }
}

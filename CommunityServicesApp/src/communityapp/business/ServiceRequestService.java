package communityapp.business;

import communityapp.dataaccess.ServiceRequestDAO;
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

    public String submit(User user, String category, String location, String description) {
        if (user == null) {
            return "Please log in first.";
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

    public String updateStatus(int requestId, String newStatus) {
        if (!STATUSES.contains(newStatus)) {
            return "Invalid status.";
        }
        return requestDAO.updateStatus(requestId, newStatus) ? null : "Could not update the status.";
    }

    public String assignDepartment(int requestId, String department) {
        if (!DEPARTMENTS.contains(department)) {
            return "Invalid department.";
        }
        return requestDAO.updateDepartment(requestId, department) ? null : "Could not assign the department.";
    }
}
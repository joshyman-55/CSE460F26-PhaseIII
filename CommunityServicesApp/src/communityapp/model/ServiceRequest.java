package communityapp.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ServiceRequest {
    public static final DateTimeFormatter DISPLAY = DateTimeFormatter.ofPattern("MMM d, yyyy h:mm a");

    private final int id;
    private final int userId;
    private final String category;
    private final String location;
    private final String description;
    private final String status;
    private final String department;
    private final Integer assignedWorkerId;
    private final String assignedWorkerName;
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;

    public ServiceRequest(int id, int userId, String category, String location, String description,
                          String status, String department, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.userId = userId;
        this.category = category;
        this.location = location;
        this.description = description;
        this.status = status;
        this.department = department;
        this.assignedWorkerId = null;
        this.assignedWorkerName = null;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public ServiceRequest(int id, int userId, String category, String location, String description,
                          String status, String department, Integer assignedWorkerId,
                          String assignedWorkerName, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.userId = userId;
        this.category = category;
        this.location = location;
        this.description = description;
        this.status = status;
        this.department = department;
        this.assignedWorkerId = assignedWorkerId;
        this.assignedWorkerName = assignedWorkerName;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public int getId() { return id; }
    public int getUserId() { return userId; }
    public String getCategory() { return category; }
    public String getLocation() { return location; }
    public String getDescription() { return description; }
    public String getStatus() { return status; }
    public String getDepartment() { return department; }
    public Integer getAssignedWorkerId() { return assignedWorkerId; }
    public String getAssignedWorkerName() { return assignedWorkerName; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}

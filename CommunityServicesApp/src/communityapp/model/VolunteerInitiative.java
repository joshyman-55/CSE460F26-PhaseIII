package communityapp.model;

import java.time.LocalDateTime;

public class VolunteerInitiative {
    private final int id;
    private final String title;
    private final String description;
    private final String location;
    private final LocalDateTime startTime;
    private final LocalDateTime endTime;
    private final int capacity;
    private final int participantCount;

    public VolunteerInitiative(int id, String title, String description, String location,
                               LocalDateTime startTime, LocalDateTime endTime,
                               int capacity, int participantCount) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.location = location;
        this.startTime = startTime;
        this.endTime = endTime;
        this.capacity = capacity;
        this.participantCount = participantCount;
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getLocation() { return location; }
    public LocalDateTime getStartTime() { return startTime; }
    public LocalDateTime getEndTime() { return endTime; }
    public int getCapacity() { return capacity; }
    public int getParticipantCount() { return participantCount; }
    public int getSpotsLeft() { return Math.max(0, capacity - participantCount); }
    public boolean isFull() { return participantCount >= capacity; }
}

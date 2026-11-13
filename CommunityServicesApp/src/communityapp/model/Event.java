package communityapp.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Event {
    public static final DateTimeFormatter DISPLAY = DateTimeFormatter.ofPattern("MMM d, yyyy h:mm a");

    private final int id;
    private final String title;
    private final String description;
    private final String location;
    private final LocalDateTime dateTime;
    private final int capacity;
    private final int registeredCount;

    public Event(int id, String title, String description, String location, LocalDateTime dateTime, int capacity, int registeredCount) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.location = location;
        this.dateTime = dateTime;
        this.capacity = capacity;
        this.registeredCount = registeredCount;
    }

    public int getId() {
        return id;
    }
    public String getTitle() {
        return title;
    }
    public String getDescription() {
        return description;
    }
    public String getLocation() {
        return location;
    }
    public LocalDateTime getDateTime() {
        return dateTime;
    }
    public int getCapacity() {
        return capacity;
    }
    public int getRegisteredCount() {
        return registeredCount;
    }
    public int getSpotsLeft() {
        return Math.max(0, capacity - registeredCount);
    }
    public boolean isFull() {
        return registeredCount >= capacity;
    }
}

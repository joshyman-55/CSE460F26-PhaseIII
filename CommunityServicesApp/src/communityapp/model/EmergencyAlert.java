package communityapp.model;

import java.time.LocalDateTime;

public class EmergencyAlert {
    private final int id;
    private final String alertType;
    private final String severity;
    private final String title;
    private final String message;
    private final LocalDateTime detectedAt;

    public EmergencyAlert(int id, String alertType, String severity, String title,
                          String message, LocalDateTime detectedAt) {
        this.id = id;
        this.alertType = alertType;
        this.severity = severity;
        this.title = title;
        this.message = message;
        this.detectedAt = detectedAt;
    }

    public int getId() { return id; }
    public String getAlertType() { return alertType; }
    public String getSeverity() { return severity; }
    public String getTitle() { return title; }
    public String getMessage() { return message; }
    public LocalDateTime getDetectedAt() { return detectedAt; }
}

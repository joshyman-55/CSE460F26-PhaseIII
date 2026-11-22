package communityapp.model;

import java.time.LocalDateTime;

public class FlaggedContent {
    private final int id;
    private final String contentType;
    private final int contentId;
    private final String reason;
    private final String summary;
    private final LocalDateTime flaggedAt;

    public FlaggedContent(int id, String contentType, int contentId, String reason,
                          String summary, LocalDateTime flaggedAt) {
        this.id = id;
        this.contentType = contentType;
        this.contentId = contentId;
        this.reason = reason;
        this.summary = summary;
        this.flaggedAt = flaggedAt;
    }

    public int getId() { return id; }
    public String getContentType() { return contentType; }
    public int getContentId() { return contentId; }
    public String getReason() { return reason; }
    public String getSummary() { return summary; }
    public LocalDateTime getFlaggedAt() { return flaggedAt; }
}

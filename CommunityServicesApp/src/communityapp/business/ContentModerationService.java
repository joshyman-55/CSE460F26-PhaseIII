package communityapp.business;

import communityapp.dataaccess.ContentModerationDAO;
import communityapp.model.FlaggedContent;
import communityapp.model.User;
import java.util.List;

public class ContentModerationService {
    private final ContentModerationDAO moderationDAO = new ContentModerationDAO();

    public List<FlaggedContent> listQueue(User admin) {
        requireAdmin(admin);
        return moderationDAO.findPending();
    }

    public String approve(User admin, int queueId) {
        requireAdmin(admin);
        return moderationDAO.approve(queueId)
                ? null : "The flagged item is no longer pending.";
    }

    public String remove(User admin, FlaggedContent item) {
        requireAdmin(admin);
        if (item == null) {
            return "Select a flagged item.";
        }
        return moderationDAO.remove(item.getId(), item.getContentType(), item.getContentId())
                ? null : "Could not remove the flagged item.";
    }

    private void requireAdmin(User admin) {
        if (admin == null || !admin.isAdmin()) {
            throw new IllegalStateException("Only admins can moderate flagged content.");
        }
    }
}

package communityapp.dataaccess;

import communityapp.model.FlaggedContent;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ContentModerationDAO {
    private final DatabaseConnection db = DatabaseConnection.getInstance();

    public List<FlaggedContent> findPending() {
        List<FlaggedContent> items = new ArrayList<>();
        String sql = "SELECT * FROM flagged_content "
                + "WHERE status = 'PENDING' ORDER BY flagged_at DESC";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                items.add(new FlaggedContent(
                        rs.getInt("id"), rs.getString("content_type"),
                        rs.getInt("content_id"), rs.getString("reason"),
                        rs.getString("summary"),
                        rs.getTimestamp("flagged_at").toLocalDateTime()));
            }
        } catch (SQLException e) {
            System.err.println("ContentModerationDAO.findPending: " + e.getMessage());
        }
        return items;
    }

    public boolean approve(int queueId) {
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "UPDATE flagged_content SET status = 'APPROVED', reviewed_at = NOW() "
                             + "WHERE id = ? AND status = 'PENDING'")) {
            ps.setInt(1, queueId);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            System.err.println("ContentModerationDAO.approve: " + e.getMessage());
            return false;
        }
    }

    public boolean remove(int queueId, String contentType, int contentId) {
        String table;
        String idColumn;
        if ("EVENT".equals(contentType)) {
            table = "events";
            idColumn = "id";
        } else if ("VOLUNTEER".equals(contentType)) {
            table = "volunteer_initiatives";
            idColumn = "id";
        } else if ("SERVICE_REQUEST".equals(contentType)) {
            table = "service_requests";
            idColumn = "id";
        } else {
            return false;
        }

        try (Connection c = db.getConnection()) {
            c.setAutoCommit(false);
            try (PreparedStatement delete = c.prepareStatement(
                         "DELETE FROM " + table + " WHERE " + idColumn + " = ?");
                 PreparedStatement update = c.prepareStatement(
                         "UPDATE flagged_content SET status = 'REMOVED', reviewed_at = NOW() "
                                 + "WHERE id = ? AND status = 'PENDING'")) {
                delete.setInt(1, contentId);
                int deleted = delete.executeUpdate();
                update.setInt(1, queueId);
                int queued = update.executeUpdate();
                c.commit();
                return deleted >= 1 && queued == 1;
            } catch (SQLException e) {
                c.rollback();
                throw e;
            } finally {
                c.setAutoCommit(true);
            }
        } catch (SQLException e) {
            System.err.println("ContentModerationDAO.remove: " + e.getMessage());
            return false;
        }
    }
}

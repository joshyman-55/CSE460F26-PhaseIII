package communityapp.dataaccess;

import communityapp.model.EmergencyAlert;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EmergencyAlertDAO {
    private final DatabaseConnection db = DatabaseConnection.getInstance();

    public List<EmergencyAlert> findUnreadByUser(int userId) {
        String sql = "SELECT ea.* FROM emergency_alerts ea "
                + "WHERE ea.is_active = TRUE "
                + "AND NOT EXISTS (SELECT 1 FROM emergency_alert_reads r "
                + "WHERE r.alert_id = ea.id AND r.user_id = ?) "
                + "ORDER BY ea.detected_at DESC";
        return query(sql, userId);
    }

    public List<EmergencyAlert> findAllActive() {
        String sql = "SELECT * FROM emergency_alerts WHERE is_active = TRUE "
                + "ORDER BY detected_at DESC";
        return query(sql, null);
    }

    public boolean markRead(int userId, int alertId) {
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "INSERT IGNORE INTO emergency_alert_reads (alert_id, user_id) VALUES (?, ?)")) {
            ps.setInt(1, alertId);
            ps.setInt(2, userId);
            return ps.executeUpdate() >= 1;
        } catch (SQLException e) {
            System.err.println("EmergencyAlertDAO.markRead: " + e.getMessage());
            return false;
        }
    }

    public boolean create(String type, String severity, String title, String message) {
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "INSERT INTO emergency_alerts (alert_type, severity, title, message) "
                             + "VALUES (?, ?, ?, ?)")) {
            ps.setString(1, type);
            ps.setString(2, severity);
            ps.setString(3, title);
            ps.setString(4, message);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            System.err.println("EmergencyAlertDAO.create: " + e.getMessage());
            return false;
        }
    }

    private List<EmergencyAlert> query(String sql, Integer userId) {
        List<EmergencyAlert> alerts = new ArrayList<>();
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (userId != null) {
                ps.setInt(1, userId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    alerts.add(new EmergencyAlert(
                            rs.getInt("id"), rs.getString("alert_type"),
                            rs.getString("severity"), rs.getString("title"),
                            rs.getString("message"),
                            rs.getTimestamp("detected_at").toLocalDateTime()));
                }
            }
        } catch (SQLException e) {
            System.err.println("EmergencyAlertDAO.query: " + e.getMessage());
        }
        return alerts;
    }
}

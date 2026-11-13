package communityapp.dataaccess;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.Set;

public class RegistrationDAO {
    private final DatabaseConnection db = DatabaseConnection.getInstance();

    public boolean insert(int userId, int eventId) {
        String sql = "INSERT INTO registrations (user_id, event_id) VALUES (?, ?)";
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, eventId);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            System.err.println("RegistrationDAO.insert: " + e.getMessage());
            return false;
        }
    }

    public boolean delete(int userId, int eventId) {
        String sql = "DELETE FROM registrations WHERE user_id = ? AND event_id = ?";
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, eventId);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            System.err.println("RegistrationDAO.delete: " + e.getMessage());
            return false;
        }
    }

    public Set<Integer> findEventIdsByUser(int userId) {
        Set<Integer> ids = new HashSet<>();
        String sql = "SELECT event_id FROM registrations WHERE user_id = ?";
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ids.add(rs.getInt("event_id"));
                }
            }
        } catch (SQLException e) {
            System.err.println("RegistrationDAO.findEventIdsByUser: " + e.getMessage());
        }
        return ids;
    }
}
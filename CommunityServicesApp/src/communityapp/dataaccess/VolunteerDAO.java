package communityapp.dataaccess;

import communityapp.model.VolunteerInitiative;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class VolunteerDAO {
    private final DatabaseConnection db = DatabaseConnection.getInstance();

    public List<VolunteerInitiative> findAll() {
        List<VolunteerInitiative> initiatives = new ArrayList<>();
        String sql = "SELECT v.*, COUNT(p.id) AS participant_count "
                + "FROM volunteer_initiatives v "
                + "LEFT JOIN volunteer_participants p ON p.initiative_id = v.id "
                + "GROUP BY v.id ORDER BY v.start_time";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                initiatives.add(map(rs));
            }
        } catch (SQLException e) {
            System.err.println("VolunteerDAO.findAll: " + e.getMessage());
        }
        return initiatives;
    }

    public List<VolunteerInitiative> findUpcoming() {
        List<VolunteerInitiative> initiatives = new ArrayList<>();
        String sql = "SELECT v.*, COUNT(p.id) AS participant_count "
                + "FROM volunteer_initiatives v "
                + "LEFT JOIN volunteer_participants p ON p.initiative_id = v.id "
                + "WHERE v.end_time >= NOW() "
                + "GROUP BY v.id ORDER BY v.start_time";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                initiatives.add(map(rs));
            }
        } catch (SQLException e) {
            System.err.println("VolunteerDAO.findUpcoming: " + e.getMessage());
        }
        return initiatives;
    }

    public VolunteerInitiative findById(int id) {
        String sql = "SELECT v.*, COUNT(p.id) AS participant_count "
                + "FROM volunteer_initiatives v "
                + "LEFT JOIN volunteer_participants p ON p.initiative_id = v.id "
                + "WHERE v.id = ? GROUP BY v.id";
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            System.err.println("VolunteerDAO.findById: " + e.getMessage());
            return null;
        }
    }

    public Set<Integer> findInitiativeIdsByUser(int userId) {
        Set<Integer> ids = new HashSet<>();
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT initiative_id FROM volunteer_participants WHERE user_id = ?")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ids.add(rs.getInt("initiative_id"));
                }
            }
        } catch (SQLException e) {
            System.err.println("VolunteerDAO.findInitiativeIdsByUser: " + e.getMessage());
        }
        return ids;
    }

    public boolean signup(int userId, int initiativeId) {
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "INSERT INTO volunteer_participants (user_id, initiative_id) VALUES (?, ?)")) {
            ps.setInt(1, userId);
            ps.setInt(2, initiativeId);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            System.err.println("VolunteerDAO.signup: " + e.getMessage());
            return false;
        }
    }

    public boolean cancel(int userId, int initiativeId) {
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "DELETE FROM volunteer_participants WHERE user_id = ? AND initiative_id = ?")) {
            ps.setInt(1, userId);
            ps.setInt(2, initiativeId);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            System.err.println("VolunteerDAO.cancel: " + e.getMessage());
            return false;
        }
    }

    private VolunteerInitiative map(ResultSet rs) throws SQLException {
        return new VolunteerInitiative(
                rs.getInt("id"), rs.getString("title"), rs.getString("description"),
                rs.getString("location"), rs.getTimestamp("start_time").toLocalDateTime(),
                rs.getTimestamp("end_time").toLocalDateTime(), rs.getInt("capacity"),
                rs.getInt("participant_count"));
    }
}

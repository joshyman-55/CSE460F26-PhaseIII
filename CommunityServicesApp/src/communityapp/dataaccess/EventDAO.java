package communityapp.dataaccess;

import communityapp.model.Event;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class EventDAO {
    private final DatabaseConnection db = DatabaseConnection.getInstance();

    public List<Event> findAll() {
        List<Event> events = new ArrayList<>();
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT e.*, COUNT(r.id) AS registered FROM events e LEFT JOIN registrations r ON r.event_id = e.id GROUP BY e.id ORDER BY e.event_date");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                events.add(new Event(rs.getInt("id"), rs.getString("title"), rs.getString("description"),
                        rs.getString("location"), rs.getTimestamp("event_date").toLocalDateTime(), rs.getInt("capacity"),
                        rs.getInt("registered")));
            }
        } catch (SQLException e) {
            System.err.println("EventDAO.findAll: " + e.getMessage());
        }
        return events;
    }
    public Event findById(int id) {
        String sql = "SELECT e.*, COUNT(r.id) AS registered FROM events e "
                + "LEFT JOIN registrations r ON r.event_id = e.id WHERE e.id = ? GROUP BY e.id";
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Event(rs.getInt("id"), rs.getString("title"), rs.getString("description"),
                            rs.getString("location"), rs.getTimestamp("event_date").toLocalDateTime(),
                            rs.getInt("capacity"), rs.getInt("registered"));
                }
                return null;
            }
        } catch (SQLException e) {
            System.err.println("EventDAO.findById: " + e.getMessage());
            return null;
        }
    }

    public boolean insert(Event event) {
        String sql = "INSERT INTO events (title, description, location, event_date, capacity) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            setEventFields(ps, event);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            System.err.println("EventDAO.insert: " + e.getMessage());
            throw new IllegalStateException("Could not create the event.", e);
        }
    }

    public boolean update(Event event) {
        String sql = "UPDATE events SET title = ?, description = ?, location = ?, event_date = ?, capacity = ? "
                + "WHERE id = ? AND capacity >= (SELECT COUNT(*) FROM registrations WHERE event_id = ?)";
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            setEventFields(ps, event);
            ps.setInt(6, event.getId());
            ps.setInt(7, event.getId());
            if (ps.executeUpdate() == 1) {
                return true;
            }
            try (PreparedStatement check = c.prepareStatement(
                    "SELECT 1 FROM events WHERE id = ? "
                            + "AND capacity >= (SELECT COUNT(*) FROM registrations WHERE event_id = ?)")) {
                check.setInt(1, event.getId());
                check.setInt(2, event.getId());
                try (ResultSet rs = check.executeQuery()) {
                    return rs.next();
                }
            }
        } catch (SQLException e) {
            System.err.println("EventDAO.update: " + e.getMessage());
            throw new IllegalStateException("Could not update the event.", e);
        }
    }

    public boolean delete(int id) {
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM events WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            System.err.println("EventDAO.delete: " + e.getMessage());
            throw new IllegalStateException("Could not remove the event.", e);
        }
    }

    private void setEventFields(PreparedStatement ps, Event event) throws SQLException {
        ps.setString(1, event.getTitle());
        ps.setString(2, event.getDescription());
        ps.setString(3, event.getLocation());
        ps.setTimestamp(4, Timestamp.valueOf(event.getDateTime()));
        ps.setInt(5, event.getCapacity());
    }
}

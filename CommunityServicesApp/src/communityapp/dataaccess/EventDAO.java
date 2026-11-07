package communityapp.dataaccess;

import communityapp.model.Event;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class EventDAO {
    private final DatabaseConnection db = DatabaseConnection.getInstance();

    public List<Event> findAll() {
        List<Event> events = new ArrayList<>();
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM events ORDER BY event_date");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                events.add(new Event(rs.getInt("id"), rs.getString("title"), rs.getString("description"),
                        rs.getString("location"), rs.getTimestamp("event_date").toLocalDateTime(), rs.getInt("capacity")));
            }
        } catch (SQLException e) {
            System.err.println("EventDAO.findAll: " + e.getMessage());
        }
        return events;
    }
}

package communityapp.dataaccess;

import communityapp.model.TransportationRoute;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TransportationDAO {
    private final DatabaseConnection db = DatabaseConnection.getInstance();

    public List<TransportationRoute> findAll() {
        List<TransportationRoute> routes = new ArrayList<>();
        String sql = "SELECT * FROM transportation_routes ORDER BY route_name";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                routes.add(new TransportationRoute(
                        rs.getInt("id"), rs.getString("route_name"),
                        rs.getString("route_type"), rs.getString("stops"),
                        rs.getString("schedule"), rs.getString("service_status")));
            }
        } catch (SQLException e) {
            System.err.println("TransportationDAO.findAll: " + e.getMessage());
        }
        return routes;
    }
}

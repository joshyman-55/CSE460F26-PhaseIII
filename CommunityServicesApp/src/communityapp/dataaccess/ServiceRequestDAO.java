package communityapp.dataaccess;

import communityapp.model.ServiceRequest;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
public class ServiceRequestDAO {
    private final DatabaseConnection db = DatabaseConnection.getInstance();

    public boolean insert(ServiceRequest request) {
        String sql = "INSERT INTO service_requests (user_id, category, location, description, status, department) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, request.getUserId());
            ps.setString(2, request.getCategory());
            ps.setString(3, request.getLocation());
            ps.setString(4, request.getDescription());
            ps.setString(5, request.getStatus());
            ps.setString(6, request.getDepartment());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            System.err.println("ServiceRequestDAO.insert: " + e.getMessage());
            return false;
        }
    }

    public List<ServiceRequest> findByUser(int userId) {
        List<ServiceRequest> list = new ArrayList<>();
        String sql = "SELECT * FROM service_requests WHERE user_id = ? ORDER BY created_at DESC, id DESC";
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("ServiceRequestDAO.findByUser: " + e.getMessage());
        }
        return list;
    }

    public List<ServiceRequest> findByDepartment(String department) {
        List<ServiceRequest> list = new ArrayList<>();
        String sql = "SELECT * FROM service_requests WHERE department = ? ORDER BY created_at DESC, id DESC";
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, department);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("ServiceRequestDAO.findByDepartment: " + e.getMessage());
        }
        return list;
    }

    public List<ServiceRequest> findAll() {
        List<ServiceRequest> list = new ArrayList<>();
        String sql = "SELECT * FROM service_requests ORDER BY created_at DESC, id DESC";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(map(rs));
            }
        } catch (SQLException e) {
            System.err.println("ServiceRequestDAO.findAll: " + e.getMessage());
        }
        return list;
    }

    public boolean updateStatus(int requestId, String status) {
        String sql = "UPDATE service_requests SET status = ? WHERE id = ?";
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, requestId);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            System.err.println("ServiceRequestDAO.updateStatus: " + e.getMessage());
            return false;
        }
    }

    public boolean updateStatus(int requestId, String status, String department) {
        String sql = "UPDATE service_requests SET status = ? WHERE id = ? AND department = ?";
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, requestId);
            ps.setString(3, department);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            System.err.println("ServiceRequestDAO.updateStatus: " + e.getMessage());
            return false;
        }
    }

    public boolean assignWorker(int requestId, int workerId, String department) {
        String sql = "UPDATE service_requests AS sr "
                + "JOIN users AS worker ON worker.id = ? "
                + "SET sr.assigned_worker_id = worker.id "
                + "WHERE sr.id = ? AND sr.status = 'IN_PROGRESS' "
                + "AND sr.department = ? AND worker.role = 'WORKER' "
                + "AND worker.department = ? AND worker.is_approved = TRUE";
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, workerId);
            ps.setInt(2, requestId);
            ps.setString(3, department);
            ps.setString(4, department);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            System.err.println("ServiceRequestDAO.assignWorker: " + e.getMessage());
            return false;
        }
    }

    public boolean updateDepartment(int requestId, String department) {
        String sql = "UPDATE service_requests SET department = ? WHERE id = ?";
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, department);
            ps.setInt(2, requestId);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            System.err.println("ServiceRequestDAO.updateDepartment: " + e.getMessage());
            return false;
        }
    }

    private ServiceRequest map(ResultSet rs) throws SQLException {
        Integer assignedWorkerId = (Integer) rs.getObject("assigned_worker_id");
        return new ServiceRequest(rs.getInt("id"), rs.getInt("user_id"), rs.getString("category"),
                rs.getString("location"), rs.getString("description"), rs.getString("status"),
                rs.getString("department"), assignedWorkerId, null,
                rs.getTimestamp("created_at").toLocalDateTime(),
                rs.getTimestamp("updated_at").toLocalDateTime());
    }
}

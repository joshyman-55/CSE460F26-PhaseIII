package communityapp.dataaccess;

import communityapp.model.User;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {
    private final DatabaseConnection db = DatabaseConnection.getInstance();

    public boolean insert(User user) {
        String sql = "INSERT INTO users (name, email, password_hash, role, is_approved, department) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection c = db.getConnection()) {
            boolean adminLockAcquired = false;
            try {
                boolean approved = true;
                if ("ADMIN".equals(user.getRole())) {
                    adminLockAcquired = acquireAdminRegistrationLock(c);
                    if (!adminLockAcquired) {
                        return false;
                    }
                    approved = !hasAdmin(c);
                }
                try (PreparedStatement ps = c.prepareStatement(sql)) {
                    ps.setString(1, user.getName());
                    ps.setString(2, user.getEmail());
                    ps.setString(3, user.getPasswordHash());
                    ps.setString(4, user.getRole());
                    ps.setBoolean(5, approved);
                    if (user.getDepartment() == null) {
                        ps.setNull(6, java.sql.Types.VARCHAR);
                    } else {
                        ps.setString(6, user.getDepartment());
                    }
                    return ps.executeUpdate() == 1;
                }
            } finally {
                if (adminLockAcquired) {
                    releaseAdminRegistrationLock(c);
                }
            }
        } catch (SQLException e) {
            System.err.println("UserDAO.insert: " + e.getMessage());
            return false;
        }
    }

    private boolean acquireAdminRegistrationLock(Connection c) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT GET_LOCK('community_app_admin_registration', 10)");
             ResultSet rs = ps.executeQuery()) {
            return rs.next() && rs.getInt(1) == 1;
        }
    }

    private boolean hasAdmin(Connection c) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT 1 FROM users WHERE role = 'ADMIN' LIMIT 1");
             ResultSet rs = ps.executeQuery()) {
            return rs.next();
        }
    }

    private void releaseAdminRegistrationLock(Connection c) {
        try (PreparedStatement ps = c.prepareStatement("SELECT RELEASE_LOCK('community_app_admin_registration')");
             ResultSet rs = ps.executeQuery()) {
            if (rs.next() && rs.getInt(1) != 1) {
                System.err.println("UserDAO.releaseAdminRegistrationLock: lock was not released");
            }
        } catch (SQLException e) {
            System.err.println("UserDAO.releaseAdminRegistrationLock: " + e.getMessage());
        }
    }

    public User findByEmail(String email) {
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement("SELECT * FROM users WHERE email = ?")) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new User(rs.getInt("id"), rs.getString("name"), rs.getString("email"),
                            rs.getString("password_hash"), rs.getString("role"), rs.getBoolean("is_approved"),
                            rs.getString("department"));
                }
                return null;
            }
        } catch (SQLException e) {
            System.err.println("UserDAO.findByEmail: " + e.getMessage());
            return null;
        }
    }

    public List<User> findWorkersByDepartment(String department) {
        String sql = "SELECT id, name, email FROM users "
                + "WHERE role = 'WORKER' AND is_approved = TRUE AND department = ? ORDER BY name";
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, department);
            try (ResultSet rs = ps.executeQuery()) {
                List<User> users = new ArrayList<>();
                while (rs.next()) {
                    users.add(new User(rs.getInt("id"), rs.getString("name"), rs.getString("email"),
                            "", "WORKER", true, department));
                }
                return users;
            }
        } catch (SQLException e) {
            System.err.println("UserDAO.findWorkersByDepartment: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public List<User> findPendingAdminAccounts() {
        String sql = "SELECT id, name, email "
                + "FROM users WHERE role = 'ADMIN' AND is_approved = FALSE ORDER BY id";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<User> users = new ArrayList<>();
            while (rs.next()) {
                users.add(new User(rs.getInt("id"), rs.getString("name"), rs.getString("email"),
                        "", "ADMIN", false));
            }
            return users;
        } catch (SQLException e) {
            System.err.println("UserDAO.findPendingAdminAccounts: " + e.getMessage());
            throw new IllegalStateException("Could not load admin approval requests.", e);
        }
    }

    public boolean approveAdminAccount(int approverId, int accountId) {
        String sql = "UPDATE users AS target JOIN users AS approver ON approver.id = ? "
                + "SET target.is_approved = TRUE "
                + "WHERE target.id = ? AND target.role = 'ADMIN' AND target.is_approved = FALSE "
                + "AND target.id <> approver.id AND approver.role = 'ADMIN' AND approver.is_approved = TRUE";
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, approverId);
            ps.setInt(2, accountId);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            System.err.println("UserDAO.approveAdminAccount: " + e.getMessage());
            throw new IllegalStateException("Could not approve the admin account.", e);
        }
    }
}

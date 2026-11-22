package communityapp.model;

public class User {
    private final int id;
    private final String name;
    private final String email;
    private final String passwordHash;
    private final String role;
    private final boolean approved;
    private final String department;

    public User(int id, String name, String email, String passwordHash, String role) {
        this(id, name, email, passwordHash, role, true, null);
    }

    public User(int id, String name, String email, String passwordHash, String role, boolean approved) {
        this(id, name, email, passwordHash, role, approved, null);
    }

    public User(int id, String name, String email, String passwordHash, String role, boolean approved, String department) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = role;
        this.approved = approved;
        boolean departmentRole = role != null
                && ("MANAGER".equalsIgnoreCase(role) || "WORKER".equalsIgnoreCase(role));
        this.department = departmentRole ? department : null;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public String getRole() { return role; }
    public boolean isApproved() { return approved; }
    public boolean isAdmin() { return approved && "ADMIN".equals(role); }
    public String getDepartment() { return department; }
    public boolean isManager() { return "MANAGER".equals(role);}
    public boolean isWorker() { return "WORKER".equals(role); }
    public boolean isCitizen() { return "CITIZEN".equals(role); }
}

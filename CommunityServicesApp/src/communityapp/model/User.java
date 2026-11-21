package communityapp.model;

public class User {
    private final int id;
    private final String name;
    private final String email;
    private final String passwordHash;
    private final String role;
    private final String department;

    public User(int id, String name, String email, String passwordHash, String role,String department) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = role;
        this.department = department;
    }

    public User(int id, String name, String email, String passwordHash, String role) {
        this(id, name, email, passwordHash, role, null);
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public String getRole() { return role; }
    public boolean isAdmin() { return "ADMIN".equals(role); }
    public String getDepartment() { return department; }
    public boolean isManager() { return "MANAGER".equals(role);}
}

package communityapp.model;

public class User {
    private final int id;
    private final String name;
    private final String email;
    private final String passwordHash;
    private final String role;
    private final boolean approved;

    public User(int id, String name, String email, String passwordHash, String role) {
        this(id, name, email, passwordHash, role, true);
    }

    public User(int id, String name, String email, String passwordHash, String role, boolean approved) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = role;
        this.approved = approved;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public String getRole() { return role; }
    public boolean isApproved() { return approved; }
    public boolean isAdmin() { return approved && "ADMIN".equals(role); }
}

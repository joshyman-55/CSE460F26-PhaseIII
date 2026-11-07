package communityapp.business;

import communityapp.dataaccess.UserDAO;
import communityapp.model.User;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

public class UserAccountService {
    private final UserDAO userDAO = new UserDAO();
    private User currentUser;

    public String register(String name, String email, String password) {
        name = name.trim();
        email = normalize(email);
        if (name.isBlank() || email.isBlank() || password.isBlank()) {
            return "Name, email and password are all required.";
        }
        if (!email.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
            return "Enter a valid email address, like name@example.com.";
        }
        if (password.length() < 8) {
            return "Password must be at least 8 characters.";
        }
        if (userDAO.findByEmail(email) != null) {
            return "An account with this email already exists.";
        }
        boolean saved = userDAO.insert(new User(0, name, email, hash(password), "RESIDENT"));
        return saved ? null : "Could not create the account. Check the database connection.";
    }

    public boolean login(String email, String password) {
        User user = userDAO.findByEmail(normalize(email));
        if (user != null && passwordMatches(password, user.getPasswordHash())) {
            currentUser = user;
            return true;
        }
        return false;
    }

    public void logout() {
        currentUser = null;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    private String normalize(String email) {
        return email == null ? "" : email.trim().toLowerCase();
    }

    private String hash(String password) {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        String saltHex = toHex(salt);
        return saltHex + ":" + sha256(saltHex + password);
    }

    private boolean passwordMatches(String password, String stored) {
        String[] parts = stored.split(":");
        if (parts.length != 2) {
            return false;
        }
        return sha256(parts[0] + password).equals(parts[1]);
    }

    private String sha256(String text) {
        try {
            return toHex(MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    private String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}

package src;

import java.sql.*;

public class AuthManager {
    // simple in-memory lockout tracking per username for this session
    private static final java.util.Map<String, Integer> attempts = new java.util.HashMap<>();

    public static boolean signup(String username, char[] password) throws SQLException {
        return signup(username, password, null);
    }

    public static boolean signup(String username, char[] password, String name) throws SQLException {
        byte[] salt = SecurityUtil.generateSalt();
        byte[] hash = SecurityUtil.pbkdf2(password, salt);
        try (Connection conn = DBHelper.connect(); PreparedStatement ps = conn.prepareStatement("INSERT INTO users(name, username, pwd_hash, salt) VALUES(?,?,?,?)")) {
            ps.setString(1, name);
            ps.setString(2, username);
            ps.setBytes(3, hash);
            ps.setBytes(4, salt);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            // MySQL duplicate-key error (or other integrity constraint) should be considered "username exists"
            // SQLState '23000' and vendorError 1062 indicate duplicate entry in MySQL
            if (e instanceof java.sql.SQLIntegrityConstraintViolationException) return false;
            if (e.getErrorCode() == 1062) return false;
            String msg = e.getMessage() == null ? "" : e.getMessage().toLowerCase();
            if (msg.contains("duplicate entry") || msg.contains("unique")) return false;
            throw e;
        }
    }

    public static User login(String username, char[] password) throws SQLException {
        int att = attempts.getOrDefault(username, 0);
        if (att >= 3) return null; // locked out for this session

        try (Connection conn = DBHelper.connect(); PreparedStatement ps = conn.prepareStatement("SELECT id, pwd_hash, salt FROM users WHERE username = ?")) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    attempts.put(username, att + 1);
                    return null;
                }
                int id = rs.getInt(1);
                byte[] dbHash = rs.getBytes(2);
                byte[] salt = rs.getBytes(3);
                // If the stored hash or salt is missing, treat as failed login rather than throwing
                if (dbHash == null || salt == null || salt.length == 0) {
                    attempts.put(username, att + 1);
                    return null;
                }
                byte[] tryHash = SecurityUtil.pbkdf2(password, salt);
                if (SecurityUtil.slowEquals(dbHash, tryHash)) {
                    attempts.remove(username);
                    return new User(id, username);
                } else {
                    attempts.put(username, att + 1);
                    return null;
                }
            }
        }
    }
}

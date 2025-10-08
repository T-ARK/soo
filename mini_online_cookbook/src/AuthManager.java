package src;

import java.sql.*;

public class AuthManager {
    // simple in-memory lockout tracking per username for this session
    private static final java.util.Map<String, Integer> attempts = new java.util.HashMap<>();

    public static boolean signup(String username, char[] password) throws SQLException {
        byte[] salt = SecurityUtil.generateSalt();
        byte[] hash = SecurityUtil.pbkdf2(password, salt);
        try (Connection conn = DBHelper.connect(); PreparedStatement ps = conn.prepareStatement("INSERT INTO users(username, pwd_hash, salt) VALUES(?,?,?)")) {
            ps.setString(1, username);
            ps.setBytes(2, hash);
            ps.setBytes(3, salt);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            if (e.getMessage().contains("UNIQUE")) return false;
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

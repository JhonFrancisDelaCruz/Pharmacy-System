package dao;

import db.DBconnection;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HexFormat;
import model.User;

public class UserDAO {

    /** Returns the user, or null if the username or password is wrong. */
    public User login(String username, String password) throws SQLException {
        String sql = "SELECT user_id, username, full_name FROM users WHERE username = ? AND password_hash = ?";
        try (Connection con = DBconnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, hash(password));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? new User(rs.getInt(1), rs.getString(2), rs.getString(3)) : null;
            }
        }
    }

    /** Creates the account and returns its recovery code. */
    public String register(String fullName, String username, String password) throws SQLException {
        String code = newRecoveryCode();
        String sql = "INSERT INTO users (username, password_hash, full_name, recovery_hash) VALUES (?, ?, ?, ?)";
        try (Connection con = DBconnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, hash(password));
            ps.setString(3, fullName);
            ps.setString(4, hash(clean(code)));
            ps.executeUpdate();
        }
        return code;
    }

    /**
     * Changes the password if the recovery code is correct. A code works only once,
     * so a new one is returned. Returns null if the username or code is wrong.
     */
    public String resetPassword(String username, String code, String newPassword) throws SQLException {
        String next = newRecoveryCode();
        String sql = "UPDATE users SET password_hash = ?, recovery_hash = ? "
                + "WHERE username = ? AND recovery_hash = ?";
        try (Connection con = DBconnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, hash(newPassword));
            ps.setString(2, hash(clean(next)));
            ps.setString(3, username);
            ps.setString(4, hash(clean(code)));
            return ps.executeUpdate() == 1 ? next : null;
        }
    }

    /** A random code such as K7QM-2XHD-9PRT (no confusing letters like O and 0). */
    private static String newRecoveryCode() {
        String letters = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
        SecureRandom random = new SecureRandom();
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < 12; i++) {
            if (i > 0 && i % 4 == 0) {
                code.append('-');
            }
            code.append(letters.charAt(random.nextInt(letters.length())));
        }
        return code.toString();
    }

    /** Ignores dashes, spaces and small letters when the user types the code. */
    private static String clean(String code) {
        return code.replace("-", "").replace(" ", "").toUpperCase();
    }

    private static String hash(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(password.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}

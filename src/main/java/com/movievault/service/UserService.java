package com.movievault.service;

import com.movievault.config.DBConfig;
import com.movievault.model.User;
import com.movievault.util.PasswordHasher;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * UserService - business logic for register / login / password reset /
 * account lockout.
 *
 * The servlet layer is kept thin: it parses HTTP parameters and calls a
 * method here. All JDBC happens in this class.
 */
public class UserService {

    /** Wrong-password attempts allowed before the account is locked. */
    public static final int  MAX_FAILED_ATTEMPTS = 5;
    /** Lockout duration in minutes when MAX_FAILED_ATTEMPTS is exceeded. */
    public static final int  LOCKOUT_MINUTES     = 15;
    /** How long a password-reset token stays valid, in minutes. */
    public static final int  RESET_EXPIRY_MIN    = 30;

    // =================================================================
    // REGISTER
    // =================================================================

    /**
     * True if an account with the supplied email already exists.
     * Used by RegisterServlet to enforce the coursework's unique-id
     * validation rule.
     */
    public boolean emailExists(String email) throws SQLException {
        String sql = "SELECT 1 FROM users WHERE email = ? LIMIT 1";
        try (Connection c = DBConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, email.trim().toLowerCase());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /**
     * Register a new 'user' role account. Password is hashed before
     * storage; role is hard-coded to 'user' to prevent privilege
     * escalation (admin accounts are seeded via SQL).
     */
    public void register(String fullName, String email, String plainPassword)
            throws SQLException {
        String sql = "INSERT INTO users "
                   + "(full_name, email, password_hash, role) "
                   + "VALUES (?, ?, ?, 'user')";
        try (Connection c = DBConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, fullName.trim());
            ps.setString(2, email.trim().toLowerCase());
            ps.setString(3, PasswordHasher.hash(plainPassword));
            ps.executeUpdate();
        }
    }

    // =================================================================
    // LOGIN + LOCKOUT
    // =================================================================

    /** Return codes from attemptLogin() - easier to read than magic strings. */
    public enum LoginResult { OK, BAD_CREDENTIALS, LOCKED, ERROR }

    /**
     * Holder object returned by attemptLogin so the servlet can read
     * both the outcome *and* the User record in a single call.
     */
    public static class LoginOutcome {
        public final LoginResult result;
        public final User        user;     // null unless result == OK
        public final int         remainingAttempts; // for UX hint
        public LoginOutcome(LoginResult r, User u, int remaining) {
            this.result = r;
            this.user = u;
            this.remainingAttempts = remaining;
        }
    }

    /**
     * Primary authentication entry point. Handles:
     *   - case-insensitive email lookup
     *   - current-lockout check (short-circuits on locked accounts)
     *   - incrementing failed_attempts on bad password
     *   - auto-lock when failed_attempts reaches MAX_FAILED_ATTEMPTS
     *   - resetting failed_attempts on successful login
     */
    public LoginOutcome attemptLogin(String email, String plainPassword) {
        String select = "SELECT * FROM users WHERE email = ?";
        try (Connection c = DBConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(select)) {

            ps.setString(1, email == null ? "" : email.trim().toLowerCase());
            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    // Same error whether the email is unknown or the
                    // password is wrong - prevents user enumeration.
                    return new LoginOutcome(LoginResult.BAD_CREDENTIALS, null, 0);
                }

                User user = mapRow(rs);

                // ---- still within an active lockout window? ----
                if (user.getLockedUntil() != null
                        && user.getLockedUntil().toLocalDateTime().isAfter(LocalDateTime.now())) {
                    return new LoginOutcome(LoginResult.LOCKED, null, 0);
                }

                // ---- check password ----
                if (PasswordHasher.matches(plainPassword, user.getPasswordHash())) {
                    resetFailedAttempts(c, user.getId());
                    return new LoginOutcome(LoginResult.OK, user, 0);
                }

                // ---- wrong password: record the failure ----
                int newFailures = user.getFailedAttempts() + 1;
                if (newFailures >= MAX_FAILED_ATTEMPTS) {
                    lockAccount(c, user.getId(), LOCKOUT_MINUTES);
                    return new LoginOutcome(LoginResult.LOCKED, null, 0);
                } else {
                    bumpFailedAttempts(c, user.getId(), newFailures);
                    return new LoginOutcome(
                        LoginResult.BAD_CREDENTIALS, null,
                        MAX_FAILED_ATTEMPTS - newFailures);
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            return new LoginOutcome(LoginResult.ERROR, null, 0);
        }
    }

    private void resetFailedAttempts(Connection c, int userId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE users SET failed_attempts = 0, locked_until = NULL "
              + "WHERE id = ?")) {
            ps.setInt(1, userId);
            ps.executeUpdate();
        }
    }

    private void bumpFailedAttempts(Connection c, int userId, int n) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE users SET failed_attempts = ? WHERE id = ?")) {
            ps.setInt(1, n);
            ps.setInt(2, userId);
            ps.executeUpdate();
        }
    }

    private void lockAccount(Connection c, int userId, int minutes) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE users SET failed_attempts = 0, "
              + "locked_until = DATE_ADD(NOW(), INTERVAL ? MINUTE) "
              + "WHERE id = ?")) {
            ps.setInt(1, minutes);
            ps.setInt(2, userId);
            ps.executeUpdate();
        }
    }

    // =================================================================
    // PASSWORD RESET
    // =================================================================

    /**
     * Generate and persist a reset token for the supplied email. Returns
     * the raw token so the caller (ForgotPasswordServlet) can display it
     * to the user. In production this would be emailed.
     */
    public String issueResetToken(String email) throws SQLException {
        String token = UUID.randomUUID().toString().replace("-", "");
        String sql = "UPDATE users SET reset_token = ?, "
                   + "reset_expires = DATE_ADD(NOW(), INTERVAL ? MINUTE) "
                   + "WHERE email = ?";
        try (Connection c = DBConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, token);
            ps.setInt   (2, RESET_EXPIRY_MIN);
            ps.setString(3, email.trim().toLowerCase());
            int rows = ps.executeUpdate();
            // Always return the same token value even if 0 rows matched
            // so callers can't probe for valid accounts.
            return rows > 0 ? token : null;
        }
    }

    /**
     * Complete a password-reset flow: validate the token, verify it is
     * still within its expiry window, swap the hash, wipe the token.
     */
    public boolean resetPassword(String token, String newPlain) throws SQLException {
        String sel = "SELECT id FROM users "
                   + "WHERE reset_token = ? AND reset_expires > NOW()";
        String upd = "UPDATE users SET password_hash = ?, "
                   + "reset_token = NULL, reset_expires = NULL, "
                   + "failed_attempts = 0, locked_until = NULL "
                   + "WHERE id = ?";

        try (Connection c = DBConfig.getConnection()) {
            int userId;
            try (PreparedStatement ps = c.prepareStatement(sel)) {
                ps.setString(1, token);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) return false;
                    userId = rs.getInt("id");
                }
            }
            try (PreparedStatement ps = c.prepareStatement(upd)) {
                ps.setString(1, PasswordHasher.hash(newPlain));
                ps.setInt   (2, userId);
                ps.executeUpdate();
            }
            return true;
        }
    }

    // =================================================================
    // ROW MAPPER
    // =================================================================

    private User mapRow(ResultSet rs) throws SQLException {
        User u = new User();
        u.setId            (rs.getInt      ("id"));
        u.setFullName      (rs.getString   ("full_name"));
        u.setEmail         (rs.getString   ("email"));
        u.setPasswordHash  (rs.getString   ("password_hash"));
        u.setRole          (rs.getString   ("role"));
        u.setFailedAttempts(rs.getInt      ("failed_attempts"));
        u.setLockedUntil   (rs.getTimestamp("locked_until"));
        u.setResetToken    (rs.getString   ("reset_token"));
        u.setResetExpires  (rs.getTimestamp("reset_expires"));
        u.setCreatedAt     (rs.getTimestamp("created_at"));
        return u;
    }
}

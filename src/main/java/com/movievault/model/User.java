package com.movievault.model;

import java.sql.Timestamp;

/**
 * User model - represents a row in the `users` table.
 *
 * Two roles exist: "admin" (full CRUD over movies) and "user" (browse &
 * watchlist). Auth fields (failed_attempts, locked_until, reset_token)
 * are held here so the service layer can enforce the lockout + reset
 * policies required by the coursework brief.
 */
public class User {

    private int       id;
    private String    fullName;
    private String    email;
    private String    passwordHash;
    private String    role;            // "admin" or "user"
    private int       failedAttempts;
    private Timestamp lockedUntil;
    private String    resetToken;
    private Timestamp resetExpires;
    private Timestamp createdAt;

    public User() { }

    public User(String fullName, String email, String passwordHash, String role) {
        this.fullName     = fullName;
        this.email        = email;
        this.passwordHash = passwordHash;
        this.role         = role;
    }

    // ---------- getters / setters ----------

    public int getId()                     { return id; }
    public void setId(int id)              { this.id = id; }

    public String getFullName()            { return fullName; }
    public void setFullName(String v)      { this.fullName = v; }

    public String getEmail()               { return email; }
    public void setEmail(String v)         { this.email = v; }

    public String getPasswordHash()        { return passwordHash; }
    public void setPasswordHash(String v)  { this.passwordHash = v; }

    public String getRole()                { return role; }
    public void setRole(String v)          { this.role = v; }

    public int getFailedAttempts()         { return failedAttempts; }
    public void setFailedAttempts(int v)   { this.failedAttempts = v; }

    public Timestamp getLockedUntil()      { return lockedUntil; }
    public void setLockedUntil(Timestamp v){ this.lockedUntil = v; }

    public String getResetToken()          { return resetToken; }
    public void setResetToken(String v)    { this.resetToken = v; }

    public Timestamp getResetExpires()     { return resetExpires; }
    public void setResetExpires(Timestamp v){ this.resetExpires = v; }

    public Timestamp getCreatedAt()        { return createdAt; }
    public void setCreatedAt(Timestamp v)  { this.createdAt = v; }

    // ---------- convenience ----------

    public boolean isAdmin() { return "admin".equalsIgnoreCase(role); }
}

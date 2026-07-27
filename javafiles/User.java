package com.campus.booking.model;

import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.List;

/**
 * A user in the booking system (Admin, Staff, or Student).
 * Owned by Dev1 — Core Data & Security Module.
 */
public abstract class User implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String userId;
    private final String username;
    private final String hashedPassword;
    private final String fullName;

    protected User(String userId, String username, String hashedPassword, String fullName) {
        this.userId = userId;
        this.username = username;
        this.hashedPassword = hashedPassword;
        this.fullName = fullName;
    }

    public String getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public String getHashedPassword() {
        return hashedPassword;
    }

    public String getFullName() {
        return fullName;
    }

    /** Compares a plain-text password against the stored SHA-256 hash. */
    public boolean authenticate(String plainTextPassword) {
        if (plainTextPassword == null) {
            return false;
        }
        return hashedPassword != null && hashedPassword.equals(hash(plainTextPassword));
    }

    /** The short label shown by the GUI's read-only role indicator (e.g. "Student"). */
    public abstract String getRoleLabel();

    /** The set of permission strings this role grants, consulted by UserManager.checkPermission(). */
    public abstract List<String> getPermissions();

    public static String hash(String plainText) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(plainText.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }
}

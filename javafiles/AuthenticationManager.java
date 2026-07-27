package com.campus.booking.manager;

import com.campus.booking.exception.UnauthorizedAccessException;
import com.campus.booking.model.User;
import com.campus.booking.model.Permissions;
import com.campus.booking.persistence.FileManager;

/**
 * Manages authentication sessions, user login/logout, and RBAC permission checks.
 * Owned by Dev1 — Core Data & Security Module.
 */
public class AuthenticationManager {

    private final ResourceManager<User> userStore;
    private final FileManager fileManager;
    private User currentUser;

    public AuthenticationManager(ResourceManager<User> userStore, FileManager fileManager) {
        this.userStore = userStore;
        this.fileManager = fileManager;
    }

    public synchronized boolean login(String username, String password) {
        for (User u : userStore.getAll()) {
            if (u.getUsername().equalsIgnoreCase(username)) {
                if (u.authenticate(password)) {
                    this.currentUser = u;
                    fileManager.appendLog("USER_LOGIN | User " + u.getUserId() + " logged in successfully.");
                    return true;
                }
            }
        }
        fileManager.appendLog("LOGIN_FAILED | Failed login attempt for username: " + username);
        return false;
    }

    public synchronized void logout() {
        if (currentUser != null) {
            fileManager.appendLog("USER_LOGOUT | User " + currentUser.getUserId() + " logged out.");
            this.currentUser = null;
        }
    }

    public synchronized User getCurrentUser() {
        return currentUser;
    }

    public synchronized void checkPermission(User user, String permission) throws UnauthorizedAccessException {
        if (user == null || !user.getPermissions().contains(permission)) {
            throw new UnauthorizedAccessException("User " + (user != null ? user.getUserId() : "Guest") + 
                    " is not authorized to perform action: " + permission);
        }
    }
}

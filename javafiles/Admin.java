package com.campus.booking.model;

import java.util.List;

/** An administrator account — full RBAC permission set, including approvals and management. */
public class Admin extends User {

    private final String adminLevel;

    public Admin(String userId, String username, String hashedPassword, String fullName, String adminLevel) {
        super(userId, username, hashedPassword, fullName);
        this.adminLevel = adminLevel;
    }

    public String getAdminLevel() {
        return adminLevel;
    }

    @Override
    public String getRoleLabel() {
        return "Admin";
    }

    @Override
    public List<String> getPermissions() {
        return List.of(
                Permissions.VIEW_RESOURCE,
                Permissions.BOOK_RESOURCE,
                Permissions.CANCEL_OWN_BOOKING,
                Permissions.VIEW_RADAR,
                Permissions.APPROVE_BOOKING,
                Permissions.REJECT_BOOKING,
                Permissions.MANAGE_RESOURCE,
                Permissions.MANAGE_USER
        );
    }
}

package com.campus.booking.model;

import java.util.List;

/**
 * A staff account — can browse resources and book/cancel their own bookings.
 * Owned by Dev1 — Core Data & Security Module.
 */
public class Staff extends User {

    private final String department;

    public Staff(String userId, String username, String hashedPassword, String fullName, String department) {
        super(userId, username, hashedPassword, fullName);
        this.department = department;
    }

    public String getDepartment() {
        return department;
    }

    @Override
    public String getRoleLabel() {
        return "Staff";
    }

    @Override
    public List<String> getPermissions() {
        return List.of(
                Permissions.VIEW_RESOURCE,
                Permissions.BOOK_RESOURCE,
                Permissions.CANCEL_OWN_BOOKING
        );
    }
}

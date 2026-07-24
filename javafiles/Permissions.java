package com.campus.booking.model;

/**
 * Centralised permission-string constants so RBAC checks (UserManager.checkPermission)
 * and role classes never rely on hand-typed literals scattered around the codebase.
 */
public final class Permissions {

    public static final String VIEW_RESOURCE = "VIEW_RESOURCE";
    public static final String BOOK_RESOURCE = "BOOK_RESOURCE";
    public static final String CANCEL_OWN_BOOKING = "CANCEL_OWN_BOOKING";
    public static final String VIEW_RADAR = "VIEW_RADAR";
    public static final String APPROVE_BOOKING = "APPROVE_BOOKING";
    public static final String REJECT_BOOKING = "REJECT_BOOKING";
    public static final String MANAGE_RESOURCE = "MANAGE_RESOURCE";
    public static final String MANAGE_USER = "MANAGE_USER";

    private Permissions() {
    }
}

package com.campus.booking.model;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * A bookable campus resource (room, lab, equipment, study space, ...).
 * Owned by Dev2 — Business Logic & Resource Management.
 */
public abstract class Resource implements Serializable {
    private static final long serialVersionUID = 1L;

    /** AVAILABLE = no active bookings, PARTIALLY_BOOKED = has active bookings, INACTIVE = withdrawn by an admin. */
    public enum Status { AVAILABLE, PARTIALLY_BOOKED, INACTIVE }

    private final String resourceId;
    private final String type;
    private final String location;
    private final int capacity;
    private Status status;

    public Resource(String resourceId, String type, String location, int capacity, Status status) {
        this.resourceId = resourceId;
        this.type = type;
        this.location = location;
        this.capacity = capacity;
        this.status = status;
    }

    public String getResourceId() {
        return resourceId;
    }

    public String getType() {
        return type;
    }

    public String getLocation() {
        return location;
    }

    public int getCapacity() {
        return capacity;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    /** Whether the resource can be requested at all (i.e. hasn't been deactivated by an admin). */
    public boolean isAvailable() {
        return status != Status.INACTIVE;
    }

    /**
     * Time-scoped availability check. Deliberately shallow: whether a *specific* slot is
     * free depends on existing bookings, which BookingManager.hasConflict() resolves —
     * this only rules out resources an admin has taken offline entirely.
     */
    public boolean isAvailable(LocalDateTime start, LocalDateTime end) {
        return isAvailable();
    }

    /**
     * Get the maximum allowed booking duration in hours for this specific resource type.
     */
    public abstract int getMaxDurationHours();
}

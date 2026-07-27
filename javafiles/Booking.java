package com.campus.booking.model;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * A single booking request against a Resource, made by a User.
 * Owned by Dev2 — Business Logic & Resource Management.
 */
public class Booking implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum ApprovalStatus { PENDING, APPROVED, REJECTED, CANCELLED }

    private final String bookingId;
    private final String resourceId;
    private final String userId;
    private final LocalDateTime startTime;
    private final LocalDateTime endTime;
    private ApprovalStatus approvalStatus;

    public Booking(String bookingId, String resourceId, String userId,
                    LocalDateTime startTime, LocalDateTime endTime) {
        this.bookingId = bookingId;
        this.resourceId = resourceId;
        this.userId = userId;
        this.startTime = startTime;
        this.endTime = endTime;
        this.approvalStatus = ApprovalStatus.PENDING;
    }

    public String getBookingId() {
        return bookingId;
    }

    public String getResourceId() {
        return resourceId;
    }

    public String getUserId() {
        return userId;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public ApprovalStatus getApprovalStatus() {
        return approvalStatus;
    }

    public void setApprovalStatus(ApprovalStatus approvalStatus) {
        this.approvalStatus = approvalStatus;
    }

    /**
     * True if this booking's time range overlaps another's on the same resource.
     * Cancelled/rejected bookings never conflict — they're no longer "active".
     */
    public boolean overlapsWith(Booking other) {
        if (other == null || other == this) {
            return false;
        }
        if (this.approvalStatus == ApprovalStatus.CANCELLED || this.approvalStatus == ApprovalStatus.REJECTED
                || other.approvalStatus == ApprovalStatus.CANCELLED || other.approvalStatus == ApprovalStatus.REJECTED) {
            return false;
        }
        return this.startTime.isBefore(other.endTime) && other.startTime.isBefore(this.endTime);
    }
}

package com.campus.booking.manager;

import com.campus.booking.exception.InvalidBookingDurationException;
import com.campus.booking.exception.ResourceUnavailableException;
import com.campus.booking.exception.UnauthorizedAccessException;
import com.campus.booking.model.Booking;
import com.campus.booking.model.Resource;
import com.campus.booking.model.User;
import com.campus.booking.model.Permissions;
import com.campus.booking.persistence.FileManager;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * Orchestrates booking creation, validation rules, conflicts and cancellations.
 * Owned by Dev2 — Business Logic & Resource Management.
 */
public class BookingManager {
    private final ResourceManager<Booking> bookingStore;
    private final ResourceManager<Resource> resourceStore;
    private final FileManager fileManager;

    public BookingManager(ResourceManager<Booking> bookingStore,
                          ResourceManager<Resource> resourceStore,
                          FileManager fileManager) {
        this.bookingStore = bookingStore;
        this.resourceStore = resourceStore;
        this.fileManager = fileManager;
    }

    public synchronized Booking createBooking(String resourceId, String userId,
                                              LocalDateTime startTime, LocalDateTime endTime,
                                              User currentUser, boolean overrideRules)
            throws InvalidBookingDurationException, ResourceUnavailableException, UnauthorizedAccessException {
        
        // 1. Authorization check
        if (currentUser == null || !currentUser.getPermissions().contains(Permissions.BOOK_RESOURCE)) {
            throw new UnauthorizedAccessException("User does not have permission to book resources.");
        }

        // 2. Resource existence & status check
        Resource resource = resourceStore.findById(resourceId);
        if (resource == null) {
            throw new ResourceUnavailableException("Resource " + resourceId + " does not exist.");
        }
        if (!resource.isAvailable()) {
            throw new ResourceUnavailableException("Resource is offline/inactive.");
        }

        // 3. Time duration validation
        if (endTime.isBefore(startTime) || endTime.isEqual(startTime)) {
            throw new InvalidBookingDurationException("End time must be strictly after start time.");
        }

        long hours = Duration.between(startTime, endTime).toHours();
        int maxHours = resource.getMaxDurationHours();
        if (hours > maxHours && !overrideRules) {
            throw new InvalidBookingDurationException("Booking duration exceeds maximum allowed hours for " + resource.getType() + " (" + maxHours + " hours).");
        }

        // 4. Overlap/Conflict check with APPROVED bookings
        Booking tempBooking = new Booking("temp", resourceId, userId, startTime, endTime);
        for (Booking existing : bookingStore.getAll()) {
            if (existing.getResourceId().equals(resourceId) && existing.getApprovalStatus() == Booking.ApprovalStatus.APPROVED) {
                if (tempBooking.overlapsWith(existing)) {
                    if (overrideRules && currentUser.getPermissions().contains(Permissions.APPROVE_BOOKING)) {
                        // Admin overrides the overlap
                        fileManager.appendLog("OVERRIDE_RULE | Admin " + currentUser.getUserId() + " bypassed overlap warning for resource " + resourceId);
                    } else {
                        throw new ResourceUnavailableException("Resource is already booked during this time range.");
                    }
                }
            }
        }

        // 5. Create and save the booking
        String bookingId = "B" + String.format("%03d", bookingStore.getAll().size() + 1);
        Booking booking = new Booking(bookingId, resourceId, userId, startTime, endTime);
        
        // If an admin creates it and overrides, we can pre-approve it
        if (overrideRules && currentUser.getPermissions().contains(Permissions.APPROVE_BOOKING)) {
            booking.setApprovalStatus(Booking.ApprovalStatus.APPROVED);
            fileManager.appendLog("BOOKING_CREATED | Booking " + bookingId + " created and pre-approved by Admin " + currentUser.getUserId());
        } else {
            fileManager.appendLog("BOOKING_CREATED | Booking " + bookingId + " created by User " + userId + " (PENDING).");
        }

        bookingStore.add(booking);
        fileManager.saveBookings(bookingStore.getAll());
        
        // Update resource status in memory
        updateResourceStatus(resourceId);
        
        return booking;
    }

    public synchronized void cancelBooking(String bookingId, User currentUser)
            throws UnauthorizedAccessException {
        Booking booking = bookingStore.findById(bookingId);
        if (booking == null) {
            return;
        }

        // Authorization check: Admin can cancel any booking, others only their own
        boolean isAdmin = currentUser != null && currentUser.getPermissions().contains(Permissions.CANCEL_OWN_BOOKING) && currentUser.getPermissions().contains(Permissions.APPROVE_BOOKING);
        boolean isOwner = currentUser != null && booking.getUserId().equals(currentUser.getUserId()) && currentUser.getPermissions().contains(Permissions.CANCEL_OWN_BOOKING);

        if (!isAdmin && !isOwner) {
            throw new UnauthorizedAccessException("You do not have permission to cancel this booking.");
        }

        if (booking.getApprovalStatus() == Booking.ApprovalStatus.CANCELLED) {
            throw new UnauthorizedAccessException("Booking is already cancelled.");
        }
        if (booking.getApprovalStatus() == Booking.ApprovalStatus.REJECTED) {
            throw new UnauthorizedAccessException("Cannot cancel a rejected booking.");
        }

        booking.setApprovalStatus(Booking.ApprovalStatus.CANCELLED);
        fileManager.saveBookings(bookingStore.getAll());
        
        fileManager.appendLog("BOOKING_CANCELLED | Booking " + bookingId + " cancelled by " + currentUser.getUserId());
        
        updateResourceStatus(booking.getResourceId());
    }

    public synchronized void approveBooking(String bookingId, User currentUser)
            throws UnauthorizedAccessException {
        if (currentUser == null || !currentUser.getPermissions().contains(Permissions.APPROVE_BOOKING)) {
            throw new UnauthorizedAccessException("Only administrators can approve bookings.");
        }

        Booking booking = bookingStore.findById(bookingId);
        if (booking == null) {
            return;
        }

        if (booking.getApprovalStatus() != Booking.ApprovalStatus.PENDING) {
            throw new UnauthorizedAccessException("Only PENDING bookings can be approved.");
        }

        booking.setApprovalStatus(Booking.ApprovalStatus.APPROVED);
        fileManager.appendLog("BOOKING_APPROVED | Booking " + bookingId + " approved by Admin " + currentUser.getUserId());

        // Conflict Arbitration: Auto-reject other pending bookings that overlap with this approved booking
        for (Booking other : bookingStore.getAll()) {
            if (!other.getBookingId().equals(bookingId) && other.getResourceId().equals(booking.getResourceId()) 
                    && other.getApprovalStatus() == Booking.ApprovalStatus.PENDING) {
                if (booking.overlapsWith(other)) {
                    other.setApprovalStatus(Booking.ApprovalStatus.REJECTED);
                    fileManager.appendLog("BOOKING_AUTO_REJECTED | Booking " + other.getBookingId() + " rejected due to overlap with approved booking " + bookingId);
                }
            }
        }

        fileManager.saveBookings(bookingStore.getAll());
        updateResourceStatus(booking.getResourceId());
    }

    public synchronized void rejectBooking(String bookingId, User currentUser)
            throws UnauthorizedAccessException {
        if (currentUser == null || !currentUser.getPermissions().contains(Permissions.REJECT_BOOKING)) {
            throw new UnauthorizedAccessException("Only administrators can reject bookings.");
        }

        Booking booking = bookingStore.findById(bookingId);
        if (booking == null) {
            return;
        }

        if (booking.getApprovalStatus() != Booking.ApprovalStatus.PENDING) {
            throw new UnauthorizedAccessException("Only PENDING bookings can be rejected.");
        }

        booking.setApprovalStatus(Booking.ApprovalStatus.REJECTED);
        fileManager.saveBookings(bookingStore.getAll());
        
        fileManager.appendLog("BOOKING_REJECTED | Booking " + bookingId + " rejected by Admin " + currentUser.getUserId());
        
        updateResourceStatus(booking.getResourceId());
    }

    private void updateResourceStatus(String resourceId) {
        Resource r = resourceStore.findById(resourceId);
        if (r == null || r.getStatus() == Resource.Status.INACTIVE) {
            return;
        }
        
        boolean hasActiveBookings = false;
        LocalDateTime now = LocalDateTime.now();
        for (Booking b : bookingStore.getAll()) {
            if (b.getResourceId().equals(resourceId) && b.getApprovalStatus() == Booking.ApprovalStatus.APPROVED) {
                if (now.isAfter(b.getStartTime()) && now.isBefore(b.getEndTime())) {
                    hasActiveBookings = true;
                    break;
                }
            }
        }
        
        if (hasActiveBookings) {
            r.setStatus(Resource.Status.PARTIALLY_BOOKED);
        } else {
            r.setStatus(Resource.Status.AVAILABLE);
        }
        fileManager.saveResources(resourceStore.getAll());
    }
}

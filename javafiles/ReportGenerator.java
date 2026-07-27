package com.campus.booking.manager;

import com.campus.booking.model.Booking;
import com.campus.booking.model.Resource;

import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Generates statistics and reports for the system.
 */
public class ReportGenerator {

    private final ResourceManager<Booking> bookingStore;
    private final ResourceManager<Resource> resourceStore;

    public ReportGenerator(ResourceManager<Booking> bookingStore, ResourceManager<Resource> resourceStore) {
        this.bookingStore = bookingStore;
        this.resourceStore = resourceStore;
    }

    public String generateFullReport() {
        List<Booking> bookings = bookingStore.getAll();
        List<Resource> resources = resourceStore.getAll();
        
        StringBuilder report = new StringBuilder();
        report.append("=========================================\n");
        report.append("       SYSTEM STATISTICS & REPORT        \n");
        report.append("=========================================\n\n");

        report.append("Total Resources: ").append(resources.size()).append("\n");
        report.append("Total Bookings: ").append(bookings.size()).append("\n\n");

        // Calculate most booked resources
        Map<String, Integer> resourceCounts = new HashMap<>();
        Map<Integer, Integer> hourCounts = new HashMap<>();

        int approvedCount = 0;
        int rejectedCount = 0;
        int cancelledCount = 0;
        int pendingCount = 0;

        for (Booking b : bookings) {
            switch (b.getApprovalStatus()) {
                case APPROVED: approvedCount++; break;
                case REJECTED: rejectedCount++; break;
                case CANCELLED: cancelledCount++; break;
                case PENDING: pendingCount++; break;
            }

            if (b.getApprovalStatus() == Booking.ApprovalStatus.APPROVED || b.getApprovalStatus() == Booking.ApprovalStatus.PENDING) {
                resourceCounts.put(b.getResourceId(), resourceCounts.getOrDefault(b.getResourceId(), 0) + 1);
                int hour = b.getStartTime().getHour();
                hourCounts.put(hour, hourCounts.getOrDefault(hour, 0) + 1);
            }
        }

        report.append("--- Booking Status Breakdown ---\n");
        report.append("Approved Bookings: ").append(approvedCount).append("\n");
        report.append("Pending Bookings: ").append(pendingCount).append("\n");
        report.append("Rejected Bookings: ").append(rejectedCount).append("\n");
        report.append("Cancelled Bookings: ").append(cancelledCount).append("\n\n");

        report.append("--- Most Booked Resources (Active/Pending) ---\n");
        resourceCounts.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(5)
                .forEach(e -> {
                    Resource r = resourceStore.findById(e.getKey());
                    String name = r != null ? r.getType() + " (" + r.getResourceId() + ")" : e.getKey();
                    report.append(name).append(": ").append(e.getValue()).append(" bookings\n");
                });
        report.append("\n");

        report.append("--- Popular Booking Times ---\n");
        hourCounts.entrySet().stream()
                .sorted(Map.Entry.<Integer, Integer>comparingByValue().reversed())
                .limit(5)
                .forEach(e -> {
                    String time = String.format("%02d:00", e.getKey());
                    report.append(time).append(": ").append(e.getValue()).append(" bookings\n");
                });
        
        report.append("\n=========================================\n");
        return report.toString();
    }
}

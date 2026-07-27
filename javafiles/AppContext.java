package com.campus.booking;

import com.campus.booking.manager.BookingManager;
import com.campus.booking.manager.ResourceManager;
import com.campus.booking.manager.AuthenticationManager;
import com.campus.booking.model.Admin;
import com.campus.booking.model.Booking;
import com.campus.booking.model.Resource;
import com.campus.booking.model.Staff;
import com.campus.booking.model.Student;
import com.campus.booking.model.User;
import com.campus.booking.model.StudyRoom;
import com.campus.booking.model.EventSpace;
import com.campus.booking.model.LabEquipment;
import com.campus.booking.persistence.FileManager;

import java.util.List;

/**
 * Application-wide singleton that wires the manager/persistence layers
 * together and hands out shared instances to the GUI. Loaded once at
 * startup by Main; the GUI layer only ever reaches this through
 * {@link #getInstance()}.
 */
public final class AppContext {

    private static AppContext instance;

    private final FileManager fileManager;
    private final ResourceManager<User> userStore;
    private final ResourceManager<Resource> resourceStore;
    private final ResourceManager<Booking> bookingStore;
    private final AuthenticationManager userManager;
    private final BookingManager bookingManager;

    private AppContext() {
        this.fileManager = new FileManager("data");
        this.userStore = new ResourceManager<>(User::getUserId);
        this.resourceStore = new ResourceManager<>(Resource::getResourceId);
        this.bookingStore = new ResourceManager<>(Booking::getBookingId);

        this.userManager = new AuthenticationManager(userStore, fileManager);
        this.bookingManager = new BookingManager(bookingStore, resourceStore, fileManager);

        loadOrSeedData();
    }

    public static synchronized AppContext getInstance() {
        if (instance == null) {
            instance = new AppContext();
        }
        return instance;
    }

    public AuthenticationManager getAuthenticationManager() {
        return userManager;
    }

    public BookingManager getBookingManager() {
        return bookingManager;
    }

    public ResourceManager<Resource> getResourceStore() {
        return resourceStore;
    }

    public ResourceManager<Booking> getBookingStore() {
        return bookingStore;
    }

    public FileManager getFileManager() {
        return fileManager;
    }

    /** Loads persisted data if present; otherwise seeds a small demo dataset so the app is usable on first run. */
    private void loadOrSeedData() {
        List<User> users = fileManager.loadUsers();
        List<Resource> resources = fileManager.loadResources();
        List<Booking> bookings = fileManager.loadBookings();

        if (users.isEmpty()) {
            users = seedUsers();
            fileManager.saveUsers(users);
        }
        if (resources.isEmpty()) {
            resources = seedResources();
            fileManager.saveResources(resources);
        }

        userStore.setAll(users);
        resourceStore.setAll(resources);
        bookingStore.setAll(bookings);
    }

    private List<User> seedUsers() {
        return List.of(
                new Admin("U001", "admin", User.hash("admin123"), "System Administrator", "SUPER"),
                new Staff("U002", "staff1", User.hash("staff123"), "Prakash Shrestha", "Library Services"),
                new Student("U003", "student1", User.hash("student123"), "Siddhant Karki", "STU-20831")
        );
    }

    private List<Resource> seedResources() {
        return List.of(
                new StudyRoom("R101", "Library, Floor 2", 6, Resource.Status.AVAILABLE),
                new EventSpace("R102", "Academic Block A", 80, Resource.Status.AVAILABLE),
                new LabEquipment("R103", "IT Building, Room 4", 30, Resource.Status.AVAILABLE),
                new LabEquipment("R104", "AV Equipment Store", 1, Resource.Status.AVAILABLE)
        );
    }
}

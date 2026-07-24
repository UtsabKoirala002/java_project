package com.campus.booking.persistence;

import com.campus.booking.model.Admin;
import com.campus.booking.model.Booking;
import com.campus.booking.model.Resource;
import com.campus.booking.model.Staff;
import com.campus.booking.model.Student;
import com.campus.booking.model.User;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Flat-file persistence for the whole system. Deliberately dependency-free
 * (no JSON/DB library) so the project builds with nothing but the JDK — data
 * is stored as pipe-delimited rows, one entity per line.
 * Owned by Dev1 — Core Data & Security Module.
 */
public class FileManager {

    private static final String DELIM = "|";
    private static final String DELIM_REGEX = "\\|";
    private static final DateTimeFormatter TS = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    private final Path dataDir;
    private final Path usersFile;
    private final Path resourcesFile;
    private final Path bookingsFile;
    private final Path logFile;

    public FileManager(String dataDirPath) {
        this.dataDir = Paths.get(dataDirPath);
        this.usersFile = dataDir.resolve("users.dat");
        this.resourcesFile = dataDir.resolve("resources.dat");
        this.bookingsFile = dataDir.resolve("bookings.dat");
        this.logFile = dataDir.resolve("activity.log");
        try {
            Files.createDirectories(dataDir);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not initialise data directory: " + dataDir, e);
        }
    }

    // ---------------------------------------------------------------- users

    public void saveUsers(List<User> users) {
        List<String> lines = new ArrayList<>();
        for (User u : users) {
            String roleData;
            String roleTag;
            if (u instanceof Student s) {
                roleTag = "STUDENT";
                roleData = s.getStudentNumber();
            } else if (u instanceof Staff st) {
                roleTag = "STAFF";
                roleData = st.getDepartment();
            } else if (u instanceof Admin a) {
                roleTag = "ADMIN";
                roleData = a.getAdminLevel();
            } else {
                continue;
            }
            lines.add(String.join(DELIM, roleTag, u.getUserId(), u.getUsername(),
                    u.getHashedPassword(), u.getFullName(), roleData));
        }
        writeLines(usersFile, lines);
    }

    public List<User> loadUsers() {
        List<User> result = new ArrayList<>();
        for (String line : readLines(usersFile)) {
            String[] p = line.split(DELIM_REGEX, -1);
            if (p.length < 6) {
                continue;
            }
            switch (p[0]) {
                case "STUDENT" -> result.add(new Student(p[1], p[2], p[3], p[4], p[5]));
                case "STAFF" -> result.add(new Staff(p[1], p[2], p[3], p[4], p[5]));
                case "ADMIN" -> result.add(new Admin(p[1], p[2], p[3], p[4], p[5]));
                default -> { /* unknown role tag, skip */ }
            }
        }
        return result;
    }

    // ----------------------------------------------------------- resources

    public void saveResources(List<Resource> resources) {
        List<String> lines = new ArrayList<>();
        for (Resource r : resources) {
            lines.add(String.join(DELIM, r.getResourceId(), r.getType(), r.getLocation(),
                    String.valueOf(r.getCapacity()), r.getStatus().name()));
        }
        writeLines(resourcesFile, lines);
    }

    public List<Resource> loadResources() {
        List<Resource> result = new ArrayList<>();
        for (String line : readLines(resourcesFile)) {
            String[] p = line.split(DELIM_REGEX, -1);
            if (p.length < 5) {
                continue;
            }
            result.add(new Resource(p[0], p[1], p[2], Integer.parseInt(p[3]), Resource.Status.valueOf(p[4])));
        }
        return result;
    }

    // ------------------------------------------------------------ bookings

    public void saveBookings(List<Booking> bookings) {
        List<String> lines = new ArrayList<>();
        for (Booking b : bookings) {
            lines.add(String.join(DELIM, b.getBookingId(), b.getResourceId(), b.getUserId(),
                    b.getStartTime().format(TS), b.getEndTime().format(TS), b.getApprovalStatus().name()));
        }
        writeLines(bookingsFile, lines);
    }

    public List<Booking> loadBookings() {
        List<Booking> result = new ArrayList<>();
        for (String line : readLines(bookingsFile)) {
            String[] p = line.split(DELIM_REGEX, -1);
            if (p.length < 6) {
                continue;
            }
            Booking b = new Booking(p[0], p[1], p[2], LocalDateTime.parse(p[3], TS), LocalDateTime.parse(p[4], TS));
            b.setApprovalStatus(Booking.ApprovalStatus.valueOf(p[5]));
            result.add(b);
        }
        return result;
    }

    // ----------------------------------------------------------------- log

    public void appendLog(String entry) {
        String line = LocalDateTime.now().format(TS) + DELIM + entry;
        try {
            Files.writeString(logFile, line + System.lineSeparator(),
                    StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not append to activity log: " + logFile, e);
        }
    }

    // ------------------------------------------------------------- helpers

    private void writeLines(Path file, List<String> lines) {
        try {
            Files.write(file, lines, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not write to " + file, e);
        }
    }

    private List<String> readLines(Path file) {
        if (!Files.exists(file)) {
            return new ArrayList<>();
        }
        try {
            return Files.readAllLines(file, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read from " + file, e);
        }
    }
}

package com.campus.booking.persistence;

import com.campus.booking.model.Booking;
import com.campus.booking.model.Resource;
import com.campus.booking.model.User;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Binary serialization persistence for the system.
 */
public class FileManager {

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
        this.logFile = dataDir.resolve("system_logs.txt");
        try {
            Files.createDirectories(dataDir);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not initialise data directory: " + dataDir, e);
        }
    }

    // ---------------------------------------------------------------- users

    public void saveUsers(List<User> users) {
        saveData(usersFile, new ArrayList<>(users));
    }

    @SuppressWarnings("unchecked")
    public List<User> loadUsers() {
        List<User> data = (List<User>) loadData(usersFile);
        return data != null ? data : new ArrayList<>();
    }

    // ----------------------------------------------------------- resources

    public void saveResources(List<Resource> resources) {
        saveData(resourcesFile, new ArrayList<>(resources));
    }

    @SuppressWarnings("unchecked")
    public List<Resource> loadResources() {
        List<Resource> data = (List<Resource>) loadData(resourcesFile);
        return data != null ? data : new ArrayList<>();
    }

    // ------------------------------------------------------------ bookings

    public void saveBookings(List<Booking> bookings) {
        saveData(bookingsFile, new ArrayList<>(bookings));
    }

    @SuppressWarnings("unchecked")
    public List<Booking> loadBookings() {
        List<Booking> data = (List<Booking>) loadData(bookingsFile);
        return data != null ? data : new ArrayList<>();
    }

    // ----------------------------------------------------------------- log

    public void appendLog(String entry) {
        String line = LocalDateTime.now().format(TS) + " | " + entry;
        try {
            Files.writeString(logFile, line + System.lineSeparator(),
                    StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not append to activity log: " + logFile, e);
        }
    }

    // ------------------------------------------------------------- helpers

    private void saveData(Path file, Object data) {
        Path backupFile = Paths.get(file.toString() + ".bak");
        
        // Backup before overwrite
        if (Files.exists(file)) {
            try {
                Files.copy(file, backupFile, StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException e) {
                appendLog("ERROR | Could not create backup for " + file.getFileName());
            }
        }
        
        try (ObjectOutputStream oos = new ObjectOutputStream(Files.newOutputStream(file))) {
            oos.writeObject(data);
        } catch (IOException e) {
            appendLog("ERROR | Failed to save data to " + file.getFileName() + ": " + e.getMessage());
            throw new UncheckedIOException("Could not save to " + file, e);
        }
    }

    private Object loadData(Path file) {
        if (!Files.exists(file)) {
            return null;
        }

        try (ObjectInputStream ois = new ObjectInputStream(Files.newInputStream(file))) {
            return ois.readObject();
        } catch (Exception e) {
            appendLog("ERROR | Failed to read data from " + file.getFileName() + ", attempting recovery from backup...");
            return attemptRecovery(file);
        }
    }

    private Object attemptRecovery(Path file) {
        Path backupFile = Paths.get(file.toString() + ".bak");
        if (!Files.exists(backupFile)) {
            appendLog("ERROR | No backup file available for " + file.getFileName());
            return null;
        }

        try (ObjectInputStream ois = new ObjectInputStream(Files.newInputStream(backupFile))) {
            Object data = ois.readObject();
            // Restore backup over corrupted main file
            Files.copy(backupFile, file, StandardCopyOption.REPLACE_EXISTING);
            appendLog("RECOVERY_SUCCESS | Successfully recovered data for " + file.getFileName() + " from backup.");
            return data;
        } catch (Exception e) {
            appendLog("ERROR | Recovery failed for " + file.getFileName() + ". Backup is also corrupted.");
            return null;
        }
    }
}

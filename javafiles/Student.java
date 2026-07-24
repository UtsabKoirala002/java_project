package com.campus.booking.model;

import java.util.List;

/** A student account — can browse resources and book/cancel their own bookings. */
public class Student extends User {

    private final String studentNumber;

    public Student(String userId, String username, String hashedPassword, String fullName, String studentNumber) {
        super(userId, username, hashedPassword, fullName);
        this.studentNumber = studentNumber;
    }

    public String getStudentNumber() {
        return studentNumber;
    }

    @Override
    public String getRoleLabel() {
        return "Student";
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

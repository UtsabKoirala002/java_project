package com.campus.booking.model;

public class StudyRoom extends Resource {
    private static final long serialVersionUID = 1L;

    public StudyRoom(String resourceId, String location, int capacity, Status status) {
        super(resourceId, "Study Room", location, capacity, status);
    }

    @Override
    public int getMaxDurationHours() {
        return 4;
    }
}

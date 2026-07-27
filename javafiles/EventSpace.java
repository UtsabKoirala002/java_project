package com.campus.booking.model;

public class EventSpace extends Resource {
    private static final long serialVersionUID = 1L;

    public EventSpace(String resourceId, String location, int capacity, Status status) {
        super(resourceId, "Event Space", location, capacity, status);
    }

    @Override
    public int getMaxDurationHours() {
        return 12;
    }
}

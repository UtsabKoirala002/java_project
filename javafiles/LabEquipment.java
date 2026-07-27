package com.campus.booking.model;

public class LabEquipment extends Resource {
    private static final long serialVersionUID = 1L;

    public LabEquipment(String resourceId, String location, int capacity, Status status) {
        super(resourceId, "Lab Equipment", location, capacity, status);
    }

    @Override
    public int getMaxDurationHours() {
        return 8;
    }
}

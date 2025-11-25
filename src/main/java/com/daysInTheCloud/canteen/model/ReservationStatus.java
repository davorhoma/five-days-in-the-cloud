package com.daysInTheCloud.canteen.model;

public enum ReservationStatus {
    ACTIVE("Active"),
    CANCELLED("Cancelled");

    private final String displayName;

    ReservationStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}

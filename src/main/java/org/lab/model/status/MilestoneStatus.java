package org.lab.model.status;

public enum MilestoneStatus {
    OPEN("Open"),
    ACTIVE("Active"),
    CLOSED("Closed");

    private final String displayName;

    MilestoneStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}

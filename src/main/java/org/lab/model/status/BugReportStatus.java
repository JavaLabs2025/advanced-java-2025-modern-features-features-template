package org.lab.model.status;

public enum BugReportStatus {
    NEW("New"),
    FIXED("Fixed"),
    TESTED("Tested"),
    CLOSED("Closed");

    private final String displayName;

    BugReportStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean canTransitionTo(BugReportStatus target) {
        return switch (this) {
            case NEW -> target == FIXED;
            case FIXED -> target == TESTED || target == NEW;
            case TESTED -> target == CLOSED || target == NEW;
            case CLOSED -> false;
        };
    }
}

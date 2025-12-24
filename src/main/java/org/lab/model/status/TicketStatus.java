package org.lab.model.status;

public enum TicketStatus {
    NEW("New"),
    ACCEPTED("Accepted"),
    IN_PROGRESS("In Progress"),
    DONE("Done");

    private final String displayName;

    TicketStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean canTransitionTo(TicketStatus target) {
        return switch (this) {
            case NEW -> target == ACCEPTED;
            case ACCEPTED -> target == IN_PROGRESS || target == NEW;
            case IN_PROGRESS -> target == DONE || target == ACCEPTED;
            case DONE -> false;
        };
    }
}

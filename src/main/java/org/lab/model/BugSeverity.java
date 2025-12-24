package org.lab.model;

public enum BugSeverity {
    CRITICAL("Critical", 1),
    MAJOR("Major", 2),
    MINOR("Minor", 3),
    TRIVIAL("Trivial", 4);

    private final String displayName;
    private final int priority;

    BugSeverity(String displayName, int priority) {
        this.displayName = displayName;
        this.priority = priority;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getPriority() {
        return priority;
    }
}

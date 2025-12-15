package org.lab.model;

import java.util.UUID;

public record BugReport(
        UUID id,
        String name,
        String description,
        Project project,
        Status status
) {
    public enum Status {
        NEW, FIXED, TESTED, CLOSED
    }
}

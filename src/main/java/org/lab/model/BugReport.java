package org.lab.model;

import org.lab.model.status.BugReportStatus;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

public record BugReport(
        UUID id,
        UUID projectId,
        String title,
        String description,
        BugReportStatus status,
        UUID reportedBy,
        UUID assignedTo,
        LocalDateTime createdAt,
        BugSeverity severity
) implements Entity {
    public static final String ENTITY_NAME = "BugReport";

    @Override
    public String entityName() {
        return ENTITY_NAME;
    }

    public BugReport {
        Objects.requireNonNull(title, "title must not be null");
        Objects.requireNonNull(projectId, "projectId must not be null");
        Objects.requireNonNull(reportedBy, "reportedBy must not be null");
    }

    public static BugReport of(
            UUID projectId,
            String title,
            String description,
            UUID reportedBy,
            BugSeverity severity
    ) {
        return new BugReport(
                UUID.randomUUID(),
                projectId,
                title,
                description,
                BugReportStatus.NEW,
                reportedBy,
                null,
                LocalDateTime.now(),
                severity
        );
    }

    public BugReport withStatus(BugReportStatus newStatus) {
        return new BugReport(
                id,
                projectId,
                title,
                description,
                newStatus,
                reportedBy,
                assignedTo,
                createdAt,
                severity
        );
    }

    public BugReport withAssignedDeveloper(UUID developerId) {
        return new BugReport(
                id,
                projectId,
                title,
                description,
                status,
                reportedBy,
                developerId,
                createdAt,
                severity
        );
    }

    public boolean isClosed() {
        return status == BugReportStatus.CLOSED;
    }

    public String getPriorityDescription() {
        return switch (severity) {
            case CRITICAL -> "Requires immediate fix";
            case MAJOR -> "Must fix in current sprint";
            case MINOR -> "Can be postponed to next sprint";
            case TRIVIAL -> "Low priority";
        };
    }
}

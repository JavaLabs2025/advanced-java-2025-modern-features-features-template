package org.lab.model;

import org.lab.model.status.MilestoneStatus;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

public record Milestone(
    UUID id,
    UUID projectId,
    String name,
    String description,
    LocalDate startDate,
    LocalDate endDate,
    MilestoneStatus status
) implements Entity {
    public static final String ENTITY_NAME = "Milestone";

    @Override
    public String entityName() {
        return ENTITY_NAME;
    }

    public Milestone {
        Objects.requireNonNull(name, "name must not be null");
        Objects.requireNonNull(projectId, "projectId must not be null");
        if (startDate != null && endDate != null && startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("startDate must not be after endDate");
        }
    }

    public static Milestone of(
            UUID projectId,
            String name,
            String description,
            LocalDate startDate,
            LocalDate endDate
    ) {
        return new Milestone(
            UUID.randomUUID(),
            projectId,
            name,
            description,
            startDate,
            endDate,
            MilestoneStatus.OPEN
        );
    }

    public Milestone withStatus(MilestoneStatus newStatus) {
        return new Milestone(id, projectId, name, description, startDate, endDate, newStatus);
    }

    public boolean isActiveOn(LocalDate date) {
        if (startDate == null || endDate == null) {
            return false;
        }
        return !date.isBefore(startDate) && !date.isAfter(endDate);
    }

    public boolean canBeClosed() {
        return status == MilestoneStatus.ACTIVE;
    }
}

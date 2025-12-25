package org.lab.model;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

import org.lab.model.status.TicketStatus;

public record Ticket(
        UUID id,
        UUID projectId,
        UUID milestoneId,
        String title,
        String description,
        TicketStatus status,
        Set<UUID> assignedDeveloperIds,
        LocalDateTime createdAt,
        UUID createdBy
) implements Entity {
    public static final String ENTITY_NAME = "Ticket";

    @Override
    public String entityName() {
        return ENTITY_NAME;
    }

    public Ticket {
        Objects.requireNonNull(title, "title must not be null");
        Objects.requireNonNull(projectId, "projectId must not be null");
        Objects.requireNonNull(milestoneId, "milestoneId must not be null");
        assignedDeveloperIds = assignedDeveloperIds == null
                ? Set.of()
                : Set.copyOf(assignedDeveloperIds);
    }

    public static Ticket of(
            UUID projectId,
            UUID milestoneId,
            String title,
            String description,
            UUID createdBy
    ) {
        return new Ticket(
                UUID.randomUUID(),
                projectId,
                milestoneId,
                title,
                description,
                TicketStatus.NEW,
                Set.of(),
                LocalDateTime.now(),
                createdBy
        );
    }

    public Ticket withStatus(TicketStatus newStatus) {
        return new Ticket(
                id,
                projectId,
                milestoneId,
                title,
                description,
                newStatus,
                assignedDeveloperIds,
                createdAt,
                createdBy
        );
    }

    public Ticket withAssignedDeveloper(UUID developerId) {
        Set<UUID> newAssignees = new HashSet<>(assignedDeveloperIds);
        newAssignees.add(developerId);
        return new Ticket(
                id,
                projectId,
                milestoneId,
                title,
                description,
                status,
                newAssignees,
                createdAt,
                createdBy
        );
    }

    public boolean isAssignedTo(UUID developerId) {
        return assignedDeveloperIds.contains(developerId);
    }

    public boolean isDone() {
        return status == TicketStatus.DONE;
    }
}

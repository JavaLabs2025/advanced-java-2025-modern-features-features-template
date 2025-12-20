package org.lab.domain.model.workitems;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import org.lab.domain.model.enums.MilestoneStatus;

public record Milestone(
        String id,
        String projectId,
        String name,
        LocalDate startDate,
        LocalDate endDate,
        MilestoneStatus status,
        List<String> ticketIds
) {
    public Milestone {
        Objects.requireNonNull(id, "ID cannot be null");
        Objects.requireNonNull(projectId, "Project ID cannot be null");
        Objects.requireNonNull(name, "Name cannot be null");

        ticketIds = ticketIds != null ? List.copyOf(ticketIds) : List.of();
    }

    public boolean isActive() {
        return MilestoneStatus.ACTIVE == status;
    }
}

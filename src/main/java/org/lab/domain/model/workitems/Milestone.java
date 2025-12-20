package org.lab.domain.model.workitems;

import java.time.LocalDate;
import java.util.List;
import org.lab.domain.model.enums.MilestoneStatus;

public record Milestone(
        String id,
        String name,
        LocalDate startDate,
        LocalDate endDate,
        MilestoneStatus status,
        List<String> ticketIds
) {
    public boolean isActive() {
        return MilestoneStatus.ACTIVE == status;
    }
}

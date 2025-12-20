package org.lab.domain.model.workitems;

import java.util.List;
import org.lab.domain.model.enums.TicketStatus;
import org.lab.domain.model.user.User;

public record Ticket(
        String id,
        String projectId,
        String milestoneId,
        String title,
        String description,
        TicketStatus status,
        List<User> assignees
) implements WorkItem {

    public static Ticket newTicket(String id, String projectId, String milestoneId, String title) {
        return new Ticket(id, projectId, milestoneId, title, "", TicketStatus.OPEN, List.of());
    }
}

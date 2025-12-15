package org.lab.model;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record Milestone(
        UUID id,
        String name,
        String description,
        Status status,
        LocalDateTime startDate,
        LocalDateTime endDate,
        List<Ticket> tickets
) {
    public enum Status {
        OPEN, ACTIVE, CLOSED
    }

    public Milestone close() {
        var allTicketsClosed = tickets.stream().allMatch(it -> it.status() == Ticket.Status.DONE);

        if (!allTicketsClosed) {
            throw new RuntimeException("Not all tickets are closed");
        }

        return new Milestone(id, name, description, Status.CLOSED, startDate, endDate, tickets);
    }
}

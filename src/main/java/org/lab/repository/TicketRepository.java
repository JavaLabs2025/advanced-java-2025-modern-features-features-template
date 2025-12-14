package org.lab.repository;

import org.lab.entities.Ticket;
import org.lab.enums.TicketStatus;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.stream.Collectors;

@Repository
public class TicketRepository extends InMemoryRepository<Ticket> {

    public List<Ticket> findByProjectId(Long projectId) {
        return storage.values().stream()
                .filter(ticket -> ticket.getProjectId().equals(projectId))
                .collect(Collectors.toList());
    }

    public List<Ticket> findByMilestoneId(Long milestoneId) {
        return storage.values().stream()
                .filter(ticket -> ticket.getMilestoneId().equals(milestoneId))
                .collect(Collectors.toList());
    }

    public List<Ticket> findByAssignedUserId(Long userId) {
        return storage.values().stream()
                .filter(ticket -> userId.equals(ticket.getAssignedUserId()))
                .collect(Collectors.toList());
    }

    public List<Ticket> findByStatusAndMilestoneId(TicketStatus status, Long milestoneId) {
        return storage.values().stream()
                .filter(ticket -> ticket.getMilestoneId().equals(milestoneId) &&
                        ticket.getStatus() == status)
                .collect(Collectors.toList());
    }
}

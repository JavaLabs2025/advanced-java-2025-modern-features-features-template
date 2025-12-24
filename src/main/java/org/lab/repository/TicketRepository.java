package org.lab.repository;

import org.lab.model.Ticket;
import org.lab.model.status.TicketStatus;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

public class TicketRepository extends InMemoryRepository<Ticket> {
    
    public List<Ticket> findByProjectId(UUID projectId) {
        return findBy(ticket -> ticket.projectId().equals(projectId));
    }
    
    public List<Ticket> findByMilestoneId(UUID milestoneId) {
        return findBy(ticket -> ticket.milestoneId().equals(milestoneId));
    }
    
    public List<Ticket> findByAssignedDeveloperId(UUID developerId) {
        return findBy(ticket -> ticket.isAssignedTo(developerId));
    }
    
    public List<Ticket> findByProjectIdAndStatus(UUID projectId, TicketStatus status) {
        return findBy(ticket -> 
            ticket.projectId().equals(projectId) && 
            ticket.status() == status);
    }
    
    public List<Ticket> findByMilestoneIdAndStatus(UUID milestoneId, TicketStatus status) {
        return findBy(ticket -> 
            ticket.milestoneId().equals(milestoneId) && 
            ticket.status() == status);
    }
    
    public boolean areAllTicketsDone(UUID milestoneId) {
        List<Ticket> tickets = findByMilestoneId(milestoneId);
        return !tickets.isEmpty() && tickets.stream().allMatch(Ticket::isDone);
    }
    
    public List<Ticket> findPendingByDeveloperId(UUID developerId) {
        return findBy(ticket -> 
            ticket.isAssignedTo(developerId) && !ticket.isDone());
    }
    
    public Map<TicketStatus, Long> countByStatusForProject(UUID projectId) {
        return findByProjectId(projectId).stream()
            .collect(Collectors.groupingBy(
                Ticket::status, 
                Collectors.counting()
            ));
    }
}

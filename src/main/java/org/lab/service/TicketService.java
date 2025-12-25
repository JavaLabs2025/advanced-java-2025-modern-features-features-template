package org.lab.service;

import org.lab.exception.ProjectManagementException.AccessDeniedException;
import org.lab.exception.ProjectManagementException.InvalidOperationException;
import org.lab.model.Milestone;
import org.lab.model.Ticket;
import org.lab.model.role.Developer;
import org.lab.model.role.Permission;
import org.lab.model.role.ProjectRole;
import org.lab.model.status.MilestoneStatus;
import org.lab.model.status.TicketStatus;
import org.lab.repository.MilestoneRepository;
import org.lab.repository.TicketRepository;

import java.util.List;
import java.util.UUID;

public class TicketService {
    private final TicketRepository ticketRepository;
    private final MilestoneRepository milestoneRepository;
    private final ProjectService projectService;

    public TicketService(
            TicketRepository ticketRepository,
            MilestoneRepository milestoneRepository,
            ProjectService projectService
    ) {
        this.ticketRepository = ticketRepository;
        this.milestoneRepository = milestoneRepository;
        this.projectService = projectService;
    }

    public Ticket createTicket(
            UUID projectId,
            UUID milestoneId,
            UUID userId,
            String title,
            String description
    ) {
        ProjectRole role = projectService.getRole(projectId, userId);
        role.require(Permission.CREATE_TICKETS);

        Milestone milestone = milestoneRepository.getById(milestoneId);

        if (!milestone.projectId().equals(projectId)) {
            throw new InvalidOperationException("Milestone does not belong to the specified project");
        }

        if (milestone.status() == MilestoneStatus.CLOSED) {
            throw new InvalidOperationException("Cannot create tickets in a closed milestone");
        }

        Ticket ticket = Ticket.of(projectId, milestoneId, title, description, userId);
        return ticketRepository.save(ticket);
    }

    public Ticket findById(UUID ticketId) {
        return ticketRepository.getById(ticketId);
    }

    public List<Ticket> findAssignedToUser(UUID userId) {
        return ticketRepository.findByAssigneeId(userId);
    }

    public List<Ticket> findPendingForUser(UUID userId) {
        return ticketRepository.findPendingByAssigneeId(userId);
    }

    public List<Ticket> findByProject(UUID projectId) {
        return ticketRepository.findByProjectId(projectId);
    }

    public List<Ticket> findByMilestone(UUID milestoneId) {
        return ticketRepository.findByMilestoneId(milestoneId);
    }

    public Ticket assignDeveloper(UUID ticketId, UUID assignerId, UUID developerId) {
        Ticket ticket = findById(ticketId);
        ProjectRole assignerRole = projectService.getRole(ticket.projectId(), assignerId);
        ProjectRole developerRole = projectService.getRole(ticket.projectId(), developerId);

        assignerRole.require(Permission.CREATE_TICKETS);

        if (!developerRole.hasPermission(Permission.EXECUTE_TICKETS)) {
            throw new InvalidOperationException("User cannot execute tickets");
        }

        Ticket updated = ticket.withAssignedDeveloper(developerId);
        return ticketRepository.save(updated);
    }

    public Ticket changeStatus(UUID ticketId, UUID userId, TicketStatus newStatus) {
        Ticket ticket = findById(ticketId);
        ProjectRole role = projectService.getRole(ticket.projectId(), userId);

        boolean canChange = switch (role) {
            case Developer _ -> ticket.isAssignedTo(userId)
                    && (newStatus == TicketStatus.ACCEPTED
                    || newStatus == TicketStatus.IN_PROGRESS
                    || newStatus == TicketStatus.DONE);
            default -> role.hasPermission(Permission.REVIEW_TICKETS);
        };

        if (!canChange) {
            throw new AccessDeniedException("Cannot change ticket status");
        }

        if (!ticket.status().canTransitionTo(newStatus)) {
            throw new InvalidOperationException(
                    "Invalid status transition: %s -> %s".formatted(
                            ticket.status().getDisplayName(), newStatus.getDisplayName()));
        }

        Ticket updated = ticket.withStatus(newStatus);
        return ticketRepository.save(updated);
    }

    public Ticket acceptTicket(UUID ticketId, UUID developerId) {
        Ticket ticket = findById(ticketId);

        if (!ticket.isAssignedTo(developerId)) {
            ticket = ticket.withAssignedDeveloper(developerId);
            ticketRepository.save(ticket);
        }

        return changeStatus(ticketId, developerId, TicketStatus.ACCEPTED);
    }

    public Ticket startProgress(UUID ticketId, UUID developerId) {
        return changeStatus(ticketId, developerId, TicketStatus.IN_PROGRESS);
    }

    public Ticket completeTicket(UUID ticketId, UUID developerId) {
        return changeStatus(ticketId, developerId, TicketStatus.DONE);
    }

    public TicketReviewResult reviewTicket(UUID ticketId, UUID reviewerId, boolean approved) {
        Ticket ticket = findById(ticketId);
        ProjectRole role = projectService.getRole(ticket.projectId(), reviewerId);

        role.require(Permission.REVIEW_TICKETS);

        if (ticket.status() != TicketStatus.DONE) {
            throw new InvalidOperationException("Can only review completed tickets");
        }

        if (approved) {
            return new TicketReviewResult(ticket, true, "Ticket approved");
        } else {
            Ticket reopened = ticket.withStatus(TicketStatus.IN_PROGRESS);
            ticketRepository.save(reopened);
            return new TicketReviewResult(reopened, false, "Ticket returned for rework");
        }
    }

    public record TicketReviewResult(Ticket ticket, boolean approved, String message) {
    }

    public TicketStats getProjectStats(UUID projectId) {
        var counts = ticketRepository.countByStatusForProject(projectId);
        return new TicketStats(
                counts.getOrDefault(TicketStatus.NEW, 0L),
                counts.getOrDefault(TicketStatus.ACCEPTED, 0L),
                counts.getOrDefault(TicketStatus.IN_PROGRESS, 0L),
                counts.getOrDefault(TicketStatus.DONE, 0L)
        );
    }

    public record TicketStats(
            long newCount,
            long acceptedCount,
            long inProgressCount,
            long doneCount
    ) {
        public long total() {
            return newCount + acceptedCount + inProgressCount + doneCount;
        }

        public String summary() {
            return """
                    Ticket statistics:
                    - New: %d
                    - Accepted: %d
                    - In Progress: %d
                    - Done: %d
                    - Total: %d
                    """
                    .formatted(
                            newCount,
                            acceptedCount,
                            inProgressCount,
                            doneCount,
                            total()
                    );
        }
    }

}

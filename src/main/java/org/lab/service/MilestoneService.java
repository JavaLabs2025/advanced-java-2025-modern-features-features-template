package org.lab.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.lab.exception.ProjectManagementException.InvalidOperationException;
import org.lab.model.Milestone;
import org.lab.model.role.Permission;
import org.lab.model.role.ProjectRole;
import org.lab.model.status.MilestoneStatus;
import org.lab.model.status.TicketStatus;
import org.lab.repository.MilestoneRepository;
import org.lab.repository.TicketRepository;

public class MilestoneService {
    private final MilestoneRepository milestoneRepository;
    private final TicketRepository ticketRepository;
    private final ProjectService projectService;

    public MilestoneService(
            MilestoneRepository milestoneRepository,
            TicketRepository ticketRepository,
            ProjectService projectService
    ) {
        this.milestoneRepository = milestoneRepository;
        this.ticketRepository = ticketRepository;
        this.projectService = projectService;
    }

    public Milestone createMilestone(
            UUID projectId,
            UUID userId,
            String name,
            String description,
            LocalDate startDate,
            LocalDate endDate
    ) {
        ProjectRole role = projectService.getRole(projectId, userId);
        role.require(Permission.MANAGE_MILESTONES);

        Milestone milestone = Milestone.of(projectId, name, description, startDate, endDate);
        return milestoneRepository.save(milestone);
    }

    public Milestone getById(UUID milestoneId) {
        return milestoneRepository.getById(milestoneId);
    }

    public List<Milestone> findByProjectId(UUID projectId) {
        return milestoneRepository.findByProjectId(projectId);
    }

    public Optional<Milestone> findActiveMilestone(UUID projectId) {
        return milestoneRepository.findActiveByProjectId(projectId);
    }

    public Milestone changeStatus(UUID milestoneId, UUID userId, MilestoneStatus newStatus) {
        Milestone milestone = getById(milestoneId);
        ProjectRole role = projectService.getRole(milestone.projectId(), userId);
        role.require(Permission.MANAGE_MILESTONES);

        MilestoneStatus currentStatus = milestone.status();
        boolean validTransition = switch (currentStatus) {
            case OPEN -> newStatus == MilestoneStatus.ACTIVE;
            case ACTIVE -> newStatus == MilestoneStatus.CLOSED;
            case CLOSED -> false;
        };

        if (!validTransition) {
            throw new InvalidOperationException("Invalid status transition: %s -> %s".formatted(
                    currentStatus.getDisplayName(),
                    newStatus.getDisplayName()
            ));
        }

        if (newStatus == MilestoneStatus.CLOSED) {
            if (!ticketRepository.areAllTicketsDone(milestoneId)) {
                throw new InvalidOperationException("Cannot close milestone: not all tickets are done");
            }
        }

        if (newStatus == MilestoneStatus.ACTIVE) {
            if (milestoneRepository.hasActiveMilestone(milestone.projectId())) {
                throw new InvalidOperationException("Project already has an active milestone");
            }
        }

        Milestone updated = milestone.withStatus(newStatus);
        return milestoneRepository.save(updated);
    }

    public Milestone activate(UUID milestoneId, UUID userId) {
        return changeStatus(milestoneId, userId, MilestoneStatus.ACTIVE);
    }

    public Milestone close(UUID milestoneId, UUID userId) {
        return changeStatus(milestoneId, userId, MilestoneStatus.CLOSED);
    }

    public MilestoneStats getStats(UUID milestoneId) {
        Milestone milestone = getById(milestoneId);
        var statusCounts = ticketRepository.countByStatusForProject(milestone.projectId());

        long total = statusCounts.values().stream().mapToLong(Long::longValue).sum();
        long done = statusCounts.getOrDefault(TicketStatus.DONE, 0L);

        return new MilestoneStats(milestone, total, done);
    }

    public record MilestoneStats(Milestone milestone, long totalTickets, long doneTickets) {
        public double completionPercentage() {
            return totalTickets == 0 ? 0 : (double) doneTickets / totalTickets * 100;
        }

        public String summary() {
            return """
                    Milestone: %s
                    Status: %s
                    Progress: %d/%d (%.1f%%)
                    """
                    .formatted(
                            milestone.name(),
                            milestone.status().getDisplayName(),
                            doneTickets,
                            totalTickets,
                            completionPercentage()
                    );
        }
    }

}

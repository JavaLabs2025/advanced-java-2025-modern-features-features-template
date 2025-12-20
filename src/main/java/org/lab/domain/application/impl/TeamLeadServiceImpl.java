package org.lab.domain.application.impl;

import java.time.Duration;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.StructuredTaskScope;
import java.util.concurrent.StructuredTaskScope.Joiner;
import java.util.concurrent.StructuredTaskScope.Subtask;
import java.util.stream.Stream;
import org.lab.domain.application.QualityGateService;
import org.lab.domain.application.TeamLeadService;
import org.lab.domain.model.enums.Role;
import org.lab.domain.model.enums.TicketStatus;
import org.lab.domain.model.user.User;
import org.lab.domain.model.workitems.BugReport;
import org.lab.domain.model.workitems.Milestone;
import org.lab.domain.model.workitems.Project;
import org.lab.domain.model.workitems.Ticket;
import org.lab.domain.model.workitems.WorkItem;
import org.lab.domain.port.MilestoneRepositoryPort;
import org.lab.domain.port.ProjectRepositoryPort;
import org.lab.domain.port.WorkItemRepositoryPort;

public class TeamLeadServiceImpl implements TeamLeadService {

    private final ProjectRepositoryPort projectRepo;
    private final MilestoneRepositoryPort milestoneRepo;
    private final WorkItemRepositoryPort workItemRepo;
    private final QualityGateService qualityGateService;

    public TeamLeadServiceImpl(
            ProjectRepositoryPort projectRepo,
            MilestoneRepositoryPort milestoneRepo,
            WorkItemRepositoryPort workItemRepo,
            QualityGateService qualityGateService
    ) {
        this.projectRepo = projectRepo;
        this.milestoneRepo = milestoneRepo;
        this.workItemRepo = workItemRepo;
        this.qualityGateService = qualityGateService;
    }

    @Override
    @SuppressWarnings("preview")
    public Ticket createTicket(User lead, String projectId, String title, String milestoneId) {
        getProjectIfTeamLead(lead, projectId);

        var ticket = Ticket.newTicket(
                UUID.randomUUID().toString(),
                projectId,
                milestoneId,
                title
        );

        var milestone = milestoneRepo.findById(milestoneId)
                .orElseThrow(() -> new IllegalArgumentException("Milestone not found"));

        if (!milestone.projectId().equals(projectId)) {
            throw new IllegalArgumentException("Milestone belongs to another project");
        }

        var newTicketIds = Stream.concat(
                milestone.ticketIds().stream(),
                Stream.of(ticket.id())
        ).distinct().toList();

        var updatedMilestone = new Milestone(
                milestone.id(),
                milestone.projectId(),
                milestone.name(),
                milestone.startDate(),
                milestone.endDate(),
                milestone.status(),
                newTicketIds
        );

        try (var scope = StructuredTaskScope.open(
                Joiner.allSuccessfulOrThrow(),
                config -> config.withTimeout(Duration.ofSeconds(5))
        )) {
            Subtask<WorkItem> ticketSaveTask = scope.fork(() -> workItemRepo.save(ticket));
            scope.fork(() -> milestoneRepo.save(updatedMilestone));

            scope.join();
            return (Ticket) ticketSaveTask.get();
        } catch (Exception e) {
            // имаджинируем компенсирующие транзакции
            throw new RuntimeException("Failed to create ticket transactionally: " + e.getMessage(), e);
        }
    }

    @Override
    public Ticket assignTicket(User lead, String ticketId, User developer) {
        Ticket ticket = findTicket(ticketId);
        Project project = getProjectIfTeamLead(lead, ticket.projectId());

        boolean canBeAssigned = project.getMember(developer)
                .map(m -> Role.DEVELOPER == m.role() || m.isTeamLead())
                .orElse(false);

        if (!canBeAssigned) {
            throw new IllegalArgumentException("User is not a Developer or TeamLead in this project");
        }

        List<User> newAssignees = Stream.concat(
                ticket.assignees().stream(),
                Stream.of(developer)
        ).distinct().toList();

        var updatedTicket = new Ticket(
                ticket.id(),
                ticket.projectId(),
                ticket.milestoneId(),
                ticket.title(),
                ticket.description(),
                TicketStatus.ACCEPTED,
                newAssignees
        );

        return (Ticket) workItemRepo.save(updatedTicket);
    }

    @Override
    public Ticket verifyTicket(User lead, String ticketId, boolean approved) {
        Ticket ticket = findTicket(ticketId);
        getProjectIfTeamLead(lead, ticket.projectId());

        if (approved && ticket.status() == TicketStatus.DONE) {
            var compliance = qualityGateService.checkTicketReadyToClose(ticketId);
            if (!compliance.passed()) {
                throw new IllegalStateException("Quality Gates Failed: " + compliance.message());
            }
        }

        TicketStatus nextStatus = switch (ticket.status()) {
            case DONE -> approved ? TicketStatus.DONE : TicketStatus.IN_PROGRESS;
            case NEW, ACCEPTED, IN_PROGRESS ->
                    throw new IllegalStateException("Ticket is not in DONE state, cannot verify.");
            case CLOSED -> throw new IllegalStateException("Ticket is already CLOSED.");
        };

        var updatedTicket = new Ticket(
                ticket.id(),
                ticket.projectId(),
                ticket.milestoneId(),
                ticket.title(),
                ticket.description(),
                nextStatus,
                ticket.assignees()
        );

        return (Ticket) workItemRepo.save(updatedTicket);
    }

    @Override
    public Ticket startProgress(User lead, String ticketId) {
        Ticket ticket = findTicket(ticketId);
        getProjectIfTeamLead(lead, ticket.projectId());

        if (!ticket.assignees().contains(lead)) {
            throw new IllegalStateException("You must assign yourself to this ticket before starting work.");
        }

        TicketStatus nextStatus = switch (ticket.status()) {
            case NEW, ACCEPTED -> TicketStatus.IN_PROGRESS;
            case IN_PROGRESS -> throw new IllegalStateException("Ticket is already in progress.");
            case DONE, CLOSED -> throw new IllegalStateException("Cannot work on finished ticket.");
        };

        var updated = new Ticket(
                ticket.id(),
                ticket.projectId(),
                ticket.milestoneId(),
                ticket.title(),
                ticket.description(),
                nextStatus,
                ticket.assignees()
        );

        return (Ticket) workItemRepo.save(updated);
    }

    @Override
    public Ticket resolveTicket(User lead, String ticketId) {
        Ticket ticket = findTicket(ticketId);
        getProjectIfTeamLead(lead, ticket.projectId());

        if (!ticket.assignees().contains(lead)) {
            throw new IllegalStateException("You are not an assignee of this ticket.");
        }

        TicketStatus nextStatus = switch (ticket.status()) {
            case IN_PROGRESS -> TicketStatus.DONE;
            case NEW, ACCEPTED -> throw new IllegalStateException("Ticket hasn't been started yet.");
            case DONE -> throw new IllegalStateException("Ticket is already marked as DONE.");
            case CLOSED -> throw new IllegalStateException("Ticket is closed.");
        };

        var updated = new Ticket(
                ticket.id(),
                ticket.projectId(),
                ticket.milestoneId(),
                ticket.title(),
                ticket.description(),
                nextStatus,
                ticket.assignees()
        );

        return (Ticket) workItemRepo.save(updated);
    }

    private Project getProjectIfTeamLead(User user, String projectId) {
        Project project = projectRepo.findById(projectId)
                .orElseThrow(() -> new IllegalArgumentException("Project not found: " + projectId));

        var hasAccess = project.getTeamLead()
                .orElseThrow(() -> new SecurityException("Project has no Team Lead"))
                .id().equals(user.id());

        if (!hasAccess) {
            throw new SecurityException("User " + user.name() + " is not a Team Lead for project " + project.name());
        }

        return project;
    }

    private Ticket findTicket(String ticketId) {
        return workItemRepo.findById(ticketId)
                .map(w -> switch (w) {
                    case Ticket t -> t;
                    case BugReport _ ->
                            throw new IllegalArgumentException("ID " + ticketId + " refers to a Bug, not a Ticket");
                })
                .orElseThrow(() -> new IllegalArgumentException("Ticket not found: " + ticketId));
    }
}

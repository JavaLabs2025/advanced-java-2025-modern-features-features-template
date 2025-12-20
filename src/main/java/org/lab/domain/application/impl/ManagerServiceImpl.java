package org.lab.domain.application.impl;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.StructuredTaskScope;
import java.util.concurrent.StructuredTaskScope.Joiner;
import java.util.concurrent.StructuredTaskScope.Subtask;
import java.util.stream.Stream;
import org.lab.domain.application.ManagerService;
import org.lab.domain.application.QualityGateService;
import org.lab.domain.model.enums.MilestoneStatus;
import org.lab.domain.model.enums.Role;
import org.lab.domain.model.enums.TicketStatus;
import org.lab.domain.model.user.ProjectMember;
import org.lab.domain.model.user.User;
import org.lab.domain.model.workitems.BugReport;
import org.lab.domain.model.workitems.Milestone;
import org.lab.domain.model.workitems.Project;
import org.lab.domain.model.workitems.Ticket;
import org.lab.domain.model.workitems.WorkItem;
import org.lab.domain.port.MilestoneRepositoryPort;
import org.lab.domain.port.ProjectRepositoryPort;
import org.lab.domain.port.WorkItemRepositoryPort;

public class ManagerServiceImpl implements ManagerService {

    private final ProjectRepositoryPort projectRepo;
    private final MilestoneRepositoryPort milestoneRepo;
    private final WorkItemRepositoryPort workItemRepo;
    private final QualityGateService qualityGateService;

    public ManagerServiceImpl(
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
    public Project assignTeamLead(User manager, String projectId, User newTeamLead) {
        var currentProject = getProjectIfManager(manager, projectId);

        var newProject = new Project(
                currentProject.id(),
                currentProject.name(),
                currentProject.manager(),
                newTeamLead,
                currentProject.developers(),
                currentProject.testers()
        );

        return projectRepo.save(newProject);
    }

    @Override
    public Project addDeveloper(User manager, String projectId, User newDeveloper) {
        var currentProject = getProjectIfManager(manager, projectId);

        List<User> newDevList = Stream.concat(
                currentProject.developers().stream(),
                Stream.of(newDeveloper)
        ).distinct().toList();

        var newProject = new Project(
                currentProject.id(),
                currentProject.name(),
                currentProject.manager(),
                currentProject.teamLead(),
                newDevList,
                currentProject.testers()
        );

        return projectRepo.save(newProject);
    }

    @Override
    public Project addTester(User manager, String projectId, User newTester) {
        var currentProject = getProjectIfManager(manager, projectId);

        List<User> newTesterList = Stream.concat(
                currentProject.testers().stream(),
                Stream.of(newTester)
        ).distinct().toList();

        var newProject = new Project(
                currentProject.id(),
                currentProject.name(),
                currentProject.manager(),
                currentProject.teamLead(),
                currentProject.developers(),
                newTesterList
        );

        return projectRepo.save(newProject);
    }

    @Override
    public Milestone createMilestone(User manager, String projectId, String name) {
        getProjectIfManager(manager, projectId);

        var milestone = new Milestone(
                UUID.randomUUID().toString(),
                projectId,
                name,
                LocalDate.now(),
                LocalDate.now().plusWeeks(2),
                MilestoneStatus.OPEN,
                List.of()
        );

        return milestoneRepo.save(milestone);
    }

    @Override
    public Milestone updateMilestoneStatus(User manager, String milestoneId, MilestoneStatus newStatus) {
        var milestone = milestoneRepo.findById(milestoneId)
                .orElseThrow(() -> new IllegalArgumentException("Milestone not found"));

        getProjectIfManager(manager, milestone.projectId());

        if (newStatus == MilestoneStatus.ACTIVE) {
            boolean hasActive = milestoneRepo.findAllByProjectId(milestone.projectId()).stream()
                    .anyMatch(m -> !m.id().equals(milestoneId) && m.isActive());

            if (hasActive) {
                throw new IllegalStateException("Project already has an ACTIVE milestone. Close it first.");
            }
        }

        var updated = new Milestone(
                milestone.id(),
                milestone.projectId(),
                milestone.name(),
                milestone.startDate(),
                milestone.endDate(),
                newStatus,
                milestone.ticketIds()
        );
        return milestoneRepo.save(updated);
    }

    @Override
    @SuppressWarnings("preview")
    public Ticket createTicket(User manager, String projectId, String title, String milestoneId) {
        getProjectIfManager(manager, projectId);

        var ticket = Ticket.newTicket(
                UUID.randomUUID().toString(),
                projectId,
                milestoneId,
                title
        );

        var milestone = milestoneRepo.findById(milestoneId).orElseThrow(
                () -> new IllegalArgumentException("Milestone not found")
        );

        if (!milestone.projectId().equals(projectId)) {
            throw new IllegalArgumentException("Milestone belongs to different project");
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
    public Ticket assignTicket(User manager, String ticketId, User developer) {
        Ticket ticket = findTicket(ticketId);
        Project project = getProjectIfManager(manager, ticket.projectId());

        boolean isDev = project.getMember(developer)
                .map(m -> Role.DEVELOPER == m.role())
                .orElse(false);

        if (!isDev) {
            throw new IllegalArgumentException("User " + developer.name() + " is not a Developer on project " + project.name());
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
    public Ticket verifyTicket(User manager, String ticketId, boolean approved) {
        Ticket ticket = findTicket(ticketId);
        getProjectIfManager(manager, ticket.projectId());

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

    private Project getProjectIfManager(User user, String projectId) {
        Project project = projectRepo.findById(projectId)
                .orElseThrow(() -> new IllegalArgumentException("Project not found: " + projectId));

        project.getMember(user)
                .filter(ProjectMember::isManager)
                .orElseThrow(() -> new SecurityException("User " + user.name() + " is not a Manager of this project"));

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

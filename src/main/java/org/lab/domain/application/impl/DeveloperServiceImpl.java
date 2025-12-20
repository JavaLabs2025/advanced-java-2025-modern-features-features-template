package org.lab.domain.application.impl;

import java.util.UUID;
import org.lab.domain.application.DeveloperService;
import org.lab.domain.model.enums.BugStatus;
import org.lab.domain.model.enums.TicketStatus;
import org.lab.domain.model.user.User;
import org.lab.domain.model.workitems.BugReport;
import org.lab.domain.model.workitems.Project;
import org.lab.domain.model.workitems.Ticket;
import org.lab.domain.port.ProjectRepositoryPort;
import org.lab.domain.port.WorkItemRepositoryPort;

public class DeveloperServiceImpl implements DeveloperService {

    private final ProjectRepositoryPort projectRepo;
    private final WorkItemRepositoryPort workItemRepo;
    private final FindingUtilsService findingUtils;

    public DeveloperServiceImpl(
            ProjectRepositoryPort projectRepo,
            WorkItemRepositoryPort workItemRepo,
            FindingUtilsService findingUtils
    ) {
        this.projectRepo = projectRepo;
        this.workItemRepo = workItemRepo;
        this.findingUtils = findingUtils;
    }

    private Project getProjectIfDeveloper(User user, String projectId) {
        Project project = projectRepo.findById(projectId)
                .orElseThrow(() -> new IllegalArgumentException("Project not found"));

        boolean hasAccess = project.getMember(user)
                .map(m -> m.isDeveloper() || m.isTeamLead())
                .orElse(false);

        if (!hasAccess) {
            throw new SecurityException("User " + user.name() + " is not a Developer on this project");
        }

        return project;
    }

    @Override
    public Ticket startProgress(User developer, String ticketId) {
        Ticket ticket = findingUtils.findTicket(ticketId);
        getProjectIfDeveloper(developer, ticket.projectId());

        if (!ticket.assignees().contains(developer)) {
            throw new IllegalStateException("You are not assigned to this ticket.");
        }

        // State Machine
        TicketStatus nextStatus = switch (ticket.status()) {
            case NEW, ACCEPTED -> TicketStatus.IN_PROGRESS;
            case IN_PROGRESS -> throw new IllegalStateException("Ticket is already in progress.");
            case DONE -> throw new IllegalStateException("Ticket is already DONE.");
            case CLOSED -> throw new IllegalStateException("Ticket is CLOSED.");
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
    public Ticket resolveTicket(User developer, String ticketId) {
        Ticket ticket = findingUtils.findTicket(ticketId);
        getProjectIfDeveloper(developer, ticket.projectId());

        if (!ticket.assignees().contains(developer)) {
            throw new IllegalStateException("You are not assigned to this ticket.");
        }

        TicketStatus nextStatus = switch (ticket.status()) {
            case IN_PROGRESS -> TicketStatus.DONE;
            case NEW, ACCEPTED -> throw new IllegalStateException("Ticket must be started before finishing.");
            case DONE, CLOSED -> throw new IllegalStateException("Ticket is already finished.");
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
    public BugReport reportBug(User developer, String projectId, String title, String description) {
        getProjectIfDeveloper(developer, projectId);

        var bug = BugReport.createNew(
                UUID.randomUUID().toString(),
                projectId,
                title,
                developer
        );

        var fullBug = new BugReport(
                bug.id(),
                bug.projectId(),
                bug.title(),
                description,
                bug.status(),
                bug.reporter()
        );

        return (BugReport) workItemRepo.save(fullBug);
    }

    @Override
    public BugReport fixBug(User developer, String bugId) {
        BugReport bug = findingUtils.findBug(bugId);
        getProjectIfDeveloper(developer, bug.projectId());

        BugStatus nextStatus = switch (bug.status()) {
            case NEW -> BugStatus.FIXED;
            case FIXED -> throw new IllegalStateException("Bug is already marked as FIXED.");
            case TESTED -> throw new IllegalStateException("Bug is already tested (wait for Close or Reopen).");
            case CLOSED -> throw new IllegalStateException("Bug is CLOSED.");
        };

        var fixedBug = new BugReport(
                bug.id(),
                bug.projectId(),
                bug.title(),
                bug.description(),
                nextStatus,
                bug.reporter()
        );

        return (BugReport) workItemRepo.save(fixedBug);
    }
}

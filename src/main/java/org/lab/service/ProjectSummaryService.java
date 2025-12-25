package org.lab.service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.StructuredTaskScope;
import java.util.stream.Collectors;

import org.lab.model.BugReport;
import org.lab.model.BugSeverity;
import org.lab.model.Milestone;
import org.lab.model.Project;
import org.lab.model.Ticket;
import org.lab.model.status.BugReportStatus;
import org.lab.model.status.TicketStatus;
import org.lab.repository.BugReportRepository;
import org.lab.repository.MilestoneRepository;
import org.lab.repository.TicketRepository;

public class ProjectSummaryService {
    private final ProjectService projectService;
    private final TicketRepository ticketRepository;
    private final BugReportRepository bugReportRepository;
    private final MilestoneRepository milestoneRepository;

    public ProjectSummaryService(
            ProjectService projectService,
            TicketRepository ticketRepository,
            BugReportRepository bugReportRepository,
            MilestoneRepository milestoneRepository
    ) {
        this.projectService = projectService;
        this.ticketRepository = ticketRepository;
        this.bugReportRepository = bugReportRepository;
        this.milestoneRepository = milestoneRepository;
    }

    public ProjectSummary getProjectSummary(UUID projectId) throws InterruptedException, ExecutionException {
        Project project = projectService.getById(projectId);

        try (var scope = new StructuredTaskScope.ShutdownOnFailure()) {
            var ticketsTask = scope.fork(() -> ticketRepository.findByProjectId(projectId));
            var bugsTask = scope.fork(() -> bugReportRepository.findByProjectId(projectId));
            var milestonesTask = scope.fork(() -> milestoneRepository.findByProjectId(projectId));
            var activeMilestoneTask = scope.fork(() -> milestoneRepository.findActiveByProjectId(projectId));

            scope.join();
            scope.throwIfFailed();

            List<Ticket> tickets = ticketsTask.get();
            List<BugReport> bugs = bugsTask.get();
            List<Milestone> milestones = milestonesTask.get();
            Optional<Milestone> activeMilestone = activeMilestoneTask.get();

            TicketSummary ticketSummary = buildTicketSummary(tickets);
            BugSummary bugSummary = buildBugSummary(bugs);

            return new ProjectSummary(
                    project,
                    milestones,
                    activeMilestone.orElse(null),
                    ticketSummary,
                    bugSummary
            );
        }
    }

    public List<ProjectSummary> getProjectsSummaries(List<UUID> projectIds)
            throws InterruptedException, ExecutionException {

        try (var scope = new StructuredTaskScope.ShutdownOnFailure()) {
            var tasks = projectIds.stream()
                    .map(id -> scope.fork(() -> getProjectSummary(id)))
                    .toList();

            scope.join();
            scope.throwIfFailed();

            return tasks.stream()
                    .map(StructuredTaskScope.Subtask::get)
                    .toList();
        }
    }

    public UserActivitySummary getUserActivitySummary(UUID userId) throws InterruptedException, ExecutionException {
        List<Project> userProjects = projectService.findProjectsByUser(userId);

        try (var scope = new StructuredTaskScope.ShutdownOnFailure()) {
            var assignedTicketsTask = scope.fork(() ->
                    ticketRepository.findByAssigneeId(userId));
            var assignedBugsTask = scope.fork(() ->
                    bugReportRepository.findByAssigneeId(userId));
            var reportedBugsTask = scope.fork(() ->
                    bugReportRepository.findByReporterId(userId));

            scope.join();
            scope.throwIfFailed();

            List<Ticket> assignedTickets = assignedTicketsTask.get();
            List<BugReport> assignedBugs = assignedBugsTask.get();
            List<BugReport> reportedBugs = reportedBugsTask.get();

            List<Ticket> pendingTickets = assignedTickets.stream()
                    .filter(t -> t.status() != TicketStatus.DONE)
                    .toList();

            List<BugReport> openBugs = assignedBugs.stream()
                    .filter(b -> !b.isClosed())
                    .toList();

            return new UserActivitySummary(
                    userProjects.size(),
                    assignedTickets.size(),
                    pendingTickets.size(),
                    assignedBugs.size(),
                    openBugs.size(),
                    reportedBugs.size(),
                    pendingTickets,
                    openBugs
            );
        }
    }

    private TicketSummary buildTicketSummary(List<Ticket> tickets) {
        Map<TicketStatus, Long> byStatus = tickets.stream()
                .collect(Collectors.groupingBy(
                        Ticket::status,
                        Collectors.counting()
                ));

        return new TicketSummary(
                tickets.size(),
                byStatus.getOrDefault(TicketStatus.NEW, 0L).intValue(),
                byStatus.getOrDefault(TicketStatus.ACCEPTED, 0L).intValue(),
                byStatus.getOrDefault(TicketStatus.IN_PROGRESS, 0L).intValue(),
                byStatus.getOrDefault(TicketStatus.DONE, 0L).intValue()
        );
    }

    private BugSummary buildBugSummary(List<BugReport> bugs) {
        Map<BugReportStatus, Long> byStatus = bugs.stream()
                .collect(Collectors.groupingBy(
                        BugReport::status,
                        Collectors.counting()
                ));

        long criticalCount = bugs.stream()
                .filter(b -> b.severity() == BugSeverity.CRITICAL)
                .filter(b -> !b.isClosed())
                .count();

        return new BugSummary(
                bugs.size(),
                byStatus.getOrDefault(BugReportStatus.NEW, 0L).intValue(),
                byStatus.getOrDefault(BugReportStatus.FIXED, 0L).intValue(),
                byStatus.getOrDefault(BugReportStatus.TESTED, 0L).intValue(),
                byStatus.getOrDefault(BugReportStatus.CLOSED, 0L).intValue(),
                (int) criticalCount
        );
    }

    public record ProjectSummary(
            Project project,
            List<Milestone> milestones,
            Milestone activeMilestone,
            TicketSummary ticketSummary,
            BugSummary bugSummary
    ) {
        public String generateReport() {
            String activeMilestoneInfo = activeMilestone != null
                    ? activeMilestone.name()
                    : "none";

            return """
                    ===============================================
                    Project Summary: %s
                    ===============================================
                    
                    Milestones: %d (active: %s)
                    
                    Tickets:
                    %s
                    
                    Bug Reports:
                    %s
                    
                    Members: %d
                    ===============================================
                    """
                    .formatted(
                            project.name(),
                            milestones.size(),
                            activeMilestoneInfo,
                            ticketSummary.format(),
                            bugSummary.format(),
                            project.getMemberCount()
                    );
        }
    }

    public record TicketSummary(
            int total,
            int newCount,
            int acceptedCount,
            int inProgressCount,
            int doneCount
    ) {
        public double completionRate() {
            return total == 0 ? 0 : (double) doneCount / total * 100;
        }

        public String format() {
            return """
                    Total: %d
                    - New: %d
                    - Accepted: %d
                    - In Progress: %d
                    - Done: %d (%.1f%%)"""
                    .formatted(
                            total,
                            newCount,
                            acceptedCount,
                            inProgressCount,
                            doneCount,
                            completionRate()
                    );
        }
    }

    public record BugSummary(
            int total,
            int newCount,
            int fixedCount,
            int testedCount,
            int closedCount,
            int criticalOpenCount
    ) {
        public int openCount() {
            return newCount + fixedCount + testedCount;
        }

        public String format() {
            String criticalWarning = criticalOpenCount > 0
                    ? STR." Critical open: \{criticalOpenCount}"
                    : "";

            return """
                    Total: %d (open: %d)%s
                    - New: %d
                    - Fixed: %d
                    - Tested: %d
                    - Closed: %d"""
                    .formatted(
                            total,
                            openCount(),
                            criticalWarning,
                            newCount,
                            fixedCount,
                            testedCount,
                            closedCount
                    );
        }
    }

    public record UserActivitySummary(
            int projectCount,
            int totalAssignedTickets,
            int pendingTickets,
            int totalAssignedBugs,
            int openBugs,
            int reportedBugs,
            List<Ticket> pendingTicketList,
            List<BugReport> openBugList
    ) {
        public String format() {
            return """
                    ===============================================
                    User Activity Summary
                    ===============================================
                    
                    Projects: %d
                    
                    Tickets:
                       - Total assigned: %d
                       - Pending: %d
                    
                    Bugs:
                       - Assigned to fix: %d
                       - Open: %d
                       - Reported: %d
                    ===============================================
                    """
                    .formatted(
                            projectCount,
                            totalAssignedTickets,
                            pendingTickets,
                            totalAssignedBugs,
                            openBugs,
                            reportedBugs
                    );
        }
    }
}

package org.lab.service;

import java.util.List;
import java.util.UUID;

import org.lab.exception.ProjectManagementException.AccessDeniedException;
import org.lab.exception.ProjectManagementException.InvalidOperationException;
import org.lab.model.BugReport;
import org.lab.model.BugSeverity;
import org.lab.model.role.Developer;
import org.lab.model.role.Permission;
import org.lab.model.role.ProjectRole;
import org.lab.model.status.BugReportStatus;
import org.lab.repository.BugReportRepository;

public class BugReportService {
    private final BugReportRepository bugReportRepository;
    private final ProjectService projectService;

    public BugReportService(
            BugReportRepository bugReportRepository,
            ProjectService projectService
    ) {
        this.bugReportRepository = bugReportRepository;
        this.projectService = projectService;
    }

    public BugReport createBugReport(
            UUID projectId,
            UUID reporterId,
            String title,
            String description,
            BugSeverity severity
    ) {
        ProjectRole role = projectService.getRole(projectId, reporterId);
        role.require(Permission.CREATE_BUG_REPORTS);

        BugReport report = BugReport.of(projectId, title, description, reporterId, severity);
        return bugReportRepository.save(report);
    }

    public BugReport getById(UUID bugReportId) {
        return bugReportRepository.getById(bugReportId);
    }

    public List<BugReport> findByProjectId(UUID projectId) {
        return bugReportRepository.findByProjectId(projectId);
    }

    public List<BugReport> findByProjectSortedByPriority(UUID projectId) {
        return bugReportRepository.findByProjectIdSortedByPriority(projectId);
    }

    public List<BugReport> findAssignedToUser(UUID userId) {
        return bugReportRepository.findOpenByAssigneeId(userId);
    }

    public List<BugReport> findReadyForTesting(UUID projectId) {
        return bugReportRepository.findReadyForTestingByProjectId(projectId);
    }

    public BugReport assignDeveloper(UUID bugReportId, UUID assignerId, UUID developerId) {
        BugReport report = getById(bugReportId);
        ProjectRole assignerRole = projectService.getRole(report.projectId(), assignerId);
        ProjectRole developerRole = projectService.getRole(report.projectId(), developerId);

        boolean canAssign = switch (assignerRole) {
            case Developer _ -> assignerId.equals(developerId);
            default -> assignerRole.hasPermission(Permission.REVIEW_TICKETS);
        };

        if (!canAssign) {
            throw new AccessDeniedException("Cannot assign developer to bug");
        }

        if (!developerRole.hasPermission(Permission.FIX_BUGS)) {
            throw new InvalidOperationException("User cannot fix bugs");
        }

        BugReport updated = report.withAssignedDeveloper(developerId);
        return bugReportRepository.save(updated);
    }

    public BugReport markAsFixed(UUID bugReportId, UUID developerId) {
        BugReport report = getById(bugReportId);
        ProjectRole role = projectService.getRole(report.projectId(), developerId);

        role.require(Permission.FIX_BUGS);

        if (report.assignedTo() == null || !report.assignedTo().equals(developerId)) {
            throw new AccessDeniedException("You are not assigned to fix this bug");
        }

        if (report.status() != BugReportStatus.NEW) {
            throw new InvalidOperationException("Can only fix bugs in 'New' status");
        }

        BugReport updated = report.withStatus(BugReportStatus.FIXED);
        return bugReportRepository.save(updated);
    }

    public BugReport verifyFix(UUID bugReportId, UUID testerId, boolean passed) {
        BugReport report = getById(bugReportId);
        ProjectRole role = projectService.getRole(report.projectId(), testerId);

        role.require(Permission.TEST_BUG_FIXES);

        if (report.status() != BugReportStatus.FIXED) {
            throw new InvalidOperationException("Can only verify fixed bugs");
        }

        BugReportStatus newStatus = passed ? BugReportStatus.TESTED : BugReportStatus.NEW;
        BugReport updated = report.withStatus(newStatus);
        return bugReportRepository.save(updated);
    }

    public BugReport close(UUID bugReportId, UUID userId) {
        BugReport report = getById(bugReportId);
        ProjectRole role = projectService.getRole(report.projectId(), userId);

        role.require(Permission.CLOSE_BUGS);

        if (report.status() != BugReportStatus.TESTED) {
            throw new InvalidOperationException("Can only close tested bugs");
        }

        BugReport updated = report.withStatus(BugReportStatus.CLOSED);
        return bugReportRepository.save(updated);
    }

    public BugReportStats getProjectStats(UUID projectId) {
        var counts = bugReportRepository.countByStatusForProject(projectId);
        return new BugReportStats(
                counts.getOrDefault(BugReportStatus.NEW, 0L),
                counts.getOrDefault(BugReportStatus.FIXED, 0L),
                counts.getOrDefault(BugReportStatus.TESTED, 0L),
                counts.getOrDefault(BugReportStatus.CLOSED, 0L)
        );
    }

    public record BugReportStats(
            long newCount,
            long fixedCount,
            long testedCount,
            long closedCount
    ) {
        public long total() {
            return newCount + fixedCount + testedCount + closedCount;
        }

        public long openCount() {
            return newCount + fixedCount + testedCount;
        }

        public String summary() {
            return """
                    Bug report statistics:
                    - New: %d
                    - Fixed: %d
                    - Tested: %d
                    - Closed: %d
                    - Total open: %d
                    """
                    .formatted(
                            newCount,
                            fixedCount,
                            testedCount,
                            closedCount,
                            openCount()
                    );
        }
    }

}

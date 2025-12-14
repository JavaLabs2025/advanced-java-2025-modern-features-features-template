package org.lab.service;

import lombok.RequiredArgsConstructor;
import org.lab.entities.BugReport;
import org.lab.entities.Project;
import org.lab.entities.User;
import org.lab.enums.BugStatus;
import org.lab.enums.SystemRole;
import org.lab.repository.BugReportRepository;
import org.lab.repository.ProjectRepository;
import org.lab.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BugReportService {

    private final BugReportRepository bugReportRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    public BugReport createBugReport(BugReport bugReport, Long reporterId) {
        User reporter = userRepository.findById(reporterId);
        Project project = projectRepository.findById(bugReport.getProjectId());

        if (reporter == null || project == null) {
            throw new IllegalArgumentException("Reporter or project not found");
        }

        if (!isUserInProject(reporter, project)) {
            throw new IllegalArgumentException("You must be part of the project to report bugs");
        }

        bugReport.setReportedById(reporterId);
        bugReport.setStatus(BugStatus.NEW);
        bugReport.setCreatedAt(LocalDateTime.now());
        bugReport.setUpdatedAt(LocalDateTime.now());

        BugReport savedBug = bugReportRepository.save(bugReport);

        project.getBugReportIds().add(savedBug.getId());
        projectRepository.save(project);

        return savedBug;
    }

    public BugReport assignBugReport(Long bugId, Long developerId, Long assignerId) {
        BugReport bugReport = bugReportRepository.findById(bugId);
        User assigner = userRepository.findById(assignerId);
        User developer = userRepository.findById(developerId);

        if (bugReport == null || assigner == null || developer == null) {
            throw new IllegalArgumentException("Bug report, assigner or developer not found");
        }

        Project project = projectRepository.findById(bugReport.getProjectId());

        if (!hasBugAssignmentRights(assigner, project)) {
            throw new IllegalArgumentException("You don't have permission to assign bug reports");
        }

        if (!project.getDeveloperIds().contains(developerId)) {
            throw new IllegalArgumentException("Developer is not part of this project");
        }

        bugReport.setAssignedToId(developerId);
        bugReport.setUpdatedAt(LocalDateTime.now());

        return bugReportRepository.save(bugReport);
    }

    public BugReport updateBugStatus(Long bugId, BugStatus newStatus, Long userId) {
        BugReport bugReport = bugReportRepository.findById(bugId);
        User user = userRepository.findById(userId);

        if (bugReport == null || user == null) {
            throw new IllegalArgumentException("Bug report or user not found");
        }

        Project project = projectRepository.findById(bugReport.getProjectId());

        validateBugStatusUpdatePermission(bugReport, user, project, newStatus);

        validateBugStatusTransition(bugReport.getStatus(), newStatus, user.getSystemRole());

        bugReport.setStatus(newStatus);
        bugReport.setUpdatedAt(LocalDateTime.now());

        return bugReportRepository.save(bugReport);
    }

    public List<BugReport> getMyBugReports(Long userId) {
        return bugReportRepository.findByAssignedToId(userId);
    }

    public List<BugReport> getProjectBugReports(Long projectId) {
        return bugReportRepository.findByProjectId(projectId);
    }

    public BugReport getBugReportById(Long bugId) {
        return bugReportRepository.findById(bugId);
    }

    private boolean isUserInProject(User user, Project project) {
        return project.getManagerId().equals(user.getId()) ||
                (project.getTeamLeadId() != null && project.getTeamLeadId().equals(user.getId())) ||
                project.getDeveloperIds().contains(user.getId()) ||
                project.getTesterIds().contains(user.getId());
    }

    private boolean hasBugAssignmentRights(User user, Project project) {
        return user.getSystemRole() == SystemRole.MANAGER ||
                user.getSystemRole() == SystemRole.TEAM_LEAD ||
                (user.getSystemRole() == SystemRole.TESTER && project.getTesterIds().contains(user.getId()));
    }

    private void validateBugStatusUpdatePermission(BugReport bugReport, User user, Project project, BugStatus newStatus) {
        switch (user.getSystemRole()) {
            case DEVELOPER:
                if (!bugReport.getAssignedToId().equals(user.getId())) {
                    throw new IllegalArgumentException("You can only update your assigned bug reports");
                }
                if (newStatus != BugStatus.FIXED) {
                    throw new IllegalArgumentException("Developers can only mark bugs as FIXED");
                }
                break;

            case TESTER:
                if (newStatus == BugStatus.TESTED && bugReport.getStatus() != BugStatus.FIXED) {
                    throw new IllegalArgumentException("Only fixed bugs can be marked as tested");
                }
                if (newStatus == BugStatus.CLOSED && bugReport.getStatus() != BugStatus.TESTED) {
                    throw new IllegalArgumentException("Only tested bugs can be closed");
                }
                break;

            case MANAGER:
                if (!project.getManagerId().equals(user.getId())) {
                    throw new IllegalArgumentException("You are not the manager of this project");
                }
                break;

            case TEAM_LEAD:
                if (project.getTeamLeadId() == null || !project.getTeamLeadId().equals(user.getId())) {
                    throw new IllegalArgumentException("You are not the team lead of this project");
                }
                break;
        }
    }

    private void validateBugStatusTransition(BugStatus current, BugStatus next, SystemRole userRole) {
        if (current == BugStatus.CLOSED) {
            throw new IllegalStateException("Cannot modify closed bug report");
        }

        switch (next) {
            case FIXED:
                if (current != BugStatus.NEW) {
                    throw new IllegalStateException("Can only fix NEW bugs");
                }
                break;
            case TESTED:
                if (current != BugStatus.FIXED) {
                    throw new IllegalStateException("Can only test FIXED bugs");
                }
                break;
            case CLOSED:
                if (current != BugStatus.TESTED) {
                    throw new IllegalStateException("Can only close TESTED bugs");
                }
                break;
        }
    }
}

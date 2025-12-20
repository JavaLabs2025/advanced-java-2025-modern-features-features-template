package org.lab.domain.application.impl;

import java.util.List;
import java.util.UUID;
import org.lab.domain.application.TesterService;
import org.lab.domain.model.enums.BugStatus;
import org.lab.domain.model.user.ProjectMember;
import org.lab.domain.model.user.User;
import org.lab.domain.model.workitems.BugReport;
import org.lab.domain.model.workitems.Project;
import org.lab.domain.port.ProjectRepositoryPort;
import org.lab.domain.port.WorkItemRepositoryPort;

public class TesterServiceImpl implements TesterService {

    private final ProjectRepositoryPort projectRepo;
    private final WorkItemRepositoryPort workItemRepo;
    private final FindingUtilsService findingUtils;

    public TesterServiceImpl(
            ProjectRepositoryPort projectRepo,
            WorkItemRepositoryPort workItemRepo,
            FindingUtilsService findingUtils
    ) {
        this.projectRepo = projectRepo;
        this.workItemRepo = workItemRepo;
        this.findingUtils = findingUtils;
    }

    private Project getProjectIfTester(User user, String projectId) {
        Project project = projectRepo.findById(projectId)
                .orElseThrow(() -> new IllegalArgumentException("Project not found"));

        boolean isTester = project.getMember(user)
                .map(ProjectMember::isTester)
                .orElse(false);

        if (!isTester) {
            throw new SecurityException("User " + user.name() + " is not a Tester on project " + project.name());
        }
        return project;
    }

    @Override
    public BugReport createBug(User tester, String projectId, String title, String description) {
        getProjectIfTester(tester, projectId);

        var bug = BugReport.createNew(
                UUID.randomUUID().toString(),
                projectId,
                title,
                tester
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
    public BugReport verifyBugFix(User tester, String bugId, boolean approved) {
        BugReport bug = findingUtils.findBug(bugId);
        getProjectIfTester(tester, bug.projectId());

        BugStatus nextStatus = switch (bug.status()) {
            case FIXED -> approved ? BugStatus.TESTED : BugStatus.NEW;

            case NEW -> throw new IllegalStateException("Bug is mostly NEW, developer hasn't fixed it yet.");
            case TESTED -> throw new IllegalStateException("Bug is already verified.");
            case CLOSED -> throw new IllegalStateException("Bug is already closed.");
        };

        var verifiedBug = new BugReport(
                bug.id(),
                bug.projectId(),
                bug.title(),
                bug.description(),
                nextStatus,
                bug.reporter()
        );

        return (BugReport) workItemRepo.save(verifiedBug);
    }

    @Override
    public List<BugReport> getBugsReadyForVerification(User tester, String projectId) {
        getProjectIfTester(tester, projectId);

        return workItemRepo.findActiveBugsByProject(projectId).stream()
                .filter(b -> b.status() == BugStatus.FIXED)
                .toList();
    }
}

package org.lab.repository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import org.lab.model.BugReport;
import org.lab.model.status.BugReportStatus;

public class BugReportRepository extends InMemoryRepository<BugReport> {

    @Override
    protected String getEntityName() {
        return BugReport.ENTITY_NAME;
    }

    public List<BugReport> findByProjectId(UUID projectId) {
        return findBy(report -> report.projectId().equals(projectId));
    }

    public List<BugReport> findByAssigneeId(UUID developerId) {
        return findBy(report ->
                report.assignedTo() != null
                && report.assignedTo().equals(developerId)
        );
    }

    public List<BugReport> findByReporterId(UUID userId) {
        return findBy(report -> report.reportedBy().equals(userId));
    }

    public List<BugReport> findByProjectIdAndStatus(UUID projectId, BugReportStatus status) {
        return findBy(report ->
                report.projectId().equals(projectId)
                && report.status() == status
        );
    }

    public List<BugReport> findOpenByAssigneeId(UUID developerId) {
        return findBy(report ->
                report.assignedTo() != null &&
                report.assignedTo().equals(developerId) &&
                !report.isClosed()
        );
    }

    public List<BugReport> findReadyForTestingByProjectId(UUID projectId) {
        return findByProjectIdAndStatus(projectId, BugReportStatus.FIXED);
    }

    public List<BugReport> findByProjectIdSortedByPriority(UUID projectId) {
        return findByProjectId(projectId).stream()
                .sorted(Comparator.comparingInt(report -> report.severity().getPriority()))
                .toList();
    }

    public Map<BugReportStatus, Long> countByStatusForProject(UUID projectId) {
        return findByProjectId(projectId).stream()
                .collect(Collectors.groupingBy(
                        BugReport::status,
                        Collectors.counting()
                ));
    }
}

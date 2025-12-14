package org.lab.repository;

import org.lab.entities.BugReport;
import org.lab.enums.BugStatus;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.stream.Collectors;

@Repository
public class BugReportRepository extends InMemoryRepository<BugReport> {

    public List<BugReport> findByProjectId(Long projectId) {
        return storage.values().stream()
                .filter(bug -> bug.getProjectId().equals(projectId))
                .collect(Collectors.toList());
    }

    public List<BugReport> findByAssignedToId(Long userId) {
        return storage.values().stream()
                .filter(bug -> userId.equals(bug.getAssignedToId()))
                .collect(Collectors.toList());
    }

    public List<BugReport> findByStatusAndProjectId(BugStatus status, Long projectId) {
        return storage.values().stream()
                .filter(bug -> bug.getProjectId().equals(projectId) &&
                        bug.getStatus() == status)
                .collect(Collectors.toList());
    }
}

package org.lab.repository;

import org.lab.entities.Project;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.stream.Collectors;

@Repository
public class ProjectRepository extends InMemoryRepository<Project> {

    public List<Project> findByUserId(Long userId) {
        return storage.values().stream()
                .filter(project -> project.getManagerId().equals(userId) ||
                        project.getTeamLeadId() != null && project.getTeamLeadId().equals(userId) ||
                        project.getDeveloperIds().contains(userId) ||
                        project.getTesterIds().contains(userId))
                .collect(Collectors.toList());
    }

    public List<Project> findByManagerId(Long managerId) {
        return storage.values().stream()
                .filter(project -> project.getManagerId().equals(managerId))
                .collect(Collectors.toList());
    }
}

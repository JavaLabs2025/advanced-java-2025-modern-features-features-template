package org.lab.repository;

import org.lab.model.Project;

import java.util.List;
import java.util.UUID;

public class ProjectRepository extends InMemoryRepository<Project> {
    
    public List<Project> findByMemberId(UUID userId) {
        return storage.values().stream()
            .filter(project -> project.isMember(userId))
            .toList();
    }
    
    public List<Project> findByManagerId(UUID managerId) {
        return findBy(project -> project.managerId().equals(managerId));
    }
    
    public List<Project> findByTeamLeadId(UUID teamLeadId) {
        return findBy(project -> 
            project.teamLeadId() != null && project.teamLeadId().equals(teamLeadId));
    }
    
    public List<Project> findByName(String name) {
        return findBy(project -> 
            project.name().toLowerCase().contains(name.toLowerCase()));
    }
}

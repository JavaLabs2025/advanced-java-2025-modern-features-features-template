package org.lab.repository;

import org.lab.model.Milestone;
import org.lab.model.status.MilestoneStatus;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class MilestoneRepository extends InMemoryRepository<Milestone> {
    
    public List<Milestone> findByProjectId(UUID projectId) {
        return findBy(milestone -> milestone.projectId().equals(projectId));
    }
    
    public Optional<Milestone> findActiveByProjectId(UUID projectId) {
        return storage.values().stream()
            .filter(milestone -> 
                milestone.projectId().equals(projectId) && 
                milestone.status() == MilestoneStatus.ACTIVE)
            .findFirst();
    }
    
    public List<Milestone> findByProjectIdAndStatus(UUID projectId, MilestoneStatus status) {
        return findBy(milestone -> 
            milestone.projectId().equals(projectId) && 
            milestone.status() == status);
    }
    
    public boolean hasActiveMilestone(UUID projectId) {
        return findActiveByProjectId(projectId).isPresent();
    }
}

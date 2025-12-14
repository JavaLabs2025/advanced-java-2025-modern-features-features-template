package org.lab.repository;

import org.lab.entities.MileStone;
import org.lab.enums.MilestoneStatus;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
public class MilestoneRepository extends InMemoryRepository<MileStone> {

    public List<MileStone> findByProjectId(Long projectId) {
        return storage.values().stream()
                .filter(milestone -> milestone.getProjectId().equals(projectId))
                .collect(Collectors.toList());
    }

    public Optional<MileStone> findActiveByProjectId(Long projectId) {
        return storage.values().stream()
                .filter(milestone -> milestone.getProjectId().equals(projectId) &&
                        milestone.getStatus() == MilestoneStatus.ACTIVE)
                .findFirst();
    }
}

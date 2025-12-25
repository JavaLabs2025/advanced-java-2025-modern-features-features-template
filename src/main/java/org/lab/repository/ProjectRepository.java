package org.lab.repository;

import org.lab.model.Project;

import java.util.List;
import java.util.UUID;

public class ProjectRepository extends InMemoryRepository<Project> {

    @Override
    protected String getEntityName() {
        return Project.ENTITY_NAME;
    }

    public List<Project> findByMemberId(UUID userId) {
        return storage.values().stream()
                .filter(project -> project.isMember(userId))
                .toList();
    }
}

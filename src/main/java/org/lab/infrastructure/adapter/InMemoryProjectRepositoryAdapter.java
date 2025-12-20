package org.lab.infrastructure.adapter;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.lab.domain.model.user.User;
import org.lab.domain.model.workitems.Project;
import org.lab.domain.port.ProjectRepositoryPort;

public class InMemoryProjectRepositoryAdapter implements ProjectRepositoryPort {
    private final Map<String, Project> storage = new ConcurrentHashMap<>();

    @Override
    public Project save(Project project) {
        storage.put(project.id(), project);
        return project;
    }

    @Override
    public Optional<Project> findById(String id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<Project> findAllByMember(User user) {
        return storage.values().stream()
                .filter(proj -> proj.getRoleFor(user).isPresent())
                .toList();
    }
}

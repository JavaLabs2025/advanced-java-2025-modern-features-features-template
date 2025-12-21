package org.lab.infrastructure.adapter;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.lab.domain.model.workitems.Milestone;
import org.lab.domain.port.MilestoneRepositoryPort;

public class InMemoryMilestoneRepositoryAdapter implements MilestoneRepositoryPort {
    private final Map<String, Milestone> storage = new ConcurrentHashMap<>();

    @Override
    public Milestone save(Milestone milestone) {
        storage.put(milestone.id(), milestone);
        return milestone;
    }

    @Override
    public Optional<Milestone> findById(String id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<Milestone> findAllByProjectId(String projectId) {
        return storage.values().stream()
                .filter(m -> m.projectId().equals(projectId))
                .toList();
    }
}

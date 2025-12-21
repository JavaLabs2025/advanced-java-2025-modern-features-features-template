package org.lab.domain.port;

import java.util.List;
import java.util.Optional;
import org.lab.domain.model.workitems.Milestone;

public interface MilestoneRepositoryPort {
    Milestone save(Milestone milestone);

    Optional<Milestone> findById(String id);

    List<Milestone> findAllByProjectId(String projectId);
}

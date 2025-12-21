package org.lab.domain.port;

import java.util.List;
import java.util.Optional;
import org.lab.domain.model.user.User;
import org.lab.domain.model.workitems.Project;

public interface ProjectRepositoryPort {
    Project save(Project project);
    Optional<Project> findById(String id);
    List<Project> findAllByMember(User user);
}

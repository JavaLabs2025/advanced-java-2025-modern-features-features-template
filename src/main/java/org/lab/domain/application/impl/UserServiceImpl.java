package org.lab.domain.application.impl;

import java.util.List;
import java.util.UUID;
import org.lab.domain.application.UserService;
import org.lab.domain.model.enums.Role;
import org.lab.domain.model.user.User;
import org.lab.domain.model.workitems.BugReport;
import org.lab.domain.model.workitems.Project;
import org.lab.domain.model.workitems.Ticket;
import org.lab.domain.port.ProjectRepositoryPort;
import org.lab.domain.port.UserRepositoryPort;
import org.lab.domain.port.WorkItemRepositoryPort;

public class UserServiceImpl implements UserService {

    private final UserRepositoryPort userRepository;
    private final ProjectRepositoryPort projectRepository;
    private final WorkItemRepositoryPort workItemRepository;


    public UserServiceImpl(
            UserRepositoryPort userRepository,
            ProjectRepositoryPort projectRepository,
            WorkItemRepositoryPort workItemRepository
    ) {
        this.userRepository = userRepository;
        this.projectRepository = projectRepository;
        this.workItemRepository = workItemRepository;
    }

    @Override
    public User registerUser(String name) {
        var user = new User(UUID.randomUUID().toString(), name);
        return userRepository.save(user);
    }

    @Override
    public Project createProject(User creator, String projectName) {
        var project = new Project(
                UUID.randomUUID().toString(),
                projectName,
                creator,
                null,
                List.of(),
                List.of()
        );
        return projectRepository.save(project);
    }

    @Override
    public List<Project> getMyProjects(User user) {
        return projectRepository.findAllByMember(user);
    }

    @Override
    public List<Ticket> getMyAssignments(User user) {
        return workItemRepository.findTicketsByAssignee(user);
    }

    @Override
    public List<BugReport> getBugsToFix(User user) {
        List<Project> projects = projectRepository.findAllByMember(user);

        return projects.stream()
                .filter(proj -> proj.getRoleFor(user)
                        .map(role -> role == Role.DEVELOPER || role == Role.TEAM_LEAD)
                        .orElse(false))
                .flatMap(proj -> workItemRepository.findActiveBugsByProject(proj.id()).stream())
                .toList();
    }
}

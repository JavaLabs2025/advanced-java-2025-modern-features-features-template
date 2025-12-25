package org.lab.service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BiFunction;

import org.lab.exception.ProjectManagementException.AccessDeniedException;
import org.lab.model.Project;
import org.lab.model.User;
import org.lab.model.role.Developer;
import org.lab.model.role.Manager;
import org.lab.model.role.Permission;
import org.lab.model.role.ProjectRole;
import org.lab.model.role.TeamLead;
import org.lab.model.role.Tester;
import org.lab.repository.ProjectRepository;

public class ProjectService {
    private final ProjectRepository projectRepository;
    private final UserService userService;

    public ProjectService(ProjectRepository projectRepository, UserService userService) {
        this.projectRepository = projectRepository;
        this.userService = userService;
    }

    public Project createProject(String name, String description, UUID creatorId) {
        validateUserExists(creatorId);
        Project project = Project.of(name, description, creatorId);
        return projectRepository.save(project);
    }

    public Project getById(UUID projectId) {
        return projectRepository.getById(projectId);
    }

    public Optional<Project> findById(UUID projectId) {
        return projectRepository.findById(projectId);
    }

    public List<Project> findProjectsByUser(UUID userId) {
        return projectRepository.findByMemberId(userId);
    }

    public Project assignTeamLead(UUID projectId, UUID managerId, UUID teamLeadId) {
        return addMember(
                projectId,
                managerId,
                teamLeadId,
                Project::withTeamLead
        );
    }

    public Project addDeveloper(UUID projectId, UUID managerId, UUID developerId) {
        return addMember(
                projectId,
                managerId,
                developerId,
                Project::withDeveloper
        );
    }

    public Project addTester(UUID projectId, UUID managerId, UUID testerId) {
        return addMember(
                projectId,
                managerId,
                testerId,
                Project::withTester
        );
    }

    private Project addMember(
            UUID projectId,
            UUID managerId,
            UUID memberId,
            BiFunction<Project, UUID, Project> withMember
    ) {
        Project project = getById(projectId);
        validateUserExists(memberId);

        ProjectRole role = getRole(project, managerId);
        role.require(Permission.MANAGE_USERS);

        if (project.isMember(memberId)) {
            return project;
        }

        Project updated = withMember.apply(project, memberId);
        return projectRepository.save(updated);
    }

    public ProjectRole getRole(Project project, UUID userId) {
        return project.getRoleFor(userId)
                .orElseThrow(() -> new AccessDeniedException("User is not a project member"));
    }

    public ProjectRole getRole(UUID projectId, UUID userId) {
        Project project = getById(projectId);
        return getRole(project, userId);
    }

    public boolean isMember(UUID projectId, UUID userId) {
        return projectRepository.findById(projectId)
                .map(project -> project.isMember(userId))
                .orElse(false);
    }

    public List<UserRoleInfo> getProjectTeam(UUID projectId) {
        Project project = getById(projectId);

        return project.getAllMemberIds().stream()
                .map(userId -> {
                    User user = userService.findById(userId).orElse(null);
                    ProjectRole role = project.getRoleFor(userId).orElse(null);
                    return new UserRoleInfo(user, role, getRoleDescription(project, role));
                })
                .filter(info -> info.user() != null && info.role() != null)
                .toList();
    }

    public record UserRoleInfo(User user, ProjectRole role, String description) {
    }

    private String getRoleDescription(Project project, ProjectRole projectRole) {
        if (projectRole == null) {
            return "Not a project member";
        }

        return switch (projectRole) {
            case Manager _ -> "Manager of project '%s'".formatted(project.name());
            case TeamLead _ -> "Team Lead of project '%s'".formatted(project.name());
            case Developer _ -> "Developer of project '%s'".formatted(project.name());
            case Tester _ -> "Tester of project '%s'".formatted(project.name());
        };
    }

    private void validateUserExists(UUID userId) {
        userService.getById(userId);
    }
}

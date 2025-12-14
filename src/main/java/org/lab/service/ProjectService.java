package org.lab.service;

import lombok.RequiredArgsConstructor;
import org.lab.entities.Project;
import org.lab.entities.User;
import org.lab.enums.SystemRole;
import org.lab.repository.ProjectRepository;
import org.lab.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    public Project createProject(Project project, Long managerId) {
        User manager = userRepository.findById(managerId);
        if (manager == null || manager.getSystemRole() != SystemRole.MANAGER) {
            throw new IllegalArgumentException("Only managers can create projects");
        }

        project.setManagerId(managerId);
        Project savedProject = projectRepository.save(project);

        manager.getProjectIds().add(savedProject.getId());
        userRepository.save(manager);

        return savedProject;
    }

    public List<Project> getProjectsByUser(Long userId) {
        return projectRepository.findByUserId(userId);
    }

    public Project getProjectById(Long projectId) {
        return projectRepository.findById(projectId);
    }

    public Project addDeveloper(Long projectId, Long developerId, Long managerId) {
        Project project = projectRepository.findById(projectId);
        User manager = userRepository.findById(managerId);
        User developer = userRepository.findById(developerId);

        validateManagerAccess(project, manager);

        if (developer == null || developer.getSystemRole() != SystemRole.DEVELOPER) {
            throw new IllegalArgumentException("User must be a developer");
        }

        project.getDeveloperIds().add(developerId);
        developer.getProjectIds().add(projectId);

        userRepository.save(developer);
        return projectRepository.save(project);
    }

    public Project addTester(Long projectId, Long testerId, Long managerId) {
        Project project = projectRepository.findById(projectId);
        User manager = userRepository.findById(managerId);
        User tester = userRepository.findById(testerId);

        validateManagerAccess(project, manager);

        if (tester == null || tester.getSystemRole() != SystemRole.TESTER) {
            throw new IllegalArgumentException("User must be a tester");
        }

        project.getTesterIds().add(testerId);
        tester.getProjectIds().add(projectId);

        userRepository.save(tester);
        return projectRepository.save(project);
    }

    public Project assignTeamLead(Long projectId, Long teamLeadId, Long managerId) {
        Project project = projectRepository.findById(projectId);
        User manager = userRepository.findById(managerId);
        User teamLead = userRepository.findById(teamLeadId);

        validateManagerAccess(project, manager);

        if (teamLead == null || teamLead.getSystemRole() != SystemRole.TEAM_LEAD) {
            throw new IllegalArgumentException("User must be a team lead");
        }

        project.setTeamLeadId(teamLeadId);
        teamLead.getProjectIds().add(projectId);

        userRepository.save(teamLead);
        return projectRepository.save(project);
    }

    public List<User> getProjectTeam(Long projectId) {
        Project project = projectRepository.findById(projectId);
        Set<Long> allUserIds = project.getAllUserIds();
        return userRepository.findAll().values().stream()
                .filter(user -> allUserIds.contains(user.getId()))
                .collect(java.util.stream.Collectors.toList());
    }

    private void validateManagerAccess(Project project, User manager) {
        if (project == null) {
            throw new IllegalArgumentException("Project not found");
        }
        if (manager == null || manager.getSystemRole() != SystemRole.MANAGER) {
            throw new IllegalArgumentException("Only project manager can perform this action");
        }
        if (!project.getManagerId().equals(manager.getId())) {
            throw new IllegalArgumentException("You are not the manager of this project");
        }
    }

    private Set<Long> getAllUserIds(Project project) {
        Set<Long> userIds = new java.util.HashSet<>();
        userIds.add(project.getManagerId());
        if (project.getTeamLeadId() != null) {
            userIds.add(project.getTeamLeadId());
        }
        userIds.addAll(project.getDeveloperIds());
        userIds.addAll(project.getTesterIds());
        return userIds;
    }
}

package org.lab.controller;

import lombok.RequiredArgsConstructor;
import org.lab.dto.CreateProjectRequest;
import org.lab.entities.Project;
import org.lab.entities.User;
import org.lab.service.ProjectService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/projects")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectService projectService;

    @GetMapping
    public ResponseEntity<List<Project>> getAllProjects(@RequestHeader("X-User-Id") Long userId) {
        List<Project> projects = projectService.getProjectsByUser(userId);
        return ResponseEntity.ok(projects);
    }

    @GetMapping("/{projectId}")
    public ResponseEntity<Project> getProject(
            @PathVariable Long projectId,
            @RequestHeader("X-User-Id") Long userId) {
        Project project = projectService.getProjectById(projectId);
        if (project == null) {
            return ResponseEntity.notFound().build();
        }

        List<Project> userProjects = projectService.getProjectsByUser(userId);
        if (userProjects.stream().noneMatch(p -> p.getId().equals(projectId))) {
            return ResponseEntity.status(403).build();
        }

        return ResponseEntity.ok(project);
    }

    @PostMapping
    public ResponseEntity<Project> createProject(@RequestBody CreateProjectRequest request, @RequestHeader("X-User-Id") Long userId) {
        Project project = Project.builder()
                .name(request.getName())
                .description(request.getDescription())
                .build();

        Project createdProject = projectService.createProject(project, userId);
        return ResponseEntity.ok(createdProject);
    }

    @PostMapping("/{projectId}/developers/{developerId}")
    public ResponseEntity<Project> addDeveloper(
            @PathVariable Long projectId,
            @PathVariable Long developerId,
            @RequestHeader("X-User-Id") Long userId) {
        Project updated = projectService.addDeveloper(projectId, developerId, userId);
        return ResponseEntity.ok(updated);
    }

    @PostMapping("/{projectId}/testers/{testerId}")
    public ResponseEntity<Project> addTester(
            @PathVariable Long projectId,
            @PathVariable Long testerId,
            @RequestHeader("X-User-Id") Long userId) {
        Project updated = projectService.addTester(projectId, testerId, userId);
        return ResponseEntity.ok(updated);
    }

    @PostMapping("/{projectId}/team-lead/{teamLeadId}")
    public ResponseEntity<Project> assignTeamLead(
            @PathVariable Long projectId,
            @PathVariable Long teamLeadId,
            @RequestHeader("X-User-Id") Long userId) {
        Project updated = projectService.assignTeamLead(projectId, teamLeadId, userId);
        return ResponseEntity.ok(updated);
    }

    @GetMapping("/{projectId}/team")
    public ResponseEntity<List<User>> getProjectTeam(
            @PathVariable Long projectId,
            @RequestHeader("X-User-Id") Long userId) {
        List<Project> userProjects = projectService.getProjectsByUser(userId);
        if (userProjects.stream().noneMatch(p -> p.getId().equals(projectId))) {
            return ResponseEntity.status(403).build();
        }

        List<User> team = projectService.getProjectTeam(projectId);
        return ResponseEntity.ok(team);
    }
}

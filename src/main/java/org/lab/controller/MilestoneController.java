package org.lab.controller;

import lombok.RequiredArgsConstructor;
import org.lab.dto.CreateMilestoneRequest;
import org.lab.entities.MileStone;
import org.lab.enums.MilestoneStatus;
import org.lab.service.MilestoneService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/projects/{projectId}/milestones")
@RequiredArgsConstructor
public class MilestoneController {

    private final MilestoneService milestoneService;

    @GetMapping
    public ResponseEntity<List<MileStone>> getProjectMilestones(
            @PathVariable Long projectId,
            @RequestHeader("X-User-Id") Long userId
    ) {
        List<MileStone> milestones = milestoneService.getProjectMileStones(projectId);
        return ResponseEntity.ok(milestones);
    }

    @GetMapping("/current")
    public ResponseEntity<MileStone> getCurrentMilestone(
            @PathVariable Long projectId,
            @RequestHeader("X-User-Id") Long userId
    ) {
        MileStone milestone = milestoneService.getCurrentMileStone(projectId);
        if (milestone == null) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(milestone);
    }

    @PostMapping
    public ResponseEntity<MileStone> createMilestone(
            @PathVariable Long projectId,
            @RequestBody CreateMilestoneRequest request,
            @RequestHeader("X-User-Id") Long userId
    ) {
        MileStone milestone = MileStone.builder()
                .name(request.getName())
                .description(request.getDescription())
                .projectId(projectId)
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .build();

        MileStone created = milestoneService.createMileStone(milestone, userId);
        return ResponseEntity.ok(created);
    }

    @PatchMapping("/{milestoneId}/status")
    public ResponseEntity<MileStone> updateMilestoneStatus(
            @PathVariable Long projectId,
            @PathVariable Long milestoneId,
            @RequestParam MilestoneStatus status,
            @RequestHeader("X-User-Id") Long userId
    ) {
        MileStone updated = milestoneService.updateMilestoneStatus(milestoneId, status, userId);
        return ResponseEntity.ok(updated);
    }
}

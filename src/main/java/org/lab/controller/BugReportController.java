package org.lab.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.lab.dto.CreateBugReportRequest;
import org.lab.entities.BugReport;
import org.lab.enums.BugStatus;
import org.lab.service.BugReportService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class BugReportController {

    private final BugReportService bugReportService;

    @GetMapping("/bugs/my")
    public ResponseEntity<List<BugReport>> getMyBugReports(@RequestHeader("X-User-Id") Long userId) {
        log.info("Getting bug reports for user: {}", userId);
        List<BugReport> bugReports = bugReportService.getMyBugReports(userId);
        return ResponseEntity.ok(bugReports);
    }

    @GetMapping("/bugs/{bugId}")
    public ResponseEntity<BugReport> getBugReport(
            @PathVariable Long bugId,
            @RequestHeader("X-User-Id") Long userId) {
        log.info("Getting bug report: {} by user: {}", bugId, userId);

        BugReport bugReport = bugReportService.getBugReportById(bugId);
        if (bugReport == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(bugReport);
    }

    @GetMapping("/projects/{projectId}/bugs")
    public ResponseEntity<List<BugReport>> getProjectBugReports(
            @PathVariable Long projectId,
            @RequestHeader("X-User-Id") Long userId) {
        log.info("Getting bug reports for project: {} by user: {}", projectId, userId);

        List<BugReport> bugReports = bugReportService.getProjectBugReports(projectId);
        return ResponseEntity.ok(bugReports);
    }

    @PostMapping("/projects/{projectId}/bugs")
    public ResponseEntity<BugReport> createBugReport(
            @PathVariable Long projectId,
            @RequestBody CreateBugReportRequest request,
            @RequestHeader("X-User-Id") Long userId) {
        log.info("Creating bug report for project: {} by user: {}", projectId, userId);

        BugReport bugReport = BugReport.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .projectId(projectId)
                .build();

        BugReport created = bugReportService.createBugReport(bugReport, userId);
        return ResponseEntity.ok(created);
    }

    @PostMapping("/bugs/{bugId}/assign/{developerId}")
    public ResponseEntity<BugReport> assignBugReport(
            @PathVariable Long bugId,
            @PathVariable Long developerId,
            @RequestHeader("X-User-Id") Long userId) {
        log.info("Assigning bug report: {} to developer: {} by user: {}",
                bugId, developerId, userId);

        BugReport assigned = bugReportService.assignBugReport(bugId, developerId, userId);
        return ResponseEntity.ok(assigned);
    }

    @PatchMapping("/bugs/{bugId}/status")
    public ResponseEntity<BugReport> updateBugStatus(
            @PathVariable Long bugId,
            @RequestParam BugStatus status,
            @RequestHeader("X-User-Id") Long userId) {
        log.info("Updating bug report: {} status to {} by user: {}", bugId, status, userId);

        BugReport updated = bugReportService.updateBugStatus(bugId, status, userId);
        return ResponseEntity.ok(updated);
    }

    @PostMapping("/bugs/{bugId}/fix")
    public ResponseEntity<BugReport> markBugAsFixed(
            @PathVariable Long bugId,
            @RequestHeader("X-User-Id") Long userId) {
        log.info("Marking bug report: {} as fixed by user: {}", bugId, userId);

        BugReport updated = bugReportService.updateBugStatus(bugId, BugStatus.FIXED, userId);
        return ResponseEntity.ok(updated);
    }

    @PostMapping("/bugs/{bugId}/test")
    public ResponseEntity<BugReport> testBugFix(
            @PathVariable Long bugId,
            @RequestHeader("X-User-Id") Long userId) {
        log.info("Testing bug fix: {} by user: {}", bugId, userId);

        BugReport updated = bugReportService.updateBugStatus(bugId, BugStatus.TESTED, userId);
        return ResponseEntity.ok(updated);
    }

    @PostMapping("/bugs/{bugId}/close")
    public ResponseEntity<BugReport> closeBugReport(
            @PathVariable Long bugId,
            @RequestHeader("X-User-Id") Long userId) {
        log.info("Closing bug report: {} by user: {}", bugId, userId);

        BugReport updated = bugReportService.updateBugStatus(bugId, BugStatus.CLOSED, userId);
        return ResponseEntity.ok(updated);
    }
}

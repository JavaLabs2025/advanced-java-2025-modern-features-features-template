package org.lab.entities;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.lab.enums.BugStatus;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@Builder
public class BugReport {
    private Long id;
    private String title;
    private String description;
    private Long projectId;
    private Long reportedById;
    private Long assignedToId;
    private BugStatus status = BugStatus.NEW;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

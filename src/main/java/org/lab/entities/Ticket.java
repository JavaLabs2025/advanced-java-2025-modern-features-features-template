package org.lab.entities;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.lab.enums.TicketStatus;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@AllArgsConstructor
public class Ticket {
    private Long id;
    private String title;
    private String description;
    private Long projectId;
    private Long milestoneId;
    private TicketStatus status = TicketStatus.NEW;
    private Long assignedUserId;
    private Long createdById;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

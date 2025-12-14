package org.lab.entities;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.lab.enums.MilestoneStatus;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@Builder
@AllArgsConstructor
public class MileStone {
    private Long id;
    private String name;
    private String description;
    private Long projectId;
    private LocalDate startDate;
    private LocalDate endDate;
    private MilestoneStatus status = MilestoneStatus.OPEN;
    private Set<Long> ticketIds = new HashSet<>();
}

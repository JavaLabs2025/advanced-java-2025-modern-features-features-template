package org.lab.entities;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@AllArgsConstructor
@Builder
public class Project {
    private Long id;
    private String name;
    private String description;
    private Long managerId;
    private Long teamLeadId;

    @Builder.Default
    private Set<Long> developerIds = new HashSet<>();

    @Builder.Default
    private Set<Long> testerIds = new HashSet<>();

    @Builder.Default
    private Set<Long> milestoneIds = new HashSet<>();

    @Builder.Default
    private Set<Long> bugReportIds = new HashSet<>();

    private Long currentMilestoneId;

    public Set<Long> getDeveloperIds() {
        if (developerIds == null) {
            developerIds = new HashSet<>();
        }
        return developerIds;
    }

    public Set<Long> getTesterIds() {
        if (testerIds == null) {
            testerIds = new HashSet<>();
        }
        return testerIds;
    }

    public Set<Long> getMilestoneIds() {
        if (milestoneIds == null) {
            milestoneIds = new HashSet<>();
        }
        return milestoneIds;
    }

    public Set<Long> getBugReportIds() {
        if (bugReportIds == null) {
            bugReportIds = new HashSet<>();
        }
        return bugReportIds;
    }

    public Set<Long> getAllUserIds() {
        Set<Long> allUserIds = new HashSet<>();
        allUserIds.add(managerId);
        if (teamLeadId != null) {
            allUserIds.add(teamLeadId);
        }
        allUserIds.addAll(getDeveloperIds());
        allUserIds.addAll(getTesterIds());
        return allUserIds;
    }
}

package org.lab.model;

import org.lab.model.user.Developer;
import org.lab.model.user.Manager;
import org.lab.model.user.TeamLead;
import org.lab.model.user.Tester;

import java.util.List;

public record Project(
        String name,
        TeamLead teamLead,
        List<Developer> developers,
        List<Tester> testers,
        Manager manager,
        Milestone milestone,
        List<BugReport> bugReports
) {

    public Project withTeamLead(TeamLead teamLead) {
        return new Project(name, teamLead, developers, testers, manager, milestone, bugReports);
    }

    public Project withNewMilestone(Milestone milestone) {
        return new Project(name, teamLead, developers, testers, manager, milestone, bugReports);
    }
}

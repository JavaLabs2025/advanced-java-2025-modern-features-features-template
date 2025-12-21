package org.lab.domain.application;

import org.lab.domain.model.enums.MilestoneStatus;
import org.lab.domain.model.user.User;
import org.lab.domain.model.workitems.Milestone;
import org.lab.domain.model.workitems.Project;
import org.lab.domain.model.workitems.Ticket;

public interface ManagerService {
    // team management
    Project assignTeamLead(User manager, String projectId, User newTeamLead);

    Project addDeveloper(User manager, String projectId, User newDeveloper);

    Project addTester(User manager, String projectId, User newTester);

    // milestone management
    Milestone createMilestone(User manager, String projectId, String name);

    Milestone updateMilestoneStatus(User manager, String milestoneId, MilestoneStatus newStatus);

    // ticket management
    Ticket createTicket(User manager, String projectId, String title, String milestoneId);

    Ticket assignTicket(User manager, String ticketId, User developer);

    Ticket verifyTicket(User manager, String ticketId, boolean approved);
}

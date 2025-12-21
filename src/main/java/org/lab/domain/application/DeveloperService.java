package org.lab.domain.application;

import org.lab.domain.model.user.User;
import org.lab.domain.model.workitems.BugReport;
import org.lab.domain.model.workitems.Ticket;

public interface DeveloperService {
    // execution
    Ticket startProgress(User lead, String ticketId);

    Ticket resolveTicket(User lead, String ticketId);

    // bugs
    BugReport reportBug(User developer, String projectId, String title, String description);
    BugReport fixBug(User developer, String bugId);
}

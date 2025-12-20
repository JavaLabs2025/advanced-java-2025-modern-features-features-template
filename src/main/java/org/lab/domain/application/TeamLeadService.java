package org.lab.domain.application;

import org.lab.domain.model.user.User;
import org.lab.domain.model.workitems.Ticket;

public interface TeamLeadService {
    // management
    Ticket createTicket(User lead, String projectId, String title, String milestoneId);

    Ticket assignTicket(User lead, String ticketId, User developer);

    Ticket verifyTicket(User lead, String ticketId, boolean approved);

    // execution
    Ticket startProgress(User lead, String ticketId);

    Ticket resolveTicket(User lead, String ticketId);
}

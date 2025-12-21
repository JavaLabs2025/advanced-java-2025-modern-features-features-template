package org.lab.domain.application.impl;

import org.lab.domain.model.workitems.BugReport;
import org.lab.domain.model.workitems.Ticket;
import org.lab.domain.port.WorkItemRepositoryPort;

public class FindingUtilsService {
    private final WorkItemRepositoryPort workItemRepo;

    public FindingUtilsService(WorkItemRepositoryPort workItemRepo) {
        this.workItemRepo = workItemRepo;
    }

    public Ticket findTicket(String ticketId) {
        return workItemRepo.findById(ticketId)
                .map(w -> switch (w) {
                    case Ticket t -> t;
                    case BugReport _ ->
                            throw new IllegalArgumentException("ID " + ticketId + " refers to a Bug, not a Ticket");
                })
                .orElseThrow(() -> new IllegalArgumentException("Ticket not found: " + ticketId));
    }

    public BugReport findBug(String ticketId) {
        return workItemRepo.findById(ticketId)
                .map(w -> switch (w) {
                    case BugReport b -> b;
                    case Ticket _ ->
                            throw new IllegalArgumentException("ID " + ticketId + " refers to a Ticket, not a Bug");
                })
                .orElseThrow(() -> new IllegalArgumentException("Bug not found: " + ticketId));
    }
}

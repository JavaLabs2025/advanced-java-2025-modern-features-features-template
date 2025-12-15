package org.lab.model;

import org.lab.model.user.Developer;

import java.util.List;
import java.util.UUID;

public record Ticket(
        UUID id,
        String name,
        Status status,
        List<Developer> developers,
        Project project,
        Milestone milestone
) {

    public enum Status {
        NEW, ACCEPTED, IN_PROGRESS, DONE
    }
}

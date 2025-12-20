package org.lab.domain.model.workitems;

public sealed interface WorkItem permits Ticket, BugReport {
    String id();
    String projectId();
    String title();
}

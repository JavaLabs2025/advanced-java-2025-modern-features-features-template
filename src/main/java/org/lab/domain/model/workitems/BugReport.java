package org.lab.domain.model.workitems;

import org.lab.domain.model.enums.BugStatus;
import org.lab.domain.model.user.User;

public record BugReport(
        String id,
        String projectId,
        String title,
        String description,
        BugStatus status,
        User reporter
) implements WorkItem {

    public static BugReport createNew(String id, String projectId, String title, User reporter) {
        return new BugReport(id, projectId, title, "", BugStatus.NEW, reporter);
    }
}

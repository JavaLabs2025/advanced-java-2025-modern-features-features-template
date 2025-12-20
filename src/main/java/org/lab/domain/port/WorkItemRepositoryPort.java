package org.lab.domain.port;

import java.util.List;
import org.lab.domain.model.user.User;
import org.lab.domain.model.workitems.BugReport;
import org.lab.domain.model.workitems.Ticket;
import org.lab.domain.model.workitems.WorkItem;

public interface WorkItemRepositoryPort {
    WorkItem save(WorkItem item);

    List<Ticket> findTicketsByAssignee(User user);

    List<BugReport> findActiveBugsByProject(String projectId);

    List<WorkItem> findAllByProjectId(String projectId);
}

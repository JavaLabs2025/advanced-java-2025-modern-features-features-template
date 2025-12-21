package org.lab.infrastructure.adapter;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.lab.domain.model.enums.BugStatus;
import org.lab.domain.model.user.User;
import org.lab.domain.model.workitems.BugReport;
import org.lab.domain.model.workitems.Ticket;
import org.lab.domain.model.workitems.WorkItem;
import org.lab.domain.port.WorkItemRepositoryPort;

public class InMemoryWorkItemRepositoryAdapter implements WorkItemRepositoryPort {
    private final Map<String, WorkItem> storage = new ConcurrentHashMap<>();

    @Override
    public WorkItem save(WorkItem item) {
        storage.put(item.id(), item);
        return item;
    }

    @Override
    public Optional<WorkItem> findById(String id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<Ticket> findTicketsByAssignee(User user) {
        return storage.values().stream()
                .filter(item -> item instanceof Ticket ticket && ticket.assignees().contains(user))
                .map(item -> (Ticket) item)
                .toList();
    }

    @Override
    public List<BugReport> findActiveBugsByProject(String projectId) {
        return storage.values().stream()
                .filter(item -> item instanceof BugReport bug
                        && bug.projectId().equals(projectId))
                .map(item -> (BugReport) item)
                .filter(bug -> bug.status() != BugStatus.CLOSED)
                .toList();
    }

    @Override
    public List<WorkItem> findAllByProjectId(String projectId) {
        return storage.values().stream()
                .filter(item -> item.projectId().equals(projectId))
                .toList();
    }
}

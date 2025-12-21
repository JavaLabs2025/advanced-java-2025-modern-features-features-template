package org.lab.domain.application;

import java.util.List;
import org.lab.domain.model.user.User;
import org.lab.domain.model.workitems.BugReport;
import org.lab.domain.model.workitems.Project;
import org.lab.domain.model.workitems.Ticket;

public interface UserService {
    User registerUser(String name);

    Project createProject(User creator, String projectName);

    List<Project> getMyProjects(User user);

    List<Ticket> getMyAssignments(User user);

    List<BugReport> getBugsToFix(User user);
}

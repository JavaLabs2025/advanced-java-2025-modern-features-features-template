package org.lab.model.role;

import java.util.UUID;

public sealed interface ProjectRole permits Manager, TeamLead, Developer, Tester {
    UUID userId();
    UUID projectId();
    String roleName();
    
    boolean canManageUsers();
    boolean canCreateTickets();
    boolean canExecuteTickets();
    boolean canCreateBugReports();
    boolean canFixBugs();
    boolean canTestBugFixes();
    boolean canManageMilestones();
}

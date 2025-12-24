package org.lab.model.role;

import java.util.UUID;

public record TeamLead(UUID userId, UUID projectId) implements ProjectRole {
    
    @Override
    public String roleName() {
        return "Team Lead";
    }
    
    @Override
    public boolean canManageUsers() {
        return false;
    }
    
    @Override
    public boolean canCreateTickets() {
        return true;
    }
    
    @Override
    public boolean canExecuteTickets() {
        return true;
    }
    
    @Override
    public boolean canCreateBugReports() {
        return false;
    }
    
    @Override
    public boolean canFixBugs() {
        return false;
    }
    
    @Override
    public boolean canTestBugFixes() {
        return false;
    }
    
    @Override
    public boolean canManageMilestones() {
        return false;
    }
}

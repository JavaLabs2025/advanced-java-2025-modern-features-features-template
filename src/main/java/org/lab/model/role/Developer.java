package org.lab.model.role;

import java.util.UUID;

public record Developer(UUID userId, UUID projectId) implements ProjectRole {
    
    @Override
    public String roleName() {
        return "Developer";
    }
    
    @Override
    public boolean canManageUsers() {
        return false;
    }
    
    @Override
    public boolean canCreateTickets() {
        return false;
    }
    
    @Override
    public boolean canExecuteTickets() {
        return true;
    }
    
    @Override
    public boolean canCreateBugReports() {
        return true;
    }
    
    @Override
    public boolean canFixBugs() {
        return true;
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

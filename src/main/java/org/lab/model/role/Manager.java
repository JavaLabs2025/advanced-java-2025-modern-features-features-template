package org.lab.model.role;

import java.util.UUID;

public record Manager(UUID userId, UUID projectId) implements ProjectRole {
    
    @Override
    public String roleName() {
        return "Manager";
    }
    
    @Override
    public boolean canManageUsers() {
        return true;
    }
    
    @Override
    public boolean canCreateTickets() {
        return true;
    }
    
    @Override
    public boolean canExecuteTickets() {
        return false;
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
        return true;
    }
}

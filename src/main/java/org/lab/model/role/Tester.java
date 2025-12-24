package org.lab.model.role;

import java.util.UUID;

public record Tester(UUID userId, UUID projectId) implements ProjectRole {
    
    @Override
    public String roleName() {
        return "Tester";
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
        return false;
    }
    
    @Override
    public boolean canCreateBugReports() {
        return true;
    }
    
    @Override
    public boolean canFixBugs() {
        return false;
    }
    
    @Override
    public boolean canTestBugFixes() {
        return true;
    }
    
    @Override
    public boolean canManageMilestones() {
        return false;
    }
}

package org.lab.model.role;

import java.util.Set;
import java.util.UUID;

public record TeamLead(UUID userId, UUID projectId) implements ProjectRole {
    private static final Set<Permission> PERMISSIONS = Set.of(
            Permission.CREATE_TICKETS,
            Permission.EXECUTE_TICKETS,
            Permission.REVIEW_TICKETS,
            Permission.CLOSE_BUGS
    );
    
    @Override
    public String roleName() {
        return "Team Lead";
    }
    
    @Override
    public boolean hasPermission(Permission permission) {
        return PERMISSIONS.contains(permission);
    }
}

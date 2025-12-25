package org.lab.model.role;

import java.util.Set;
import java.util.UUID;

public record Manager(UUID userId, UUID projectId) implements ProjectRole {
    private static final Set<Permission> PERMISSIONS = Set.of(
            Permission.MANAGE_USERS,
            Permission.CREATE_TICKETS,
            Permission.MANAGE_MILESTONES,
            Permission.REVIEW_TICKETS,
            Permission.CLOSE_BUGS
    );
    
    @Override
    public String roleName() {
        return "Manager";
    }
    
    @Override
    public boolean hasPermission(Permission permission) {
        return PERMISSIONS.contains(permission);
    }
}

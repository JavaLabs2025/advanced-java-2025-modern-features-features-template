package org.lab.model.role;

import java.util.Set;
import java.util.UUID;

public record Developer(UUID userId, UUID projectId) implements ProjectRole {
    private static final Set<Permission> PERMISSIONS = Set.of(
            Permission.EXECUTE_TICKETS,
            Permission.CREATE_BUG_REPORTS,
            Permission.FIX_BUGS
    );
    
    @Override
    public String roleName() {
        return "Developer";
    }
    
    @Override
    public boolean hasPermission(Permission permission) {
        return PERMISSIONS.contains(permission);
    }
}

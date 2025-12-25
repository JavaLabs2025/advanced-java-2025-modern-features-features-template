package org.lab.model.role;

import java.util.Set;
import java.util.UUID;

public record Tester(UUID userId, UUID projectId) implements ProjectRole {
    private static final Set<Permission> PERMISSIONS = Set.of(
            Permission.CREATE_BUG_REPORTS,
            Permission.TEST_BUG_FIXES,
            Permission.CLOSE_BUGS
    );
    
    @Override
    public String roleName() {
        return "Tester";
    }
    
    @Override
    public boolean hasPermission(Permission permission) {
        return PERMISSIONS.contains(permission);
    }
}

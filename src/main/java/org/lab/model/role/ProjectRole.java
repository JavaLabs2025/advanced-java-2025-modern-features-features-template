package org.lab.model.role;

import org.lab.exception.ProjectManagementException.AccessDeniedException;

import java.util.UUID;

public sealed interface ProjectRole permits Manager, TeamLead, Developer, Tester {
    
    UUID userId();
    
    UUID projectId();
    
    String roleName();
    
    boolean hasPermission(Permission permission);
    
    default void require(Permission permission) {
        if (!hasPermission(permission)) {
            throw new AccessDeniedException(permission);
        }
    }
}

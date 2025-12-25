package org.lab.exception;

import org.lab.model.role.Permission;

public sealed class ProjectManagementException extends RuntimeException permits
        ProjectManagementException.EntityNotFoundException,
        ProjectManagementException.AccessDeniedException,
        ProjectManagementException.InvalidOperationException,
        ProjectManagementException.DuplicateEntityException,
        ProjectManagementException.ValidationException {

    public ProjectManagementException(String message) {
        super(message);
    }

    public static final class EntityNotFoundException extends ProjectManagementException {
        private final String entityType;
        private final String identifier;

        public EntityNotFoundException(String entityType, String identifier) {
            super("%s not found: %s".formatted(entityType, identifier));
            this.entityType = entityType;
            this.identifier = identifier;
        }

        public String getEntityType() {
            return entityType;
        }
        public String getIdentifier() {
            return identifier;
        }
    }

    public static final class AccessDeniedException extends ProjectManagementException {
        public AccessDeniedException(Permission requiredPermission) {
            super("Access denied. Required permission: %s".formatted(requiredPermission));
        }

        public AccessDeniedException(String message) {
            super(message);
        }
    }

    public static final class InvalidOperationException extends ProjectManagementException {
        public InvalidOperationException(String message) {
            super(message);
        }
    }

    public static final class DuplicateEntityException extends ProjectManagementException {
        private final String entityType;
        private final String field;

        public DuplicateEntityException(String entityType, String field, String value) {
            super("%s with %s='%s' already exists".formatted(entityType, field, value));
            this.entityType = entityType;
            this.field = field;
        }

        public String getEntityType() {
            return entityType;
        }
        public String getField() {
            return field;
        }
    }

    public static final class ValidationException extends ProjectManagementException {
        public ValidationException(String message) {
            super(message);
        }
    }
}

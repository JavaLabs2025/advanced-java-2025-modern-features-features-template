package org.lab.exception;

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
        private final String operation;
        private final String requiredRole;

        public AccessDeniedException(String operation, String requiredRole) {
            super("Access denied for operation '%s'. Required role: %s".formatted(operation, requiredRole));
            this.operation = operation;
            this.requiredRole = requiredRole;
        }

        public AccessDeniedException(String message) {
            super(message);
            this.operation = "";
            this.requiredRole = "";
        }

        public String getOperation() {
            return operation;
        }
        public String getRequiredRole() {
            return requiredRole;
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

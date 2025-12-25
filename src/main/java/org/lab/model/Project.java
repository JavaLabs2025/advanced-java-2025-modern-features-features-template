package org.lab.model;

import com.google.common.base.MoreObjects;
import org.lab.model.role.*;

import java.time.LocalDateTime;
import java.util.*;

public record Project(
    UUID id,
    String name,
    String description,
    UUID managerId,
    UUID teamLeadId,
    Set<UUID> developerIds,
    Set<UUID> testerIds,
    LocalDateTime createdAt
) implements Entity {
    public static final String ENTITY_NAME = "Project";

    @Override
    public String entityName() {
        return ENTITY_NAME;
    }

    public Project {
        Objects.requireNonNull(name, "name must not be null");
        Objects.requireNonNull(managerId, "managerId must not be null");
        developerIds = developerIds == null 
            ? Set.of() 
            : Set.copyOf(developerIds);
        testerIds = testerIds == null 
            ? Set.of() 
            : Set.copyOf(testerIds);
    }

    public static Project of(String name, String description, UUID managerId) {
        return new Project(
            UUID.randomUUID(),
            name,
            description,
            managerId,
            null,
            Set.of(),
            Set.of(),
            LocalDateTime.now()
        );
    }

    public Project withTeamLead(UUID teamLeadId) {
        return new Project(
                id,
                name,
                description,
                managerId,
                teamLeadId,
                developerIds,
                testerIds,
                createdAt
        );
    }

    public Project withDeveloper(UUID developerId) {
        Set<UUID> newDevelopers = new HashSet<>(developerIds);
        newDevelopers.add(developerId);
        return new Project(
                id,
                name,
                description,
                managerId,
                teamLeadId,
                newDevelopers,
                testerIds,
                createdAt
        );
    }

    public Project withTester(UUID testerId) {
        Set<UUID> newTesters = new HashSet<>(testerIds);
        newTesters.add(testerId);
        return new Project(
                id,
                name,
                description,
                managerId,
                teamLeadId,
                developerIds,
                newTesters,
                createdAt
        );
    }

    public boolean isMember(UUID userId) {
        return managerId.equals(userId) 
            || (teamLeadId != null && teamLeadId.equals(userId))
            || developerIds.contains(userId) 
            || testerIds.contains(userId);
    }

    public Optional<ProjectRole> getRoleFor(UUID userId) {
        if (managerId.equals(userId)) {
            return Optional.of(new Manager(userId, id));
        }
        if (teamLeadId != null && teamLeadId.equals(userId)) {
            return Optional.of(new TeamLead(userId, id));
        }
        if (developerIds.contains(userId)) {
            return Optional.of(new Developer(userId, id));
        }
        if (testerIds.contains(userId)) {
            return Optional.of(new Tester(userId, id));
        }
        return Optional.empty();
    }

    public Set<UUID> getAllMemberIds() {
        Set<UUID> members = new HashSet<>();
        members.add(managerId);
        if (teamLeadId != null) {
            members.add(teamLeadId);
        }
        members.addAll(developerIds);
        members.addAll(testerIds);
        return Collections.unmodifiableSet(members);
    }

    public int getMemberCount() {
        return getAllMemberIds().size();
    }

    @Override
    public String toString() {
        return MoreObjects.toStringHelper(this)
                .add("id", id)
                .add("name", name)
                .add("description", description)
                .add("managerId", managerId)
                .add("teamLeadId", teamLeadId)
                .add("developerIds", developerIds)
                .add("testerIds", testerIds)
                .add("createdAt", createdAt)
                .toString();
    }
}

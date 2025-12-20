package org.lab.domain.model.user;

import org.lab.domain.model.enums.Role;

public record ProjectMember(User user, Role role, String projectId) {

    public boolean isManager() {
        return role == Role.MANAGER;
    }

    public boolean isTeamLead() {
        return role == Role.TEAM_LEAD;
    }
}

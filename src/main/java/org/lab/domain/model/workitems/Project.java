package org.lab.domain.model.workitems;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.lab.domain.model.enums.Role;
import org.lab.domain.model.user.ProjectMember;
import org.lab.domain.model.user.User;

public record Project(
        String id,
        String name,
        User manager,
        User teamLead,
        List<User> developers,
        List<User> testers
) {

    public Project {
        Objects.requireNonNull(id);
        Objects.requireNonNull(name);
        Objects.requireNonNull(manager);

        developers = developers != null ? List.copyOf(developers) : List.of();
        testers = testers != null ? List.copyOf(testers) : List.of();
    }

    public Optional<User> getTeamLead() {
        return Optional.ofNullable(teamLead);
    }

    public List<User> getAllMembers() {
        var all = new ArrayList<User>();
        all.add(manager);
        getTeamLead().ifPresent(all::add);
        all.addAll(developers);
        all.addAll(testers);
        return List.copyOf(all);
    }

    public Optional<Role> getRoleFor(User user) {
        if (manager.equals(user)) return Optional.of(Role.MANAGER);

        if (teamLead != null && teamLead.equals(user)) return Optional.of(Role.TEAM_LEAD);

        if (developers.contains(user)) return Optional.of(Role.DEVELOPER);
        if (testers.contains(user)) return Optional.of(Role.TESTER);

        return Optional.empty();
    }

    public Optional<ProjectMember> getMember(User user) {
        return getRoleFor(user)
                .map(role -> new ProjectMember(user, role, this.id));
    }
}

package org.lab;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Gatherers;
import org.lab.domain.application.impl.DeveloperServiceImpl;
import org.lab.domain.application.impl.FindingUtilsService;
import org.lab.domain.application.impl.ManagerServiceImpl;
import org.lab.domain.application.impl.QualityGateServiceImpl;
import org.lab.domain.application.impl.TeamLeadServiceImpl;
import org.lab.domain.application.impl.TesterServiceImpl;
import org.lab.domain.application.impl.UserServiceImpl;
import org.lab.domain.model.enums.MilestoneStatus;
import org.lab.domain.model.user.User;
import org.lab.domain.port.ProjectRepositoryPort;
import org.lab.infrastructure.adapter.InMemoryMilestoneRepositoryAdapter;
import org.lab.infrastructure.adapter.InMemoryProjectRepositoryAdapter;
import org.lab.infrastructure.adapter.InMemoryUserRepositoryAdapter;
import org.lab.infrastructure.adapter.InMemoryWorkItemRepositoryAdapter;

public class Main {

    /// Hello from **Markdown**!
    ///
    /// - I can use *list*
    /// - I can use `code`
    ///
    /// ```java
    /// IO.println("Hello from Java!");
    ///```
    ///
    /// @throws IllegalStateException if the Universe has ended
    void main() {
        var userRepo = new InMemoryUserRepositoryAdapter();
        var projectRepo = new InMemoryProjectRepositoryAdapter();
        var milestoneRepo = new InMemoryMilestoneRepositoryAdapter();
        var workItemRepo = new InMemoryWorkItemRepositoryAdapter();

        var findingUtilsService = new FindingUtilsService(workItemRepo);
        var qualityGateService = new QualityGateServiceImpl();

        var userService = new UserServiceImpl(userRepo, projectRepo, workItemRepo);
        var managerService = new ManagerServiceImpl(projectRepo, milestoneRepo, workItemRepo, qualityGateService, findingUtilsService);
        var teamLeadService = new TeamLeadServiceImpl(projectRepo, milestoneRepo, workItemRepo, qualityGateService, findingUtilsService);
        var developerService = new DeveloperServiceImpl(projectRepo, workItemRepo, findingUtilsService);
        var testerService = new TesterServiceImpl(projectRepo, workItemRepo, findingUtilsService);

        var alice = userService.registerUser("Alice Manager");
        var bob = userService.registerUser("Bob Developer");
        var charlie = userService.registerUser("Charlie Tester");
        var dave = userService.registerUser("Dave TeamLead");

        var project = userService.createProject(alice, "Super App 2024");

        managerService.assignTeamLead(alice, project.id(), dave);
        managerService.addDeveloper(alice, project.id(), bob);
        managerService.addTester(alice, project.id(), charlie);

        printTeam(projectRepo, project.id());

        var milestone = managerService.createMilestone(alice, project.id(), "MVP Release");
        managerService.updateMilestoneStatus(alice, milestone.id(), MilestoneStatus.ACTIVE);
        System.out.printf("Milestone '%s' is now ACTIVE%n", milestone.name()); // printf is 'deliberately' not available in IO
        IO.println("\n--- 3. Task Lifecycle (Ticket) ---");

        IO.print("Creating ticket with Structured Concurrency... ");
        var ticket = managerService.createTicket(alice, project.id(), "Implement Login OAuth", milestone.id());
        IO.println("Done. Ticket ID: " + ticket.id());

        ticket = managerService.assignTicket(alice, ticket.id(), bob);
        IO.println("Assigned to: " + ticket.assignees().getFirst().name());

        ticket = developerService.startProgress(bob, ticket.id());
        IO.println("Bob starts working. Status: " + ticket.status());

        ticket = developerService.resolveTicket(bob, ticket.id());
        IO.println("Bob finished working. Status: " + ticket.status());

        ticket = managerService.verifyTicket(alice, ticket.id(), true);
        IO.println("Alice verified the ticket. Final Status: " + ticket.status());

        IO.println("\n--- 4. Quality Assurance (Bug) ---");

        var bug = testerService.createBug(charlie, project.id(), "Login Page 404", "Clicking login throws 404");
        IO.println("Bug Reported by Charlie: " + bug.title());

        bug = developerService.fixBug(bob, bug.id());
        IO.println("Bob fixed the bug. Status: " + bug.status());

        bug = testerService.verifyBugFix(charlie, bug.id(), true);
        IO.println("Charlie verified the fix. Status: " + bug.status());
    }

    private static void printTeam(ProjectRepositoryPort repo, String projectId) {
        var project = repo.findById(projectId).orElseThrow();
        var members = project.getAllMembers();

        var userRolesMap = members.stream().gather(Gatherers.<User, Map<String, Set<String>>>fold(
                        HashMap::new,
                        (acc, user) -> {
                            var role = project.getRoleFor(user);
                            acc.computeIfAbsent(user.id(), _ -> new HashSet<>()).add(role.toString());
                            return acc;
                        }
                )
        ).findFirst().orElse(Map.of());

        IO.println("Team created. Members:");
        userRolesMap.forEach((userId, roles) -> {
            String userName = members.stream()
                    .filter(u -> u.id().equals(userId))
                    .map(User::name)
                    .findFirst()
                    .orElse("Unknown");

            IO.println(" - " + userName + " (" + userId + "): " + String.join(", ", roles));
        });
    }
}

package org.lab.model.storage;

import org.lab.model.BugReport;
import org.lab.model.Milestone;
import org.lab.model.Project;
import org.lab.model.Ticket;
import org.lab.model.user.Developer;
import org.lab.model.user.Manager;
import org.lab.model.user.TeamLead;
import org.lab.model.user.Tester;
import org.lab.model.user.User;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.stream.Gatherer;
import java.util.stream.Stream;

public class Storage {
    private final List<Project> projects = new ArrayList<>();
    private final List<User> users = new ArrayList<>();
    private final List<Ticket> tickets = new ArrayList<>();
    private final List<BugReport> bugReports = new ArrayList<>();
    private final List<Milestone> milestones = new ArrayList<>();

    public void addUser(User user) {
        users.add(user);
    }

    public List<Project> getAllProjectsByUser(User user) {
        return projects.stream()
                .filter(it ->
                        it.teamLead().equals(user) ||
                                it.developers().contains(user) ||
                                it.testers().contains(user) ||
                                it.manager().equals(user)
                )
                .toList();
    }

    public List<Ticket> getAllTicketsByUser(User user) {
        return tickets.stream()
                .filter(it ->
                        it.developers().contains(user) ||
                                it.project().teamLead().equals(user) ||
                                it.project().manager().equals(user) ||
                                it.project().testers().contains(user)
                ).toList();
    }

    public List<BugReport> getAllBugsByUser(User user) {
        return bugReports.stream()
                .filter(it ->
                        it.project().teamLead().equals(user) ||
                                it.project().manager().equals(user) ||
                                it.project().testers().contains(user) ||
                                it.project().developers().contains(user)
                ).toList();
    }

    public void addProject(Project project) {
        projects.add(project);
    }

    public Project setTeamLeadToProject(User manager, Project project, TeamLead newTeamLead) {
        if (!(manager instanceof Manager)) {
            throw new IllegalArgumentException("Only a Manager can assign a TeamLead.");
        }

        if (!project.manager().equals(manager)) {
            throw new IllegalArgumentException("The provided manager is not the project's manager.");
        }

        return new Project(
                project.name(),
                newTeamLead,
                project.developers(),
                project.testers(),
                project.manager(),
                project.milestone(),
                project.bugReports()
        );
    }

    public Project addNewDeveloper(User manager, Project project, Developer developer) {
        if (!(manager instanceof Manager)) {
            throw new IllegalArgumentException("Only a Manager can add devs.");
        }

        if (!project.manager().equals(manager)) {
            throw new IllegalArgumentException("The provided manager is not the project's manager.");
        }

        var newDevelopers = Stream.concat(project.developers().stream(), Stream.of(developer))
                .toList();

        return new Project(
                project.name(),
                project.teamLead(),
                newDevelopers,
                project.testers(),
                project.manager(),
                project.milestone(),
                project.bugReports()
        );
    }

    public Project addNewTester(User manager, Project project, Tester tester) {
        if (!(manager instanceof Manager)) {
            throw new IllegalArgumentException("Only a Manager can add devs.");
        }

        if (!project.manager().equals(manager)) {
            throw new IllegalArgumentException("The provided manager is not the project's manager.");
        }

        var newTesters = Stream.concat(project.testers().stream(), Stream.of(tester))
                .toList();

        return new Project(
                project.name(),
                project.teamLead(),
                project.developers(),
                newTesters,
                project.manager(),
                project.milestone(),
                project.bugReports()
        );
    }

    public Milestone createMilestone(String name, String description, LocalDateTime startDate, LocalDateTime endDate) {
        var milestone = new Milestone(
                UUID.randomUUID(),
                name,
                description,
                Milestone.Status.OPEN,
                startDate,
                endDate,
                new ArrayList<>()
        );
        milestones.add(milestone);
        return milestone;
    }

    public Project assignMilestoneToProject(User manager, Project project, Milestone milestone) {
        if (!(manager instanceof Manager)) {
            throw new IllegalArgumentException("""
                Only a Manager can assign a Milestone.
            """
            );
        }

        if (!project.manager().equals(manager)) {
            throw new IllegalArgumentException("The provided manager is not the project's manager.");
        }

        return new Project(
                project.name(),
                project.teamLead(),
                project.developers(),
                project.testers(),
                project.manager(),
                milestone,
                project.bugReports()
        );
    }

    public boolean canCreateTicket(User user) {
        return switch (user) {
            case Manager(_), TeamLead(_) -> true;
            case Developer(_), Tester(_) -> false;
        };
    }

    public Milestone addTicketToMilestone(Ticket ticket, Milestone milestone) {
        var updatedMilestone = new Milestone(
                milestone.id(),
                milestone.name(),
                milestone.description(),
                milestone.status(),
                milestone.startDate(),
                milestone.endDate(),
                Stream.concat(milestone.tickets().stream(), Stream.of(ticket)).toList()
        );

        milestones.remove(milestone);
        milestones.add(updatedMilestone);

        return updatedMilestone;
    }

    public List<Ticket> getTicketsWithNoDevelopers(Project project) {
        return project.milestone().tickets().stream()
                .filter(t -> t.developers() instanceof List<Developer> devs && devs.isEmpty())
                .toList();
    }

    public Ticket createTicket(String name, Project project, Milestone milestone) {
        var ticket = new Ticket(
                UUID.randomUUID(),
                name,
                Ticket.Status.NEW,
                List.of(),
                project,
                milestone
        );
        tickets.add(ticket);
        return ticket;
    }

    public Ticket assignDeveloperToTicket(User user, Ticket ticket, Developer developer) {
        if (!(user instanceof Manager || user instanceof TeamLead)) {
            throw new IllegalArgumentException("Only Manager or TeamLead can assign developers.");
        }

        if (!tickets.contains(ticket)) {
            throw new IllegalArgumentException("Ticket does not exist in storage.");
        }

        var newDevelopers = new ArrayList<>(ticket.developers());
        newDevelopers.add(developer);

        var updatedTicket = new Ticket(
                ticket.id(),
                ticket.name(),
                Ticket.Status.ACCEPTED,
                newDevelopers,
                ticket.project(),
                ticket.milestone()
        );

        tickets.remove(ticket);
        tickets.add(updatedTicket);

        return updatedTicket;
    }

    public Ticket completeTicket(User user, Ticket ticket) {
        if (!(user instanceof Manager || user instanceof TeamLead)) {
            throw new IllegalArgumentException("Only Manager or TeamLead can complete a ticket.");
        }

        if (!tickets.contains(ticket)) {
            throw new IllegalArgumentException("Ticket does not exist in storage.");
        }

        if (ticket.status() != Ticket.Status.IN_PROGRESS) {
            throw new IllegalStateException("Ticket must be in IN_PROGRESS status.");
        }

        var updatedTicket = new Ticket(
                ticket.id(),
                ticket.name(),
                Ticket.Status.DONE,
                ticket.developers(),
                ticket.project(),
                ticket.milestone()
        );

        tickets.remove(ticket);
        tickets.add(updatedTicket);

        return updatedTicket;
    }

    public Ticket startWorkingOnTicket(Developer developer, Ticket ticket) {
        if (!ticket.developers().contains(developer)) {
            throw new IllegalArgumentException("You are not assigned to this ticket.");
        }

        if (!tickets.contains(ticket)) {
            throw new IllegalArgumentException("Ticket does not exist in storage.");
        }

        if (ticket.status() == Ticket.Status.NEW || ticket.status() == Ticket.Status.ACCEPTED) {
            return updateTicketStatus(ticket, Ticket.Status.IN_PROGRESS);
        } else if (ticket.status() == Ticket.Status.IN_PROGRESS) {
            return updateTicketStatus(ticket, Ticket.Status.DONE);
        } else {
            throw new IllegalStateException("Cannot progress ticket with status: " + ticket.status());
        }
    }

    private Ticket updateTicketStatus(Ticket ticket, Ticket.Status newStatus) {
        var updatedTicket = new Ticket(
                ticket.id(),
                ticket.name(),
                newStatus,
                ticket.developers(),
                ticket.project(),
                ticket.milestone()
        );

        tickets.remove(ticket);
        tickets.add(updatedTicket);

        return updatedTicket;
    }

    public BugReport reportBug(String name, String description, Project project) {
        var bugReport = new BugReport(
                UUID.randomUUID(),
                name,
                description,
                project,
                BugReport.Status.NEW
        );
        bugReports.add(bugReport);
        return bugReport;
    }

    public BugReport fixBug(Developer developer, BugReport bugReport) {
        if (!(bugReport.project().developers().contains(developer))) {
            throw new IllegalArgumentException("You are not part of the project to fix this bug.");
        }

        if (!bugReports.contains(bugReport)) {
            throw new IllegalArgumentException("Bug report not found.");
        }

        var updatedBug = new BugReport(
                bugReport.id(),
                bugReport.name(),
                bugReport.description(),
                bugReport.project(),
                BugReport.Status.FIXED
        );

        bugReports.remove(bugReport);
        bugReports.add(updatedBug);

        return updatedBug;
    }

    public BugReport testBugFix(Tester tester, BugReport bugReport) {
        if (!bugReport.project().testers().contains(tester)) {
            throw new IllegalArgumentException("You are not part of the project to test this bug.");
        }

        if (!bugReports.contains(bugReport)) {
            throw new IllegalArgumentException("Bug report not found.");
        }

        if (bugReport.status() != BugReport.Status.FIXED) {
            throw new IllegalStateException("Bug must be fixed before testing.");
        }

        var updatedBug = new BugReport(
                bugReport.id(),
                bugReport.name(),
                bugReport.description(),
                bugReport.project(),
                BugReport.Status.TESTED
        );

        bugReports.remove(bugReport);
        bugReports.add(updatedBug);

        return updatedBug;
    }
}

import org.lab.model.Project;
import org.lab.model.Ticket;
import org.lab.model.storage.Storage;
import org.lab.model.user.Developer;
import org.lab.model.user.Manager;
import org.lab.model.user.TeamLead;
import org.lab.model.user.Tester;
import org.lab.model.user.User;

void main() throws Exception {
    var storage = new Storage();

    var manager = new Manager(UUID.randomUUID());
    var teamLead = new TeamLead(UUID.randomUUID());
    var developer = new Developer(UUID.randomUUID());
    var tester = new Tester(UUID.randomUUID());

    storage.addUser(manager);
    storage.addUser(teamLead);
    storage.addUser(developer);
    storage.addUser(tester);

    IO.println("Пользователи созданы");

    checkWhoCanCreateTickets(List.of(manager, teamLead, developer, tester), storage);
    
    var project = new Project("Project Alpha", null, List.of(), List.of(), manager, null, List.of());
    storage.addProject(project);

    IO.println("Проект создан: " + project.name());
    
    project = storage.setTeamLeadToProject(manager, project, teamLead);

    IO.println("Тимлидер назначен: " + project.teamLead().id());

    project = storage.addNewDeveloper(manager, project, developer);
    project = storage.addNewTester(manager, project, tester);

    IO.println("Разработчик и тестировщик добавлены");
    
    var startDate = LocalDateTime.now();
    var endDate = startDate.plusWeeks(2);

    var milestone = storage.createMilestone("Milestone 1", "First development iteration", startDate, endDate);

    project = storage.assignMilestoneToProject(manager, project, milestone);

    IO.println("Майлстоун создан и назначен");

    var ticket = storage.createTicket("Fix login bug", project, milestone);
    var ticket2 = storage.createTicket("Fix SLA bug", project, milestone);
    var ticket3 = storage.createTicket("Fix PostgreSQL bug", project, milestone);

    milestone = storage.addTicketToMilestone(ticket, milestone);
    milestone = storage.addTicketToMilestone(ticket2, milestone);
    milestone = storage.addTicketToMilestone(ticket3, milestone);

    project = project.withNewMilestone(milestone);

    IO.println("Тикет создан: " + ticket.name());
    
    ticket = storage.assignDeveloperToTicket(manager, ticket, developer);

    IO.println("Разработчик назначен на тикет");

    ticket = storage.startWorkingOnTicket(developer, ticket); // IN_PROGRESS

    IO.println("Разработчик завершил тикет");

    checkAllTicketsStatusAsync(project, storage);
    
    ticket = storage.completeTicket(teamLead, ticket);

    IO.println("Тикет подтвержден тимлидером");
    
    var bug = storage.reportBug("Login crash", "Login crashes after 2nd attempt", project);

    IO.println("Баг найден тестировщиком: " + bug.name());

    bug = storage.fixBug(developer, bug);

    IO.println("Баг исправлен разработчиком");

    bug = storage.testBugFix(tester, bug);

    IO.println("Баг проверен тестировщиком");

    try {
        milestone = milestone.close();
        IO.println("Майлстоун успешно закрыт");
    } catch (RuntimeException e) {
        System.err.println("Не удалось закрыть майлстоун: " + e.getMessage());
    }

    System.out.printf("""
                    Финальный статус проекта:
                    Проект: %s
                    Майлстоун: %s (%s)
                    Тикеты: %d
                    Баги: %d
                    Статус бага: %s
                    %n""",
            project.name(),
            milestone.name(),
            milestone.status(),
            project.milestone().tickets().size(),
            project.bugReports().size(),
            bug.status()
    );
}

private static void checkAllTicketsStatusAsync(Project project, Storage storage) throws Exception {
    try (var scope = StructuredTaskScope.open()) {
        for (var ticket : project.milestone().tickets()) {
            scope.fork(() -> {
                IO.println("Проверяю тикет: " + ticket.name() + " в потоке: " + Thread.currentThread());
                if (ticket.status() == Ticket.Status.IN_PROGRESS) {
                    storage.startWorkingOnTicket(ticket.developers().getFirst(), ticket);
                }
                return null;
            });
        }
        scope.join();

        IO.println("Все тикеты проверены");
    }
}

private static void checkWhoCanCreateTickets(List<User> users, Storage storage) {
    try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
        var futures = new ArrayList<Future<?>>();

        for (var user : users) {
            futures.add(executor.submit(() -> {
                var canCreateTickets = storage.canCreateTicket(user);
                IO.println("Пользователь " + user + " может создавать тикеты: " + canCreateTickets);
            }));
        }

        for (var future : futures) {
            future.get();
        }
    } catch (ExecutionException | InterruptedException e) {
        throw new RuntimeException(e);
    }
}

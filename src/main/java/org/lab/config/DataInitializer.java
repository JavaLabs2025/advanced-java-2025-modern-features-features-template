package org.lab.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.lab.entities.*;
import org.lab.enums.*;
import org.lab.repository.*;
import org.lab.util.BugType;
import org.lab.util.MilestoneTemplate;
import org.lab.util.TicketType;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    private final UserRepository userRepository;
    private final ProjectRepository projectRepository;
    private final MilestoneRepository milestoneRepository;
    private final TicketRepository ticketRepository;
    private final BugReportRepository bugReportRepository;

    @Bean
    @Profile("!test")
    public CommandLineRunner initData() {
        return args -> {
            log.info("Инициализация тестовых данных...");

            List<User> users = createUsers();
            log.info(STR."Создано пользователей: \{users.size()}");

            List<Project> projects = createProjects(users);
            log.info(STR."Создано проектов: \{projects.size()}");

            List<MileStone> milestones = createMilestones(projects);
            log.info(STR."Создано майлстоунов: \{milestones.size()}");

            List<Ticket> tickets = createTickets(projects, milestones, users);
            log.info(STR."Создано тикетов: \{tickets.size()}");

            List<BugReport> bugReports = createBugReports(projects, users);
            log.info(STR."Создано баг-репортов: \{bugReports.size()}");

            printStatistics(users, projects, milestones, tickets, bugReports);

            log.info("Инициализация тестовых данных завершена!");
        };
    }

    private List<User> createUsers() {
        record UserData(String username, String fullName, String email, SystemRole role) {}

        List<UserData> userDataList = List.of(
                new UserData("admin", "Администратор Системы", "admin@company.com", SystemRole.MANAGER),
                new UserData("alex.manager", "Алексей Менеджеров", "alex@company.com", SystemRole.MANAGER),
                new UserData("ivan.tl", "Иван Тимлидов", "ivan@company.com", SystemRole.TEAM_LEAD),
                new UserData("maria.dev", "Мария Разработкина", "maria@company.com", SystemRole.DEVELOPER),
                new UserData("sergey.dev", "Сергей Кодеров", "sergey@company.com", SystemRole.DEVELOPER),
                new UserData("olga.dev", "Ольга Программистова", "olga@company.com", SystemRole.DEVELOPER),
                new UserData("anna.tester", "Анна Тестировщикова", "anna@company.com", SystemRole.TESTER),
                new UserData("dmitry.tester", "Дмитрий Багрепортов", "dmitry@company.com", SystemRole.TESTER),
                new UserData("ekaterina.dev", "Екатерина Кодилова", "ekaterina@company.com", SystemRole.DEVELOPER),
                new UserData("pavel.tl", "Павел Лидеров", "pavel@company.com", SystemRole.TEAM_LEAD)
        );

        return userDataList.stream()
                .map(data -> User.builder()
                        .username(data.username())
                        .password("password123")
                        .fullName(data.fullName())
                        .email(data.email())
                        .systemRole(data.role())
                        .projectIds(new HashSet<>())
                        .build())
                .map(userRepository::save)
                .toList();
    }

    private List<Project> createProjects(List<User> users) {
        Map<SystemRole, List<User>> usersByRole = users.stream()
                .collect(java.util.stream.Collectors.groupingBy(
                        User::getSystemRole,
                        java.util.stream.Collectors.toList()
                ));

        User manager = usersByRole.get(SystemRole.MANAGER).stream()
                .findFirst()
                .orElseThrow();

        List<User> developers = usersByRole.getOrDefault(SystemRole.DEVELOPER, List.of());
        List<User> testers = usersByRole.getOrDefault(SystemRole.TESTER, List.of());
        List<User> teamLeads = usersByRole.getOrDefault(SystemRole.TEAM_LEAD, List.of());

        List<Project> projects = List.of(
                createProject("E-Comm Platform", "Разработка платформы электронной коммерции",
                        manager, teamLeads, developers, testers),
                createProject("Mobile Banking", "Мобильное банковское приложение",
                        manager, teamLeads, developers, testers),
                createProject("AI Analytics", "Система аналитики на основе ИИ",
                        manager, teamLeads, developers, testers),
                createProject("IoT Dashboard", "Дашборд для управления IoT устройствами",
                        manager, teamLeads, developers, testers)
        );

        return projects.stream()
                .map(projectRepository::save)
                .toList();
    }

    private Project createProject(String name, String description,
                                  User manager, List<User> teamLeads,
                                  List<User> developers, List<User> testers) {
        Random random = new Random();

        return Project.builder()
                .name(name)
                .description(description)
                .managerId(manager.getId())
                .teamLeadId(!teamLeads.isEmpty() ?
                        teamLeads.get(random.nextInt(teamLeads.size())).getId() : null)
                .developerIds(developers.stream()
                        .limit(3)
                        .map(User::getId)
                        .collect(java.util.stream.Collectors.toSet()))
                .testerIds(testers.stream()
                        .limit(2)
                        .map(User::getId)
                        .collect(java.util.stream.Collectors.toSet()))
                .milestoneIds(new HashSet<>())
                .bugReportIds(new HashSet<>())
                .build();
    }

    private List<MileStone> createMilestones(List<Project> projects) {
        List<MilestoneTemplate> templates = List.of(
                new MilestoneTemplate("Sprint 1", "Первая итерация разработки", 14),
                new MilestoneTemplate("Sprint 2", "Вторая итерация разработки", 14),
                new MilestoneTemplate("Alpha Release", "Альфа-релиз продукта", 30),
                new MilestoneTemplate("Beta Release", "Бета-тестирование", 21),
                new MilestoneTemplate("RC", "Release Candidate", 7)
        );

        AtomicLong counter = new AtomicLong(1);

        return projects.stream()
                .flatMap(project -> templates.stream()
                        .map(template -> createMilestone(project, template, counter.getAndIncrement())))
                .map(milestoneRepository::save)
                .toList();
    }

    private MileStone createMilestone(Project project, MilestoneTemplate template, long index) {
        LocalDate startDate = LocalDate.now().plusDays(index * 14);

        return MileStone.builder()
                .name(STR."\{template.name()} - \{project.getName()}")
                .description(template.description())
                .projectId(project.getId())
                .startDate(startDate)
                .endDate(startDate.plusDays(template.durationDays()))
                .status(switch ((int) (index % 3)) {
                    case 0 -> MilestoneStatus.OPEN;
                    case 1 -> MilestoneStatus.ACTIVE;
                    default -> MilestoneStatus.CLOSED;
                })
                .ticketIds(new HashSet<>())
                .build();
    }

    private List<Ticket> createTickets(List<Project> projects,
                                       List<MileStone> milestones,
                                       List<User> users) {
        List<TicketType> ticketTypes = List.of(
                new TicketType("Реализовать", "Задача по реализации функциональности"),
                new TicketType("Исправить", "Исправление обнаруженной проблемы"),
                new TicketType("Доработать", "Доработка существующей функциональности"),
                new TicketType("Протестировать", "Тестирование компонента системы"),
                new TicketType("Документировать", "Написание документации")
        );

        List<User> developers = users.stream()
                .filter(u -> u.getSystemRole() == SystemRole.DEVELOPER)
                .toList();

        return projects.stream()
                .flatMap(project -> {
                    List<MileStone> projectMilestones = milestones.stream()
                            .filter(m -> m.getProjectId().equals(project.getId()))
                            .toList();

                    return Stream.iterate(0, i -> i + 1)
                            .limit(10)
                            .map(i -> createTicket(project, projectMilestones, developers, ticketTypes, i));
                })
                .map(ticketRepository::save)
                .toList();
    }

    private Ticket createTicket(Project project, List<MileStone> milestones,
                                List<User> developers, List<TicketType> ticketTypes, int index) {
        Random random = new Random();
        TicketType type = ticketTypes.get(random.nextInt(ticketTypes.size()));
        MileStone milestone = milestones.get(random.nextInt(milestones.size()));
        User developer = developers.get(random.nextInt(developers.size()));

        String title = STR."\{type.titlePrefix()} задача #\{index + 1}";

        return Ticket.builder()
                .title(title)
                .description(type.generateDescription(project.getName()))
                .projectId(project.getId())
                .milestoneId(milestone.getId())
                .status(switch (random.nextInt(4)) {
                    case 0 -> TicketStatus.NEW;
                    case 1 -> TicketStatus.ACCEPTED;
                    case 2 -> TicketStatus.IN_PROGRESS;
                    default -> TicketStatus.COMPLETED;
                })
                .assignedUserId(developer.getId())
                .createdById(project.getManagerId())
                .createdAt(LocalDateTime.now().minusDays(random.nextInt(30)))
                .updatedAt(LocalDateTime.now().minusDays(random.nextInt(7)))
                .build();
    }

    private List<BugReport> createBugReports(List<Project> projects, List<User> users) {
        List<BugType> bugTypes = List.of(
                new BugType.CriticalBug(), new BugType.MajorBug(), new BugType.MinorBug(), new BugType.Enhancement()
        );

        List<User> testers = users.stream()
                .filter(u -> u.getSystemRole() == SystemRole.TESTER)
                .toList();

        List<User> developers = users.stream()
                .filter(u -> u.getSystemRole() == SystemRole.DEVELOPER)
                .toList();

        return projects.stream()
                .flatMap(project -> {
                    Random random = new Random();

                    return Stream.iterate(0, i -> i + 1)
                            .limit(5)
                            .map(i -> {
                                BugType bugType = bugTypes.get(random.nextInt(bugTypes.size()));
                                User reporter = testers.get(random.nextInt(testers.size()));
                                User assignee = developers.get(random.nextInt(developers.size()));

                                return createBugReport(project, bugType, reporter, assignee, i);
                            });
                })
                .map(bugReportRepository::save)
                .toList();
    }

    private BugReport createBugReport(Project project, BugType bugType,
                                      User reporter, User assignee, int index) {
        String steps = switch (bugType) {
            case BugType.CriticalBug b -> "1. Открыть систему\n2. Выполнить операцию X\n3. Система падает";
            case BugType.MajorBug b -> "1. Перейти в раздел Y\n2. Нажать кнопку Z\n3. Ожидаемый результат не достигнут";
            case BugType.MinorBug b -> "1. Открыть страницу\n2. Проверить выравнивание элементов";
            case BugType.Enhancement e -> "1. Проанализировать текущую реализацию\n2. Предложить улучшение";
            default -> "Шаги воспроизведения не указаны";
        };

        return BugReport.builder()
                .title(STR."\{bugType.getTitle()} #\{index + 1}")
                .description(bugType.getDescription())
                .projectId(project.getId())
                .reportedById(reporter.getId())
                .assignedToId(assignee.getId())
                .status(bugType.getDefaultStatus())
                .createdAt(LocalDateTime.now().minusDays(new Random().nextInt(15)))
                .updatedAt(LocalDateTime.now().minusDays(new Random().nextInt(5)))
                .build();
    }

    private void printStatistics(List<User> users, List<Project> projects,
                                 List<MileStone> milestones, List<Ticket> tickets,
                                 List<BugReport> bugReports) {
        String stats = STR."""
            ================= СТАТИСТИКА ТЕСТОВЫХ ДАННЫХ =================
            Пользователей: \{users.size()}
              • Менеджеры: \{countByRole(users, SystemRole.MANAGER)}
              • Тимлиды: \{countByRole(users, SystemRole.TEAM_LEAD)}
              • Разработчики: \{countByRole(users, SystemRole.DEVELOPER)}
              • Тестировщики: \{countByRole(users, SystemRole.TESTER)}

            Проектов: \{projects.size()}
              • С тимлидами: \{projects.stream().filter(p -> p.getTeamLeadId() != null).count()}
              • Средняя команда: \{projects.stream()
                .mapToInt(p -> p.getDeveloperIds().size() + p.getTesterIds().size() + 2)
                .average()
                .orElse(0)} чел.

            Майлстоунов: \{milestones.size()}
              • Открыто: \{countByStatus(milestones, MilestoneStatus.OPEN)}
              • Активно: \{countByStatus(milestones, MilestoneStatus.ACTIVE)}
              • Закрыто: \{countByStatus(milestones, MilestoneStatus.CLOSED)}

            Тикетов: \{tickets.size()}
              • Новые: \{countByStatus(tickets, TicketStatus.NEW)}
              • Принятые: \{countByStatus(tickets, TicketStatus.ACCEPTED)}
              • В работе: \{countByStatus(tickets, TicketStatus.IN_PROGRESS)}
              • Выполненные: \{countByStatus(tickets, TicketStatus.COMPLETED)}

            Баг-репортов: \{bugReports.size()}
              • Новые: \{countByStatus(bugReports, BugStatus.NEW)}
              • Исправленные: \{countByStatus(bugReports, BugStatus.FIXED)}
              • Протестированные: \{countByStatus(bugReports, BugStatus.TESTED)}
              • Закрытые: \{countByStatus(bugReports, BugStatus.CLOSED)}
            ==============================================================
            """;

        log.info("\n{}", stats);
    }

    private <T> long countByRole(List<User> users, SystemRole role) {
        return users.stream()
                .filter(user -> user.getSystemRole() == role)
                .count();
    }

    private <T> long countByStatus(List<T> items, Enum<?> status) {
        return items.stream()
                .filter(item -> {
                    try {
                        var statusField = item.getClass().getMethod("getStatus");
                        var itemStatus = statusField.invoke(item);
                        return status.equals(itemStatus);
                    } catch (Exception e) {
                        return false;
                    }
                })
                .count();
    }

    @Bean
    public CommandLineRunner linkEntities() {
        return args -> {
            log.info("Связывание сущностей...");

            ticketRepository.findAll().values().forEach(ticket -> {
                MileStone milestone = milestoneRepository.findById(ticket.getMilestoneId());
                if (milestone != null) {
                    milestone.getTicketIds().add(ticket.getId());
                    milestoneRepository.save(milestone);
                }
            });

            bugReportRepository.findAll().values().forEach(bug -> {
                Project project = projectRepository.findById(bug.getProjectId());
                if (project != null) {
                    project.getBugReportIds().add(bug.getId());
                    projectRepository.save(project);
                }
            });

            milestoneRepository.findAll().values().forEach(milestone -> {
                Project project = projectRepository.findById(milestone.getProjectId());
                if (project != null) {
                    project.getMilestoneIds().add(milestone.getId());

                    if (milestone.getStatus() == MilestoneStatus.ACTIVE) {
                        project.setCurrentMilestoneId(milestone.getId());
                    }

                    projectRepository.save(project);
                }
            });

            userRepository.findAll().values().forEach(user -> {
                Set<Long> userProjectIds = new HashSet<>();

                projectRepository.findAll().values().forEach(project -> {
                    if (project.getManagerId().equals(user.getId()) ||
                            (project.getTeamLeadId() != null && project.getTeamLeadId().equals(user.getId())) ||
                            project.getDeveloperIds().contains(user.getId()) ||
                            project.getTesterIds().contains(user.getId())) {
                        userProjectIds.add(project.getId());
                    }
                });

                user.setProjectIds(userProjectIds);
                userRepository.save(user);
            });

            log.info("Связывание сущностей завершено!");
        };
    }
}

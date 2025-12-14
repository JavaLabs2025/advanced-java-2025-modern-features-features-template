package org.lab.service;

import lombok.RequiredArgsConstructor;
import org.lab.entities.MileStone;
import org.lab.entities.Project;
import org.lab.entities.Ticket;
import org.lab.entities.User;
import org.lab.enums.SystemRole;
import org.lab.enums.TicketStatus;
import org.lab.repository.MilestoneRepository;
import org.lab.repository.ProjectRepository;
import org.lab.repository.TicketRepository;
import org.lab.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TicketService {

    private final TicketRepository ticketRepository;
    private final ProjectRepository projectRepository;
    private final MilestoneRepository milestoneRepository;
    private final UserRepository userRepository;

    public Ticket createTicket(Ticket ticket, Long creatorId) {
        User creator = userRepository.findById(creatorId);
        Project project = projectRepository.findById(ticket.getProjectId());
        MileStone milestone = milestoneRepository.findById(ticket.getMilestoneId());

        if (creator == null || project == null || milestone == null) {
            throw new IllegalArgumentException("Creator, project or milestone not found");
        }

        if (!hasTicketManagementRights(creator, project)) {
            throw new IllegalArgumentException("You don't have permission to create tickets");
        }

        if (!milestone.getProjectId().equals(project.getId())) {
            throw new IllegalArgumentException("Milestone does not belong to this project");
        }

        ticket.setStatus(TicketStatus.NEW);
        ticket.setCreatedById(creatorId);
        ticket.setCreatedAt(LocalDateTime.now());
        ticket.setUpdatedAt(LocalDateTime.now());

        return ticketRepository.save(ticket);
    }

    public Ticket assignTicket(Long ticketId, Long developerId, Long assignerId) {
        Ticket ticket = ticketRepository.findById(ticketId);
        User assigner = userRepository.findById(assignerId);
        User developer = userRepository.findById(developerId);

        if (ticket == null || assigner == null || developer == null) {
            throw new IllegalArgumentException("Ticket, assigner or developer not found");
        }

        Project project = projectRepository.findById(ticket.getProjectId());

        if (!hasTicketManagementRights(assigner, project)) {
            throw new IllegalArgumentException("You don't have permission to assign tickets");
        }

        if (!project.getDeveloperIds().contains(developerId)) {
            throw new IllegalArgumentException("Developer is not part of this project");
        }

        ticket.setAssignedUserId(developerId);
        ticket.setStatus(TicketStatus.ACCEPTED);
        ticket.setUpdatedAt(LocalDateTime.now());

        return ticketRepository.save(ticket);
    }

    public Ticket updateTicketStatus(Long ticketId, TicketStatus newStatus, Long userId) {
        Ticket ticket = ticketRepository.findById(ticketId);
        User user = userRepository.findById(userId);

        if (ticket == null || user == null) {
            throw new IllegalArgumentException("Ticket or user not found");
        }

        Project project = projectRepository.findById(ticket.getProjectId());

        validateStatusUpdatePermission(ticket, user, project, newStatus);

        validateTicketStatusTransition(ticket.getStatus(), newStatus);

        ticket.setStatus(newStatus);
        ticket.setUpdatedAt(LocalDateTime.now());

        return ticketRepository.save(ticket);
    }

    public List<Ticket> getMyTickets(Long userId) {
        return ticketRepository.findByAssignedUserId(userId);
    }

    public List<Ticket> getProjectTickets(Long projectId) {
        return ticketRepository.findByProjectId(projectId);
    }

    public List<Ticket> getMilestoneTickets(Long milestoneId) {
        return ticketRepository.findByMilestoneId(milestoneId);
    }

    public Ticket getTicketById(Long ticketId) {
        return ticketRepository.findById(ticketId);
    }

    private boolean hasTicketManagementRights(User user, Project project) {
        if (user.getSystemRole() == SystemRole.MANAGER) {
            return project.getManagerId().equals(user.getId());
        } else if (user.getSystemRole() == SystemRole.TEAM_LEAD) {
            return project.getTeamLeadId() != null &&
                    project.getTeamLeadId().equals(user.getId());
        }
        return false;
    }

    private void validateStatusUpdatePermission(Ticket ticket, User user, Project project, TicketStatus newStatus) {
        if (user.getSystemRole() == SystemRole.DEVELOPER) {
            if (!ticket.getAssignedUserId().equals(user.getId())) {
                throw new IllegalArgumentException("You can only update your own tickets");
            }
            if (newStatus == TicketStatus.COMPLETED) {
                throw new IllegalArgumentException("Only manager or team lead can mark ticket as completed");
            }
        }

        if (user.getSystemRole() == SystemRole.MANAGER) {
            if (!project.getManagerId().equals(user.getId())) {
                throw new IllegalArgumentException("You are not the manager of this project");
            }
        } else if (user.getSystemRole() == SystemRole.TEAM_LEAD) {
            if (project.getTeamLeadId() == null || !project.getTeamLeadId().equals(user.getId())) {
                throw new IllegalArgumentException("You are not the team lead of this project");
            }
        }
    }

    private void validateTicketStatusTransition(TicketStatus current, TicketStatus next) {
        if (current == TicketStatus.COMPLETED) {
            throw new IllegalStateException("Cannot modify completed ticket");
        }

        if (current == TicketStatus.NEW && next == TicketStatus.IN_PROGRESS) {
            throw new IllegalStateException("Ticket must be accepted before being in progress");
        }
    }
}

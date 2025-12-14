package org.lab.service;

import lombok.RequiredArgsConstructor;
import org.lab.entities.MileStone;
import org.lab.entities.Project;
import org.lab.entities.Ticket;
import org.lab.entities.User;
import org.lab.enums.MilestoneStatus;
import org.lab.enums.SystemRole;
import org.lab.enums.TicketStatus;
import org.lab.repository.MilestoneRepository;
import org.lab.repository.ProjectRepository;
import org.lab.repository.TicketRepository;
import org.lab.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MilestoneService {

    private final MilestoneRepository mileStoneRepository;
    private final ProjectRepository projectRepository;
    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;

    public MileStone createMileStone(MileStone MileStone, Long creatorId) {
        User creator = userRepository.findById(creatorId);
        Project project = projectRepository.findById(MileStone.getProjectId());

        if (creator == null || project == null) {
            throw new IllegalArgumentException("User or project not found");
        }

        if (!hasMileStoneManagementRights(creator, project)) {
            throw new IllegalArgumentException("You don't have permission to create MileStones");
        }

        Optional<MileStone> activeMileStone = mileStoneRepository.findActiveByProjectId(project.getId());
        if (activeMileStone.isPresent()) {
            throw new IllegalStateException("Project already has an active MileStone");
        }

        MileStone.setStatus(MilestoneStatus.OPEN);
        MileStone savedMileStone = mileStoneRepository.save(MileStone);

        project.getMilestoneIds().add(savedMileStone.getId());
        projectRepository.save(project);

        return savedMileStone;
    }
    
    public MileStone updateMilestoneStatus(Long MileStoneId, MilestoneStatus newStatus, Long userId) {
        MileStone MileStone = mileStoneRepository.findById(MileStoneId);
        User user = userRepository.findById(userId);

        if (MileStone == null || user == null) {
            throw new IllegalArgumentException("MileStone or user not found");
        }

        Project project = projectRepository.findById(MileStone.getProjectId());

        if (!hasMileStoneManagementRights(user, project)) {
            throw new IllegalArgumentException("You don't have permission to update MileStone status");
        }

        validateStatusTransition(MileStone.getStatus(), newStatus);

        if (newStatus == MilestoneStatus.CLOSED) {
            List<Ticket> incompleteTickets = ticketRepository.findByStatusAndMilestoneId(
                    TicketStatus.COMPLETED, MileStoneId);
            if (!incompleteTickets.isEmpty()) {
                throw new IllegalStateException("Cannot close MileStone with incomplete tickets");
            }
        }

        if (newStatus == MilestoneStatus.ACTIVE) {
            deactivateOtherMileStones(MileStone.getProjectId());
        }

        MileStone.setStatus(newStatus);
        return mileStoneRepository.save(MileStone);
    }

    public List<MileStone> getProjectMileStones(Long projectId) {
        return mileStoneRepository.findByProjectId(projectId);
    }

    public MileStone getCurrentMileStone(Long projectId) {
        return mileStoneRepository.findActiveByProjectId(projectId)
                .orElse(null);
    }

    private boolean hasMileStoneManagementRights(User user, Project project) {
        if (user.getSystemRole() == SystemRole.MANAGER) {
            return project.getManagerId().equals(user.getId());
        } else if (user.getSystemRole() == SystemRole.TEAM_LEAD) {
            return project.getTeamLeadId() != null &&
                    project.getTeamLeadId().equals(user.getId());
        }
        return false;
    }

    private void validateStatusTransition(MilestoneStatus current, MilestoneStatus next) {
        if (current == MilestoneStatus.CLOSED) {
            throw new IllegalStateException("Cannot modify closed MileStone");
        }

        if (current == MilestoneStatus.OPEN && next == MilestoneStatus.CLOSED) {
            throw new IllegalStateException("Cannot close MileStone without activating it first");
        }
    }

    private void deactivateOtherMileStones(Long projectId) {
        List<MileStone> projectMileStones = mileStoneRepository.findByProjectId(projectId);
        projectMileStones.stream()
                .filter(m -> m.getStatus() == MilestoneStatus.ACTIVE)
                .forEach(m -> {
                    m.setStatus(MilestoneStatus.OPEN);
                    mileStoneRepository.save(m);
                });
    }
}

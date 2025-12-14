package org.lab.controller;

import lombok.RequiredArgsConstructor;
import org.lab.dto.CreateTicketRequest;
import org.lab.entities.Ticket;
import org.lab.enums.TicketStatus;
import org.lab.service.TicketService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class TicketController {

    private final TicketService ticketService;

    @GetMapping("/tickets/my")
    public ResponseEntity<List<Ticket>> getMyTickets(@RequestHeader("X-User-Id") Long userId) {
        List<Ticket> tickets = ticketService.getMyTickets(userId);
        return ResponseEntity.ok(tickets);
    }

    @GetMapping("/tickets/{ticketId}")
    public ResponseEntity<Ticket> getTicket(
            @PathVariable Long ticketId,
            @RequestHeader("X-User-Id") Long userId) {
        Ticket ticket = ticketService.getTicketById(ticketId);
        if (ticket == null) {
            return ResponseEntity.notFound().build();
        }

        List<Ticket> userTickets = ticketService.getMyTickets(userId);
        if (userTickets.stream().noneMatch(t -> t.getId().equals(ticketId))) {}

        return ResponseEntity.ok(ticket);
    }

    @GetMapping("/projects/{projectId}/tickets")
    public ResponseEntity<List<Ticket>> getProjectTickets(
            @PathVariable Long projectId,
            @RequestHeader("X-User-Id") Long userId) {
        List<Ticket> tickets = ticketService.getProjectTickets(projectId);
        return ResponseEntity.ok(tickets);
    }

    @GetMapping("/milestones/{milestoneId}/tickets")
    public ResponseEntity<List<Ticket>> getMilestoneTickets(
            @PathVariable Long milestoneId,
            @RequestHeader("X-User-Id") Long userId) {
        List<Ticket> tickets = ticketService.getMilestoneTickets(milestoneId);
        return ResponseEntity.ok(tickets);
    }

    @PostMapping("/projects/{projectId}/milestones/{milestoneId}/tickets")
    public ResponseEntity<Ticket> createTicket(
            @PathVariable Long projectId,
            @PathVariable Long milestoneId,
            @RequestBody CreateTicketRequest request,
            @RequestHeader("X-User-Id") Long userId) {
        Ticket ticket = Ticket.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .projectId(projectId)
                .milestoneId(milestoneId)
                .build();

        Ticket created = ticketService.createTicket(ticket, userId);
        return ResponseEntity.ok(created);
    }

    @PostMapping("/tickets/{ticketId}/assign/{developerId}")
    public ResponseEntity<Ticket> assignTicket(
            @PathVariable Long ticketId,
            @PathVariable Long developerId,
            @RequestHeader("X-User-Id") Long userId) {
        Ticket assigned = ticketService.assignTicket(ticketId, developerId, userId);
        return ResponseEntity.ok(assigned);
    }

    @PatchMapping("/tickets/{ticketId}/status")
    public ResponseEntity<Ticket> updateTicketStatus(
            @PathVariable Long ticketId,
            @RequestParam TicketStatus status,
            @RequestHeader("X-User-Id") Long userId) {
        Ticket updated = ticketService.updateTicketStatus(ticketId, status, userId);
        return ResponseEntity.ok(updated);
    }

    @PostMapping("/tickets/{ticketId}/start")
    public ResponseEntity<Ticket> startWorkingOnTicket(
            @PathVariable Long ticketId,
            @RequestHeader("X-User-Id") Long userId) {
        Ticket updated = ticketService.updateTicketStatus(
                ticketId, TicketStatus.IN_PROGRESS, userId);
        return ResponseEntity.ok(updated);
    }
}
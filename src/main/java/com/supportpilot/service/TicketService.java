package com.supportpilot.service;

import com.supportpilot.domain.Priority;
import com.supportpilot.domain.Status;
import com.supportpilot.domain.Ticket;
import com.supportpilot.exception.TicketNotFoundException;
import com.supportpilot.repository.TicketRepository;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Business operations on tickets. */
public class TicketService {

    private final TicketRepository ticketRepository;
    private final Clock clock;

    public TicketService(TicketRepository ticketRepository, Clock clock) {
        this.ticketRepository = ticketRepository;
        this.clock = clock;
    }

    /** Creates a new OPEN ticket with a generated id and the current time. */
    public Ticket create(String title, String description, Priority priority) {
        Ticket ticket = new Ticket(UUID.randomUUID(), title, description, priority, Status.OPEN, Instant.now(clock));
        return ticketRepository.save(ticket);
    }

    public Optional<Ticket> findById(UUID id) {
        return ticketRepository.findById(id);
    }

    /** Like {@link #findById}, but throws TicketNotFoundException when the ticket does not exist. */
    public Ticket getById(UUID id) {
        return ticketRepository.findById(id).orElseThrow(() -> new TicketNotFoundException(id));
    }

    public List<Ticket> list() {
        return ticketRepository.findAll();
    }

    /**
     * Changes a ticket's status. Ticket is immutable, so this saves a copy with the same id,
     * which replaces the old one. Returns empty if the ticket does not exist.
     */
    public Optional<Ticket> changeStatus(UUID id, Status newStatus) {
        return ticketRepository.findById(id).map(existing -> ticketRepository.save(new Ticket(
                existing.id(),
                existing.title(),
                existing.description(),
                existing.priority(),
                newStatus,
                existing.createdAt())));
    }
}

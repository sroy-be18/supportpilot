package com.supportpilot.repository;

import com.supportpilot.domain.Ticket;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Storage abstraction for tickets. Callers depend on this, not on how tickets are stored. */
public interface TicketRepository {

    /** Stores the ticket. If a ticket with the same id exists it is replaced. */
    Ticket save(Ticket ticket);

    /** Returns the ticket, or an empty Optional if no ticket has this id. */
    Optional<Ticket> findById(UUID id);

    /** Returns all tickets as an unmodifiable snapshot. */
    List<Ticket> findAll();
}

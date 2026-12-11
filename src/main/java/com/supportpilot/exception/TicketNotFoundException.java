package com.supportpilot.exception;

import java.util.UUID;

/** Thrown when a ticket id does not exist. Unchecked: a bad id is a lookup mistake, not a recoverable I/O condition. */
public class TicketNotFoundException extends RuntimeException {

    private final UUID ticketId;

    public TicketNotFoundException(UUID ticketId) {
        super("Ticket not found: " + ticketId);
        this.ticketId = ticketId;
    }

    public UUID getTicketId() {
        return ticketId;
    }
}

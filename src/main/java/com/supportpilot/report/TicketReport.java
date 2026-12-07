package com.supportpilot.report;

import com.supportpilot.domain.Priority;
import com.supportpilot.domain.Status;
import com.supportpilot.domain.Ticket;
import com.supportpilot.service.TicketService;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Read-only reports over the current tickets, written with the Streams API. */
public class TicketReport {

    private static final int OLDEST_OPEN_DEFAULT = 5;

    private final TicketService service;

    public TicketReport(TicketService service) {
        this.service = service;
    }

    /** How many tickets are in each status. Statuses with no tickets are absent. */
    public Map<Status, Long> countByStatus() {
        return service.list().stream()
                .collect(Collectors.groupingBy(
                        Ticket::status,
                        () -> new EnumMap<>(Status.class),
                        Collectors.counting()));
    }

    /** Tickets grouped by priority. Priorities with no tickets are absent. */
    public Map<Priority, List<Ticket>> groupByPriority() {
        return service.list().stream()
                .collect(Collectors.groupingBy(
                        Ticket::priority,
                        () -> new EnumMap<>(Priority.class),
                        Collectors.toList()));
    }

    /** The 5 oldest tickets whose status is OPEN, oldest first. */
    public List<Ticket> oldestOpenTickets() {
        return oldestOpen(OLDEST_OPEN_DEFAULT);
    }

    /** The oldest tickets whose status is OPEN, oldest first, at most {@code limit}. */
    public List<Ticket> oldestOpen(int limit) {
        return service.list().stream()
                .filter(ticket -> ticket.status() == Status.OPEN)
                .sorted(Comparator.comparing(Ticket::createdAt))
                .limit(limit)
                .toList();
    }
}

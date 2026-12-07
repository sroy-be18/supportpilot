package com.supportpilot.report;

import static org.assertj.core.api.Assertions.assertThat;

import com.supportpilot.domain.Priority;
import com.supportpilot.domain.Status;
import com.supportpilot.domain.Ticket;
import com.supportpilot.repository.InMemoryTicketRepository;
import com.supportpilot.repository.TicketRepository;
import com.supportpilot.service.TicketService;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class TicketReportTest {

    private static final Instant BASE = Instant.parse("2026-12-01T00:00:00Z");

    private final TicketRepository repository = new InMemoryTicketRepository();
    private final TicketService service = new TicketService(repository, Clock.fixed(BASE, ZoneOffset.UTC));
    private final TicketReport report = new TicketReport(service);

    /** Saves a ticket directly so each test controls status, priority and age. */
    private Ticket save(Status status, Priority priority, int daysAfterBase) {
        Ticket ticket = new Ticket(
                UUID.randomUUID(), "Title", "Desc", priority, status, BASE.plusSeconds(daysAfterBase * 86_400L));
        return repository.save(ticket);
    }

    @Test
    void countsTicketsByStatus() {
        save(Status.OPEN, Priority.LOW, 0);
        save(Status.OPEN, Priority.HIGH, 1);
        save(Status.CLOSED, Priority.LOW, 2);

        assertThat(report.countByStatus())
                .containsEntry(Status.OPEN, 2L)
                .containsEntry(Status.CLOSED, 1L)
                .doesNotContainKey(Status.RESOLVED);
    }

    @Test
    void countByStatusIsEmptyWithoutTickets() {
        assertThat(report.countByStatus()).isEmpty();
    }

    @Test
    void groupsTicketsByPriority() {
        Ticket low = save(Status.OPEN, Priority.LOW, 0);
        Ticket high1 = save(Status.OPEN, Priority.HIGH, 1);
        Ticket high2 = save(Status.CLOSED, Priority.HIGH, 2);

        assertThat(report.groupByPriority()).containsOnlyKeys(Priority.LOW, Priority.HIGH);
        assertThat(report.groupByPriority().get(Priority.LOW)).containsExactly(low);
        assertThat(report.groupByPriority().get(Priority.HIGH)).containsExactlyInAnyOrder(high1, high2);
    }

    @Test
    void oldestOpenTicketsReturnsFiveOldestOpenOnesOldestFirst() {
        // created out of order on purpose; the CLOSED (day 3) and IN_PROGRESS (day 0) ones must be skipped
        Ticket d5 = save(Status.OPEN, Priority.LOW, 5);
        Ticket d1 = save(Status.OPEN, Priority.LOW, 1);
        save(Status.CLOSED, Priority.LOW, 3);
        Ticket d2 = save(Status.OPEN, Priority.LOW, 2);
        Ticket d7 = save(Status.OPEN, Priority.LOW, 7);
        Ticket d4 = save(Status.OPEN, Priority.LOW, 4);
        save(Status.IN_PROGRESS, Priority.LOW, 0);
        save(Status.OPEN, Priority.LOW, 8); // sixth open ticket, cut off by the limit

        assertThat(report.oldestOpenTickets()).containsExactly(d1, d2, d4, d5, d7);
    }

    @Test
    void oldestOpenReturnsAllWhenFewerThanLimit() {
        Ticket only = save(Status.OPEN, Priority.LOW, 1);

        assertThat(report.oldestOpen(5)).containsExactly(only);
    }
}

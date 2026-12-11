package com.supportpilot.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.supportpilot.domain.Priority;
import com.supportpilot.domain.Status;
import com.supportpilot.domain.Ticket;
import com.supportpilot.exception.TicketNotFoundException;
import com.supportpilot.repository.InMemoryTicketRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class TicketServiceTest {

    private static final Instant NOW = Instant.parse("2026-12-08T10:00:00Z");

    private final TicketService service =
            new TicketService(new InMemoryTicketRepository(), Clock.fixed(NOW, ZoneOffset.UTC));

    @Test
    void createsOpenTicketWithGeneratedIdAndCurrentTime() {
        Ticket ticket = service.create("Cannot log in", "Reset fails", Priority.HIGH);

        assertThat(ticket.id()).isNotNull();
        assertThat(ticket.status()).isEqualTo(Status.OPEN);
        assertThat(ticket.createdAt()).isEqualTo(NOW);
        assertThat(service.findById(ticket.id())).contains(ticket);
    }

    @Test
    void findByIdReturnsEmptyForUnknownTicket() {
        assertThat(service.findById(UUID.randomUUID())).isEmpty();
    }

    @Test
    void getByIdReturnsExistingTicket() {
        Ticket created = service.create("Title", "Desc", Priority.LOW);

        assertThat(service.getById(created.id())).isEqualTo(created);
    }

    @Test
    void getByIdThrowsForUnknownTicket() {
        UUID unknown = UUID.randomUUID();

        assertThatThrownBy(() -> service.getById(unknown))
                .isInstanceOf(TicketNotFoundException.class)
                .hasMessageContaining(unknown.toString());
    }

    @Test
    void listReturnsAllCreatedTickets() {
        Ticket a = service.create("A", "a", Priority.LOW);
        Ticket b = service.create("B", "b", Priority.URGENT);

        assertThat(service.list()).containsExactlyInAnyOrder(a, b);
    }

    @Test
    void changeStatusKeepsOtherFieldsAndSameId() {
        Ticket original = service.create("Title", "Desc", Priority.MEDIUM);

        Ticket updated = service.changeStatus(original.id(), Status.IN_PROGRESS).orElseThrow();

        assertThat(updated.id()).isEqualTo(original.id());
        assertThat(updated.status()).isEqualTo(Status.IN_PROGRESS);
        assertThat(updated.title()).isEqualTo(original.title());
        assertThat(updated.createdAt()).isEqualTo(original.createdAt());
        assertThat(service.list()).containsExactly(updated);
    }

    @Test
    void changeStatusOnUnknownTicketReturnsEmpty() {
        assertThat(service.changeStatus(UUID.randomUUID(), Status.CLOSED)).isEmpty();
    }
}

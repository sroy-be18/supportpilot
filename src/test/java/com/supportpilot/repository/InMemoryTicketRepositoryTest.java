package com.supportpilot.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.supportpilot.domain.Priority;
import com.supportpilot.domain.Status;
import com.supportpilot.domain.Ticket;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class InMemoryTicketRepositoryTest {

    private static final Instant NOW = Instant.parse("2026-12-08T10:00:00Z");

    private final TicketRepository repository = new InMemoryTicketRepository();

    private Ticket ticket(UUID id, Status status) {
        return new Ticket(id, "Title", "Desc", Priority.MEDIUM, status, NOW);
    }

    @Test
    void savedTicketCanBeFoundById() {
        Ticket saved = repository.save(ticket(UUID.randomUUID(), Status.OPEN));

        assertThat(repository.findById(saved.id())).contains(saved);
    }

    @Test
    void findByIdReturnsEmptyForUnknownId() {
        assertThat(repository.findById(UUID.randomUUID())).isEmpty();
    }

    @Test
    void findAllReturnsEveryTicket() {
        Ticket a = repository.save(ticket(UUID.randomUUID(), Status.OPEN));
        Ticket b = repository.save(ticket(UUID.randomUUID(), Status.CLOSED));

        assertThat(repository.findAll()).containsExactlyInAnyOrder(a, b);
    }

    @Test
    void savingSameIdReplacesTicketInsteadOfAddingAnother() {
        UUID id = UUID.randomUUID();
        repository.save(ticket(id, Status.OPEN));
        repository.save(ticket(id, Status.RESOLVED));

        assertThat(repository.findAll()).hasSize(1);
        assertThat(repository.findById(id)).get().extracting(Ticket::status).isEqualTo(Status.RESOLVED);
    }
}

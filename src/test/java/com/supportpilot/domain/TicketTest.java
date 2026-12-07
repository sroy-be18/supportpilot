package com.supportpilot.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class TicketTest {

    private static final UUID ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final Instant NOW = Instant.parse("2026-12-08T10:00:00Z");

    @Test
    void createsTicketWithGivenValues() {
        Ticket ticket = new Ticket(ID, "Cannot log in", "Password reset fails", Priority.HIGH, Status.OPEN, NOW);

        assertThat(ticket.id()).isEqualTo(ID);
        assertThat(ticket.title()).isEqualTo("Cannot log in");
        assertThat(ticket.priority()).isEqualTo(Priority.HIGH);
        assertThat(ticket.status()).isEqualTo(Status.OPEN);
        assertThat(ticket.createdAt()).isEqualTo(NOW);
    }

    @Test
    void ticketsWithSameValuesAreEqual() {
        Ticket a = new Ticket(ID, "Title", "Desc", Priority.LOW, Status.OPEN, NOW);
        Ticket b = new Ticket(ID, "Title", "Desc", Priority.LOW, Status.OPEN, NOW);

        assertThat(a).isEqualTo(b).hasSameHashCodeAs(b);
    }

    @Test
    void rejectsBlankTitle() {
        assertThatThrownBy(() -> new Ticket(ID, "  ", "Desc", Priority.LOW, Status.OPEN, NOW))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("title");
    }
}

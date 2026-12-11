package com.supportpilot.storage;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.supportpilot.domain.Priority;
import com.supportpilot.domain.Status;
import com.supportpilot.domain.Ticket;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class TicketFileStoreTest {

    private final TicketFileStore store = new TicketFileStore();

    @TempDir
    Path dir;

    @Test
    void savedTicketsCanBeLoadedAgain() throws IOException {
        List<Ticket> tickets = List.of(
                new Ticket(UUID.randomUUID(), "A", "first", Priority.HIGH, Status.OPEN,
                        Instant.parse("2026-12-08T10:00:00Z")),
                new Ticket(UUID.randomUUID(), "B", "second", Priority.LOW, Status.CLOSED,
                        Instant.parse("2026-12-09T11:30:00Z")));
        Path file = dir.resolve("tickets.json");

        store.save(tickets, file);

        assertThat(store.load(file)).containsExactlyElementsOf(tickets);
    }

    @Test
    void loadingMissingFileGivesNoTickets() throws IOException {
        assertThat(store.load(dir.resolve("does-not-exist.json"))).isEmpty();
    }

    @Test
    void loadingCorruptFileThrowsIOException() throws IOException {
        Path file = dir.resolve("broken.json");
        Files.writeString(file, "this is not json");

        assertThatThrownBy(() -> store.load(file))
                .isInstanceOf(IOException.class)
                .hasMessageContaining("broken.json");
    }

    @Test
    void savingToMissingDirectoryThrowsIOException() {
        Path file = dir.resolve("no-such-dir").resolve("tickets.json");

        assertThatThrownBy(() -> store.save(List.of(), file)).isInstanceOf(IOException.class);
    }
}

package com.supportpilot.cli;

import static org.assertj.core.api.Assertions.assertThat;

import com.supportpilot.report.TicketReport;
import com.supportpilot.repository.InMemoryTicketRepository;
import com.supportpilot.service.TicketService;
import com.supportpilot.storage.TicketFileStore;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.Clock;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class TicketCliTest {

    private final TicketFileStore store = new TicketFileStore();

    @TempDir
    Path dir;

    /** Runs the CLI with the typed lines and returns everything it printed. */
    private String runSession(Path file, String... lines) throws IOException {
        TicketService service = new TicketService(new InMemoryTicketRepository(), Clock.systemUTC());
        TicketCli cli = new TicketCli(service, new TicketReport(service), store, file);
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (BufferedReader in = new BufferedReader(new StringReader(String.join("\n", lines)));
                PrintStream out = new PrintStream(bytes, true, StandardCharsets.UTF_8)) {
            cli.run(in, out);
        }
        return bytes.toString(StandardCharsets.UTF_8);
    }

    @Test
    void addThenListShowsTheTicket() throws IOException {
        String output = runSession(dir.resolve("t.json"), "add HIGH Printer is broken", "list", "quit");

        assertThat(output).contains("Added ").contains("HIGH | OPEN | Printer is broken").contains("Bye.");
    }

    @Test
    void listWithoutTicketsSaysSo() throws IOException {
        assertThat(runSession(dir.resolve("t.json"), "list", "quit")).contains("No tickets.");
    }

    @Test
    void reportShowsCountsAndOldestOpen() throws IOException {
        String output = runSession(dir.resolve("t.json"), "add LOW One", "report", "quit");

        assertThat(output).contains("By status: {OPEN=1}").contains("One");
    }

    @Test
    void saveWritesTicketsToTheFile() throws IOException {
        Path file = dir.resolve("t.json");

        String output = runSession(file, "add URGENT Server down", "save", "quit");

        assertThat(output).contains("Saved 1 ticket(s)");
        assertThat(store.load(file)).hasSize(1);
    }

    @Test
    void saveFailureIsReportedAndCliKeepsRunning() throws IOException {
        Path badFile = dir.resolve("no-such-dir").resolve("t.json");

        String output = runSession(badFile, "save", "list", "quit");

        assertThat(output).contains("Could not save:").contains("No tickets.").contains("Bye.");
    }

    @Test
    void unknownCommandPrintsHelpAndContinues() throws IOException {
        String output = runSession(dir.resolve("t.json"), "dance", "quit");

        assertThat(output).contains("Unknown command: 'dance'").contains("Bye.");
    }

    @Test
    void endOfInputEndsTheLoopWithoutQuit() throws IOException {
        assertThat(runSession(dir.resolve("t.json"), "list")).contains("No tickets.");
    }
}

package com.supportpilot;

import com.supportpilot.cli.TicketCli;
import com.supportpilot.domain.Ticket;
import com.supportpilot.report.TicketReport;
import com.supportpilot.repository.InMemoryTicketRepository;
import com.supportpilot.repository.TicketRepository;
import com.supportpilot.service.TicketService;
import com.supportpilot.storage.TicketFileStore;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Path;
import java.time.Clock;

/** Wires the pieces together and starts the CLI. Optional argument: path of the JSON file. */
public class Main {

    public static void main(String[] args) throws IOException {
        Path file = Path.of(args.length > 0 ? args[0] : "tickets.json");

        TicketRepository repository = new InMemoryTicketRepository();
        TicketService service = new TicketService(repository, Clock.systemUTC());
        TicketFileStore store = new TicketFileStore();

        try {
            for (Ticket ticket : store.load(file)) {
                repository.save(ticket);
            }
        } catch (IOException e) {
            System.out.println("Could not load " + file + ": " + e.getMessage() + " (starting empty)");
        }

        TicketCli cli = new TicketCli(service, new TicketReport(service), store, file);
        try (BufferedReader in = new BufferedReader(new InputStreamReader(System.in))) {
            cli.run(in, System.out);
        }
    }
}

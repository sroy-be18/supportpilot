package com.supportpilot.cli;

import com.supportpilot.domain.Ticket;
import com.supportpilot.report.TicketReport;
import com.supportpilot.service.TicketService;
import com.supportpilot.storage.TicketFileStore;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Path;

/** A small text menu. Input and output are passed in so tests can script a whole session. */
public class TicketCli {

    private final TicketService service;
    private final TicketReport report;
    private final TicketFileStore store;
    private final Path file;
    private final CommandParser parser = new CommandParser();

    public TicketCli(TicketService service, TicketReport report, TicketFileStore store, Path file) {
        this.service = service;
        this.report = report;
        this.store = store;
        this.file = file;
    }

    /** Reads commands until "quit" or end of input. The caller owns (and closes) the reader. */
    public void run(BufferedReader in, PrintStream out) throws IOException {
        out.println("SupportPilot. Commands: add <PRIORITY> <title>, list, report, save, quit");
        String line;
        while ((line = in.readLine()) != null) {
            Command command = parser.parse(line);
            if (command instanceof Command.Quit) {
                out.println("Bye.");
                return;
            }
            execute(command, out);
        }
    }

    private void execute(Command command, PrintStream out) {
        switch (command) {
            case Command.Add add -> {
                Ticket ticket = service.create(add.title(), "", add.priority());
                out.println("Added " + ticket.id());
            }
            case Command.ListTickets ignored -> printTickets(out);
            case Command.Report ignored -> printReport(out);
            case Command.Save ignored -> save(out);
            case Command.Quit ignored -> { } // handled in run()
            case Command.Unknown unknown -> out.println(
                    "Unknown command: '" + unknown.input() + "'. Try: add HIGH Printer is broken");
        }
    }

    private void printTickets(PrintStream out) {
        if (service.list().isEmpty()) {
            out.println("No tickets.");
            return;
        }
        for (Ticket t : service.list()) {
            out.println(t.id() + " | " + t.priority() + " | " + t.status() + " | " + t.title());
        }
    }

    private void printReport(PrintStream out) {
        out.println("By status: " + report.countByStatus());
        out.println("Oldest open tickets:");
        for (Ticket t : report.oldestOpenTickets()) {
            out.println("  " + t.createdAt() + " " + t.title());
        }
    }

    private void save(PrintStream out) {
        try {
            store.save(service.list(), file);
            out.println("Saved " + service.list().size() + " ticket(s) to " + file);
        } catch (IOException e) {
            out.println("Could not save: " + e.getMessage());
        }
    }
}

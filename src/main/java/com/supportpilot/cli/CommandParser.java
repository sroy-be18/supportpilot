package com.supportpilot.cli;

import com.supportpilot.domain.Priority;
import java.util.Locale;

/** Turns a typed line such as "add HIGH Cannot log in" into a Command. Never throws on bad input. */
public class CommandParser {

    public Command parse(String line) {
        String input = line == null ? "" : line.trim();
        String[] parts = input.split("\\s+", 3);
        String word = parts[0].toLowerCase(Locale.ROOT);

        return switch (word) {
            case "list" -> new Command.ListTickets();
            case "report" -> new Command.Report();
            case "save" -> new Command.Save();
            case "quit" -> new Command.Quit();
            case "add" -> parseAdd(input, parts);
            default -> new Command.Unknown(input);
        };
    }

    private Command parseAdd(String input, String[] parts) {
        if (parts.length < 3) {
            return new Command.Unknown(input);
        }
        try {
            Priority priority = Priority.valueOf(parts[1].toUpperCase(Locale.ROOT));
            return new Command.Add(parts[2], priority);
        } catch (IllegalArgumentException e) {
            return new Command.Unknown(input);
        }
    }
}

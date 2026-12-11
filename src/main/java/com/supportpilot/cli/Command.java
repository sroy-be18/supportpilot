package com.supportpilot.cli;

import com.supportpilot.domain.Priority;

/**
 * Everything a user can type in the CLI. "sealed" means only the records declared in this file
 * can implement it (there is no "permits" clause, so the compiler uses the ones declared here),
 * so a switch over Command can be checked for completeness by the compiler.
 */
public sealed interface Command {

    record Add(String title, Priority priority) implements Command { }

    record ListTickets() implements Command { }

    record Report() implements Command { }

    record Save() implements Command { }

    record Quit() implements Command { }

    /** Input that is not a valid command; keeps the original text for the error message. */
    record Unknown(String input) implements Command { }
}

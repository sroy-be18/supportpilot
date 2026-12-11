package com.supportpilot.cli;

import static org.assertj.core.api.Assertions.assertThat;

import com.supportpilot.domain.Priority;
import org.junit.jupiter.api.Test;

class CommandParserTest {

    private final CommandParser parser = new CommandParser();

    @Test
    void parsesAddWithPriorityAndMultiWordTitle() {
        assertThat(parser.parse("add HIGH Cannot log in"))
                .isEqualTo(new Command.Add("Cannot log in", Priority.HIGH));
    }

    @Test
    void parsingIsCaseInsensitiveAndIgnoresExtraSpaces() {
        assertThat(parser.parse("  ADD low   Slow page ")).isEqualTo(new Command.Add("Slow page", Priority.LOW));
    }

    @Test
    void parsesSimpleCommands() {
        assertThat(parser.parse("list")).isEqualTo(new Command.ListTickets());
        assertThat(parser.parse("report")).isEqualTo(new Command.Report());
        assertThat(parser.parse("save")).isEqualTo(new Command.Save());
        assertThat(parser.parse("quit")).isEqualTo(new Command.Quit());
    }

    @Test
    void badInputBecomesUnknown() {
        assertThat(parser.parse("add HIGH")).isEqualTo(new Command.Unknown("add HIGH"));
        assertThat(parser.parse("add SOON Printer")).isEqualTo(new Command.Unknown("add SOON Printer"));
        assertThat(parser.parse("dance")).isEqualTo(new Command.Unknown("dance"));
        assertThat(parser.parse("")).isEqualTo(new Command.Unknown(""));
        assertThat(parser.parse(null)).isEqualTo(new Command.Unknown(""));
    }
}

package com.supportpilot.storage;

import com.supportpilot.domain.Ticket;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.SerializationFeature;
import tools.jackson.databind.json.JsonMapper;

/**
 * Saves and loads tickets as a JSON file.
 * I/O problems are reported with the checked IOException so callers must decide what to do.
 */
public class TicketFileStore {

    private final JsonMapper mapper = JsonMapper.builder()
            .enable(SerializationFeature.INDENT_OUTPUT)
            .build();

    /** Writes all tickets to the file, replacing its content. */
    public void save(List<Ticket> tickets, Path file) throws IOException {
        try (OutputStream out = Files.newOutputStream(file)) {
            mapper.writeValue(out, tickets);
        } catch (JacksonException e) {
            throw new IOException("Could not write tickets to " + file + ": " + e.getOriginalMessage(), e);
        }
    }

    /** Reads tickets from the file. A file that does not exist yet means "no tickets". */
    public List<Ticket> load(Path file) throws IOException {
        if (Files.notExists(file)) {
            return List.of();
        }
        try (InputStream in = Files.newInputStream(file)) {
            return mapper.readValue(in, new TypeReference<List<Ticket>>() { });
        } catch (JacksonException e) {
            throw new IOException("Could not read tickets from " + file + ": " + e.getOriginalMessage(), e);
        }
    }
}

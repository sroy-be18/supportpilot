package com.supportpilot.domain;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * A customer-support ticket. A record is an immutable data carrier:
 * the compiler generates the constructor, accessors, equals, hashCode and toString.
 */
public record Ticket(
        UUID id,
        String title,
        String description,
        Priority priority,
        Status status,
        Instant createdAt) {

    /** Compact constructor: runs before the fields are assigned, so invalid tickets cannot exist. */
    public Ticket {
        Objects.requireNonNull(id, "id must not be null");
        Objects.requireNonNull(description, "description must not be null");
        Objects.requireNonNull(priority, "priority must not be null");
        Objects.requireNonNull(status, "status must not be null");
        Objects.requireNonNull(createdAt, "createdAt must not be null");
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("title must not be blank");
        }
    }
}

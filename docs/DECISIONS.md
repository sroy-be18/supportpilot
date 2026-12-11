# Architecture decisions

One short entry per technology choice. This file is your interview prep: each entry answers "why did you use X?"

Template:

```
## ADR-NNN: <decision> (<date>, Step X.Y)
- Context: what problem we had
- Decision: what we chose
- Alternatives considered:
- Trade-off / cost:
```

---

## ADR-001: Build one evolving project instead of several small ones (Step S)
- Context: learning Java, Spring Boot and Spring AI for SDE-2 / FDE interviews.
- Decision: one product, SupportPilot, grown in seven phases from a CLI to a scalable AI-agent system.
- Alternatives considered: several separate tutorial-style apps.
- Trade-off / cost: early design choices carry forward, but every change has a real reason to explain in interviews.

## ADR-002: Maven with the Maven wrapper (./mvnw) (2026-12-08, Step 0.1)
- Context: need a reproducible build on a company laptop where installing tools may need admin rights.
- Decision: Maven build with the wrapper committed to the repo; it downloads Maven 3.9.11 into ~/.m2 on first use. No Spring parent yet, plain Java 25 via maven.compiler.release.
- Alternatives considered: Gradle, a locally installed Maven only.
- Trade-off / cost: Maven is verbose XML but is what Spring docs and most employers use; the wrapper needs one download through the proxy the first time.


## ADR-003: ConcurrentHashMap for the in-memory repository (2026-12-08, Step 0.2)
- Context: tickets are stored in a Map and later steps (0.5) use several threads.
- Decision: ConcurrentHashMap behind a TicketRepository interface; Ticket stays an immutable record, so a status change saves a copy with the same id (replaces, never duplicates).
- Alternatives considered: HashMap (not thread-safe), synchronized/locks (one lock for everything), atomic computeIfPresent updates, a database (Phase 2).
- Trade-off / cost: single operations are safe, but read-then-save in changeStatus can lose an update under concurrency (last write wins). Accepted for now; Step 0.5 shows it, Phase 2 fixes it with transactions and optimistic locking (@Version).


## ADR-004: Jackson 3 for JSON (2026-12-11, Step 0.4)
- Context: tickets must be saved to and loaded from a JSON file; later the Spring Boot 4 web layer also uses Jackson.
- Decision: Jackson 3 (`tools.jackson.core:jackson-databind` 3.2.4). It supports records, `UUID` and `Instant` without extra modules, and its exceptions are unchecked, so TicketFileStore converts them to a checked IOException.
- Alternatives considered: Jackson 2.x (needs the jsr310 module for dates), Gson, hand-written JSON.
- Trade-off / cost: Jackson 3 uses new `tools.jackson` packages, so older tutorials show different imports; the file store is a learning tool only, since the database replaces it in Phase 2.

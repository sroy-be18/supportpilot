# Learning log

One entry per step, 3–5 lines. Write it yourself (or ask the AI for a draft, then rewrite it in your own words).

Template:

```
## Step X.Y — <title> (<date>)
- What it does:
- Why this approach:
- Key concept:
- Gotcha / what broke:
- Check question answer:
```

---

## Step 0.1 — Project skeleton and domain model (2026-12-08)
- What it does: Plain Maven Java 25 project with the wrapper, a `Ticket` record, `Priority` and `Status` enums, and JUnit 5 tests.
- Why this approach: The wrapper means no Maven install is needed; a record gives an immutable data carrier with no boilerplate.
- Key concept: Records are immutable, with `equals`/`hashCode`/`toString` generated; the compact constructor validates before fields are assigned. `./mvnw package` compiles, tests and builds the jar in `target/`.
- Gotcha / what broke: The wrapper downloads Maven on first run, which is where proxy or PKIX errors would appear (none occurred).
- Check question answer:
  1. `./mvnw package` produces the artifact named by `<packaging>` in `pom.xml` (a JAR here, a WAR for a web app), in the `target` folder of the project root: `target/supportpilot-0.1.0-SNAPSHOT.jar`. `package` is a lifecycle phase, so it first runs `compile` and `test`; a failing test stops the build before any JAR is made.
  2. A record's fields are implicitly `private final`, so they can only be assigned once, in the constructor, and the compiler generates no setters, so nothing can change a `Ticket` after creation. The compact constructor runs before the fields are assigned, so a bad value (blank title, null) throws and the object is never created: every `Ticket` that exists has passed the checks. Caveat: a record is only as immutable as its components. `Ticket` is fully immutable because `UUID`, `String`, `Instant` and enums are immutable; a `List` component would need `List.copyOf(...)` in the compact constructor. "Changing" a ticket means creating a new copy with the new value.
  3. The Maven wrapper (`./mvnw`) lets anyone clone the project and build it without installing Maven: it downloads the pinned version (3.9.11) into `~/.m2` on first run. This also gives everyone, and CI, the same Maven version. Limits: a JDK (25) is still required, and the first run needs network access, where a corporate proxy or SSL inspection can cause errors.

## Step 0.2 — Repository and service with collections (2026-12-08)
- What it does: `TicketRepository` interface with an in-memory `ConcurrentHashMap` implementation, and a `TicketService` to create, find, list and change the status of tickets.
- Why this approach: The service depends on the interface, so storage can be swapped for a database later; `Clock` is injected so tests can use a fixed time.
- Key concept: Programming to an interface, `Optional` for "might not exist", constructor injection. Ticket is immutable, so `changeStatus` saves a copy with the same id, which replaces the old entry (an update, never a new row).
- Gotcha / what broke: `ConcurrentHashMap` makes single calls safe, but `changeStatus` (read, copy, save) can still lose an update when two threads race. Step 0.5 shows it; Phase 2 fixes it with transactions and `@Version`.
- Check question answer:
  1. `Optional<Ticket>` makes "the ticket may not exist" part of the return type, so the caller must handle the empty case (`orElseThrow`, `map`, `isPresent`). With `null` nothing warns you, and forgetting the check gives a `NullPointerException` later, far from the cause. `Optional` also chains well (`findById(id).map(...)`). Use it for return values, not fields or parameters.
  2. Two threads can both read the ticket as OPEN, then each save a copy with a different status, and the second save silently overwrites the first (last write wins, a lost update). `ConcurrentHashMap` only makes each single call (`get`, `put`) safe; `changeStatus` is a read-modify-write sequence of separate calls, and another thread can run in between. Fixes: an atomic per-key operation (`computeIfPresent`) or a lock in memory; a transaction plus optimistic locking (`@Version`) in a database.
  3. This is dependency injection. The service depends on the `TicketRepository` interface, so a database implementation can replace the in-memory one without changing the service; tests can pass a fixed `Clock` for exact timestamps or a fake repository; the constructor shows the dependencies and lets fields be `final`. It is also how Spring wires beans from Phase 1. If the service created `new InMemoryTicketRepository()` and called `Instant.now()` itself, it would be locked to those choices.

## Step 0.3 — Streams for reporting (2026-12-08)
- What it does: `TicketReport` builds three reports from `TicketService.list()` with stream pipelines: count of tickets per status, tickets grouped by priority, and the 5 oldest `OPEN` tickets.
- Why this approach: Streams state what to compute (filter, sort, limit, group) instead of how to loop; `EnumMap` keeps results in enum order.
- Key concept: A stream has a source, lazy intermediate operations (`filter`, `sorted`, `limit`) and one terminal operation (`collect`, `toList`) that runs the pipeline. `Collectors.groupingBy(classifier, mapFactory, downstream)` groups by a key.
- Gotcha / what broke: Statuses and priorities with no tickets are absent from the maps (not 0). "Open" here means `Status.OPEN` only, not `IN_PROGRESS`.
- Check question answer:
  1. As a `for` loop, `oldestOpen` needs three visible steps: loop and `add` the `OPEN` tickets into a list (filter), `list.sort(Comparator.comparing(Ticket::createdAt))` (sorted), then an index loop up to `limit` (limit), plus two temporary lists and an index to manage. The stream version, `filter(...).sorted(...).limit(...).toList()`, reads as the sentence "keep OPEN, sort by `createdAt`, take `limit`", so it is clearer for a simple transformation like this. The loop's advantage is that you can put a breakpoint or print inside it and watch each ticket go by, which is harder in a stream.
  2. An intermediate operation (`filter`, `sorted`, `limit`) returns another stream, so more operations can be chained. A terminal operation (`collect`, `toList`) is the last one: it produces the result, and the stream cannot be reused afterwards (`IllegalStateException`). Intermediate operations are lazy: they only describe the work, and nothing runs until the terminal operation is called (which is also why `limit` can stop early).
  3. It produces a `Map<Status, Long>` mapping each status to the number of tickets in it, for example `{OPEN=2, CLOSED=1}`. `groupingBy` builds a `HashMap` by default, and the factory argument chooses the map type. The `EnumMap` is not needed for correct counts; it is passed because it keeps the keys in enum declaration order (`OPEN`, `IN_PROGRESS`, ...), so output is predictable instead of in random hash order, and it is compact and fast for enum keys.

## Step 0.4 — Files, JSON and exceptions (2026-12-11)
- What it does: `TicketFileStore` saves and loads tickets as JSON with Jackson 3; `TicketNotFoundException` is a custom exception; a small CLI (`add`, `list`, `report`, `save`, `quit`) is built on a sealed `Command` interface and a pattern-matching `switch`.
- Why this approach: Commands are plain data records and all behaviour is in one `switch` in `TicketCli`; the reader and output are passed in, so tests can script a whole session.
- Key concept: Checked vs unchecked exceptions, sealed interfaces with exhaustive `switch`, try-with-resources.
- Gotcha / what broke: Jackson 3 uses `tools.jackson` packages and throws unchecked exceptions, so `TicketFileStore` converts them to a checked `IOException`. A sealed type with no `permits` clause permits the subtypes declared in the same file. `Unknown` is made by the parser for bad typed input; it is not what happens when a `case` is forgotten.
- Check question answer:
  1. Use a checked exception when the failure can happen in normal use and the caller can sensibly recover, and you want the compiler to force them to handle it (catch it or declare `throws`). Use an unchecked exception (`RuntimeException`) for programming or lookup mistakes, where forcing every caller to catch it only adds noise. The difference is whether the compiler forces handling, not whether we know the exception type. Here, file errors use the checked `IOException` (the CLI recovers by printing "Could not save" and continuing), and `TicketNotFoundException` is unchecked (an unknown id is a lookup mistake).
  2. `sealed` means only the records declared in `Command.java` can implement `Command`; any other class that tries gets a compile error, so the set of commands is closed. Because the set is closed, the compiler checks that the `switch` in `TicketCli` covers every record, with no `default`. If you add a new record and forget its `case`, the code does not compile ("the switch statement does not cover all possible input values"). `Unknown` is separate: `CommandParser` returns it for typed text that is not a valid command (such as `dance`), and the CLI prints a help message at run time.
  3. The resource declared in `try ( ... )` is closed automatically when the block ends, whether it finishes normally or throws. In `Main` that closes the `BufferedReader`; `TicketFileStore` does the same for its input and output streams. Without it you need your own `try { ... } finally { in.close(); }`; if you forget the `finally`, an exception leaves the stream open, which can leak handles or lock a file.

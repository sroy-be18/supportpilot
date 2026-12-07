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

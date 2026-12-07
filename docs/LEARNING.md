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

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
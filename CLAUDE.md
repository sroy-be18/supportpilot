# SupportPilot — working rules

## Context
- I am an engineer learning Java 25, Spring Boot 4 and Spring AI 2 by building SupportPilot,
  a multi-tenant AI customer-support platform. Learning matters more than speed.
- The full plan is in docs/ROADMAP.md. The step-by-step prompts are in docs/STEPS.md.
- I will always tell you which step we are on (for example "Step 1.2"). Read that step in
  docs/STEPS.md before doing anything.
- Build with Maven (use the wrapper ./mvnw), packages under com.supportpilot.
- Current phase: Phase 0 (update this line as the project moves on).

## Environment (corporate laptop)
- This runs on a company laptop behind a corporate proxy with SSL inspection. If Maven, Docker
  or an HTTP call fails with proxy or "PKIX path building failed" errors, explain the cause and
  tell me what to configure (~/.m2/settings.xml proxy, JDK truststore) instead of working around it.
- I may not have admin rights. Prefer tools that run without them (Maven wrapper, user-level installs).
- The container runtime may be Podman instead of Docker. Keep compose files and Testcontainers
  setup compatible with both.
- Never suggest disabling SSL verification, and never send company data or code to outside services.
- LLM access: use the provider configured in .env (Ollama, my own API key, or a company-approved
  endpoint). Do not assume which one is available; ask me.

## How to work with me
1. Do ONLY the step I give you. Never add features from later steps, even if they seem useful.
2. Before writing code, reply with a short plan: files to create or change, and why.
   Then STOP and wait for my "go".
3. Keep each change small enough to review in 15 minutes.
4. After coding, explain: what each new file does (2-3 lines each), the key Java/Spring concept
   used, and one alternative approach with its trade-off.
5. Tell me exactly how to run and verify the change (command + sample request).
6. Write or update tests for every change. Run them and show the result.
7. Prefer plain, readable code over clever code. No Lombok unless I ask.
8. Use current APIs (Spring Boot 4.x, Spring AI 2.x, Java 25). If unsure about an API, say so
   instead of guessing.
9. Never hardcode secrets; read them from environment variables (.env is git-ignored).
10. End every step with: a suggested commit message, 3 "check yourself" questions, and a
    3-5 line summary I can paste into docs/LEARNING.md.
11. If a step involves a technology choice, add a short entry to docs/DECISIONS.md
    (context, decision, alternatives, trade-off).

## Conventions
- Layers: controller -> service -> repository; DTOs as Java records; no entities in API responses.
- Errors as RFC 9457 ProblemDetail via @RestControllerAdvice.
- Config in application.yml with dev / test / prod profiles.
- One commit per step, message format: "step-X.Y: short description".

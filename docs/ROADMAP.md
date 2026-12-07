# SupportPilot — Java, Spring Boot & Spring AI Project Roadmap

As of Dec 2026. The step-by-step prompts for building this with an AI coding tool are in [STEPS.md](STEPS.md).

## The big idea

Build ONE product, **SupportPilot**, an AI customer-support platform, and grow it over seven phases (0 to 6) from a single Spring Boot app into a scalable, event-driven, AI-agent system. One evolving project beats five toy apps in interviews: you can explain every decision as "this is what broke, and this is how I fixed it."

**What SupportPilot does (final version):**

- Companies sign up (multi-tenant) and upload their help docs, FAQs and PDFs.
- Customers raise tickets or chat with an AI agent that answers from those docs (RAG).
- The agent can take actions: look up an order, create or escalate a ticket, issue a refund (tool calling).
- Tickets are auto-classified by AI (priority, category, sentiment) through an async pipeline.
- Human agents get a dashboard with AI-suggested replies and summaries.

Why this domain: it is the same shape as Salesforce Agentforce (agents, knowledge, actions, guardrails), so you can connect it to your day job and Forward Deployed Engineer roles.

**The seven phases:**

1. **Phase 0 — Java foundations** (1–2 weeks): modern Java 25, Maven, Git, IntelliJ.
2. **Phase 1 — Monolith REST API** (2 weeks): tickets CRUD with Spring Boot 4.
3. **Phase 2 — Production basics** (3 weeks): PostgreSQL, JPA, Flyway, Spring Security + JWT, tests.
4. **Phase 3 — Spring AI** (3 weeks): chat, structured output, memory, RAG with pgvector.
5. **Phase 4 — AI agents** (3 weeks): tool calling, MCP, guardrails, evaluations.
6. **Phase 5 — Scale** (4 weeks): microservices, Kafka, Redis, resilience, observability.
7. **Phase 6 — Ship it** (2 weeks): Docker, Kubernetes, GitHub Actions, cloud deploy.

Total is about 18–20 weeks at 8–10 hours a week, so it fits alongside DSA prep.

**Target stack (as of Dec 2026):**

| Layer | Choice | Version |
| --- | --- | --- |
| Language | Java (LTS) | 25 |
| Framework | Spring Boot | 4.x (latest stable on start.spring.io) |
| AI | Spring AI | 2.x (2.1 is the latest stable line) |
| Build | Maven (via wrapper) | 3.9+ |
| Database | PostgreSQL + pgvector | 17+ |
| Cache | Redis | 7+ |
| Messaging | Apache Kafka | 3.x / 4.x |
| LLM | Ollama locally, or an approved hosted model (OpenAI / Anthropic) | — |
| Infra | Docker or Podman, Kubernetes, GitHub Actions | — |

Tip: run Ollama locally (a small 3–4B model) while learning, if your laptop allows it, so experiments cost nothing. Switching to a hosted model is a config change, which is itself a good interview point about Spring AI's portable API.

## Phase 0 — Java 25 and tooling foundations

Goal: be fluent in the modern Java that Spring Boot code is written in. Build a small command-line **ticket manager** (no Spring) that stores tickets in memory and in a JSON file.

**Learn and use:**

- OOP, interfaces, generics, records (`record Ticket(UUID id, String title, Priority priority)`), enums, sealed interfaces.
- Collections and the Streams API: group tickets by status, sort by priority, `Collectors.groupingBy`.
- `Optional`, exceptions (checked vs unchecked), custom exceptions.
- Lambdas, functional interfaces, method references.
- Concurrency basics: `ExecutorService`, `CompletableFuture`, and **virtual threads** (Java 21+), which Spring Boot uses for high-concurrency web apps.
- Pattern matching for `switch` and `instanceof`, text blocks.
- Maven: `pom.xml`, dependencies, lifecycle (`compile`, `test`, `package`).
- JUnit 5 + AssertJ for your first unit tests.

**Done when:** you can add, list, filter and save tickets from the CLI, with tests passing in `./mvnw test`.

**Interview angle:** "Why records?" Immutable, concise data carriers that remove boilerplate and work well as DTOs. "Why virtual threads?" Cheap threads let a blocking, thread-per-request server handle far more concurrent requests without reactive code.

## Phase 1 — Core REST API with Spring Boot 4

Goal: turn the CLI into a proper web API. Generate the project with **Spring Web, Validation, Actuator, DevTools**.

**Build:** `POST/GET/PUT/DELETE /api/v1/tickets`, plus `/api/v1/customers` and comments on tickets. Keep data in memory for now.

**Learn and use:**

- How Spring Boot starts: `@SpringBootApplication`, auto-configuration, component scanning, starters.
- IoC and dependency injection: `@Component`, `@Service`, `@Repository`, constructor injection (and why it beats field injection).
- Layered architecture: Controller → Service → Repository, with DTOs separate from domain objects.
- `@RestController`, `@RequestMapping`, `@PathVariable`, `@RequestParam`, `ResponseEntity`, HTTP status codes.
- Bean Validation: `@Valid`, `@NotBlank`, `@Size`, custom validators.
- Global error handling with `@RestControllerAdvice` and RFC 9457 `ProblemDetail` responses.
- Configuration: `application.yml`, profiles (`dev`, `test`, `prod`), `@ConfigurationProperties`.
- API versioning (built into Spring Framework 7 / Boot 4) and OpenAPI docs with springdoc (Swagger UI).
- Actuator: `/actuator/health`, `/actuator/info`.
- Logging with SLF4J + Logback.

**Done when:** every endpoint is documented in Swagger UI, bad input returns clean `ProblemDetail` JSON, and you can explain the request flow from HTTP call to response.

**Interview angle:** "What happens when a request hits your app?" DispatcherServlet → handler mapping → controller → service → message converter (Jackson) → response. "Why DTOs?" They keep the API contract stable when the database model changes, and stop you leaking internal fields.

## Phase 2 — Persistence, security, testing

Goal: make the monolith production-shaped: real database, login, and tests you trust.

**Build:** organizations (tenants), users with roles (`ADMIN`, `AGENT`, `CUSTOMER`), tickets with status history, paginated search (`GET /tickets?status=OPEN&page=0&size=20&sort=createdAt,desc`).

**Learn and use:**

- **PostgreSQL + Spring Data JPA / Hibernate:** entities, `@OneToMany` / `@ManyToOne`, lazy vs eager loading, the N+1 problem and how `@EntityGraph` or fetch joins fix it.
- **Flyway** migrations instead of `ddl-auto=update`: versioned, reviewable schema changes.
- Transactions: `@Transactional`, propagation, isolation levels, optimistic locking with `@Version` (two agents editing one ticket).
- Pagination and sorting with `Pageable`; indexes on the columns you filter by.
- Auditing: `@CreatedDate`, `@LastModifiedBy`.
- **Spring Security 7:** the filter chain, stateless JWT auth (or OAuth2 Resource Server), BCrypt password hashing, method security with `@PreAuthorize("hasRole('ADMIN')")`, CORS.
- Multi-tenancy: every query scoped by `tenantId` (start with a column; discuss schema-per-tenant as the next step).
- **Testing pyramid:** JUnit 5 + Mockito unit tests, `@WebMvcTest` slice tests, `@DataJpaTest`, and full integration tests with **Testcontainers** (a real Postgres in a container).
- MapStruct for entity ↔ DTO mapping.
- Compose to run Postgres locally (Spring Boot's `spring-boot-docker-compose` starts it for you).

**Done when:** a customer can only see their own tickets, an admin can see all of their tenant's, and `./mvnw verify` runs unit + Testcontainers tests green.

**Interview angle:** "How did you solve N+1?" "Why Flyway?" "JWT vs sessions?" (stateless scales horizontally; trade-off is revocation, handled with short expiry + refresh tokens). "Why Testcontainers over H2?" H2 behaves differently from Postgres; tests against the real engine catch real bugs.

## Phase 3 — Spring AI: chat, structured output, memory, RAG

Goal: add AI to SupportPilot the way companies actually do it. Spring AI gives Java a portable API over many LLM providers and vector stores, the same way Spring Data abstracts databases.

Build it in four features:

1. **AI ticket triage (structured output).** When a ticket is created, call the LLM to return a `TicketClassification` record (category, priority, sentiment, summary). Use `ChatClient` with `.entity(TicketClassification.class)` so you get a typed Java object back, not raw text.
   - Learn: `ChatClient` vs `ChatModel`, system vs user messages, prompt templates (`.st` files in `resources/prompts`), temperature, token limits.
2. **Suggested replies (streaming).** `GET /tickets/{id}/suggested-reply` streams the answer token by token with `.stream().content()` (a `Flux<String>`) over Server-Sent Events.
   - Learn: streaming vs blocking calls, why UX feels faster, timeouts.
3. **Chat with memory.** A `/chat` endpoint where a customer has a multi-turn conversation. Use `ChatMemory` with the JDBC repository (stored in Postgres) and `MessageChatMemoryAdvisor`, keyed by an explicit conversation ID.
   - Learn: what **Advisors** are (interceptors around every LLM call, like servlet filters), context-window limits, message windowing.
4. **RAG over the tenant's help docs.** Admins upload PDFs/Markdown; an ingestion pipeline reads them (`TikaDocumentReader` / PDF reader), splits them (`TokenTextSplitter`), creates embeddings (`EmbeddingModel`) and stores them in **pgvector** (`PgVectorStore`). Answer questions with `QuestionAnswerAdvisor` or `RetrievalAugmentationAdvisor`, filtering by `tenantId` metadata so tenants never see each other's docs.
   - Learn: embeddings, cosine similarity, chunk size and overlap, top-K, similarity threshold, metadata filters, citing sources in answers, re-indexing when a doc changes.

**Engineering details that make it industry-standard:**

- Provider is config only: Ollama in `dev`, a hosted model in `prod`.
- Retries and timeouts on LLM calls; a fallback message when the model is down.
- Log token usage per tenant (Spring AI exposes it through Micrometer observations) — this is how you would bill or rate-limit.
- Test with mocked `ChatModel` in unit tests, and a small Ollama model in Testcontainers for integration tests.

**Done when:** a new ticket is auto-classified within a few seconds, and the chat answers "How do I reset my password?" correctly from an uploaded PDF, citing the source.

**Interview angle:** "Why RAG instead of fine-tuning?" Cheaper, updates instantly when docs change, and answers can cite sources. "Why pgvector instead of Pinecone?" One database to run, transactions with your business data, good enough up to millions of vectors; a dedicated vector DB is the next step at bigger scale. "How do you stop hallucinations?" Grounding with RAG, a strict system prompt, a similarity threshold, and "I don't know" when nothing relevant is retrieved.

## Phase 4 — AI agents: tool calling, MCP, guardrails, evals

Goal: move from "AI that answers" to "AI that acts". This is the part most Java developers have not done yet, and the part closest to Agentforce.

**Build the Support Agent:**

1. **Tool calling.** Expose Java methods to the model with `@Tool`: `getOrderStatus(orderId)`, `createTicket(...)`, `escalateToHuman(ticketId, reason)`, `issueRefund(orderId, amount)`. The model decides which to call; Spring AI runs them and feeds results back.
   - Learn: how the tool-call loop works, `@ToolParam` descriptions, returning errors the model can recover from, passing `ToolContext` (tenant, user) securely instead of trusting the model.
2. **Human-in-the-loop.** Risky tools (refunds above a limit) do not execute directly; they create an approval request an agent clicks in the dashboard.
3. **MCP (Model Context Protocol).** Build an **MCP server** with the Spring AI MCP starter that exposes SupportPilot's tools (search tickets, KB lookup), so any MCP client can use them. Then build an **MCP client** in SupportPilot that consumes an external MCP server (for example a mock "orders" service).
   - Learn: why MCP is becoming the standard plug for agent tools, transports (stdio vs streamable HTTP), securing MCP servers with OAuth.
4. **Guardrails.** Input checks (prompt-injection patterns, PII masking before text reaches the LLM), output checks (no leaked internal data, structured output validated), a custom Advisor that blocks or rewrites unsafe responses, per-tenant rate limits.
5. **Evaluations.** A test set of 30–50 real questions with expected answers. Run them in CI with Spring AI's evaluators (relevancy, fact-checking) and track the score whenever you change a prompt or model.
6. **Agent patterns.** Implement a router (classify intent → send to billing/tech/general agent) and an evaluator–optimizer loop for reply drafts. Keep an eye on the Spring AI Agents project (announced as experimental for late 2026) for newer agent APIs.

**Done when:** a customer can say "Where is order 1234? It's late, I want a refund", and the agent checks the order, creates a ticket, and raises a refund approval, all logged and traceable.

**Interview angle:** "How do you stop the agent doing something dangerous?" Least-privilege tools, tenant context from the server not the prompt, approval steps, guardrail advisors, audit logs. "How do you know a prompt change didn't make it worse?" An eval suite in CI. "What is MCP and why use it?" A standard protocol so tools are written once and used by any agent or client.

## Phase 5 — Scaling: modules, microservices, Kafka, Redis, observability

Goal: handle 100x the load and fail gracefully. First measure (load test with k6 or Gatling), then fix the actual bottleneck. This order is the story interviewers want to hear.

**Step 1 — Modular monolith first.** Restructure packages into modules (`tickets`, `ai`, `knowledge`, `notifications`) with **Spring Modulith**, which checks that modules don't reach into each other's internals and lets them talk through events. Splitting a clean modular monolith is easy; splitting a tangled one is not.

**Step 2 — Extract services where there is a real reason:**

- **ticket-service** — core CRUD, owns the tickets database.
- **ai-service** — Spring AI chat, agent and RAG. Separate because it is slow, expensive and scales differently.
- **ingestion-service** — reads uploaded docs, chunks and embeds them into pgvector. Separate because it is batch, CPU and token heavy.
- **notification-service** — email/Slack/webhooks.
- **api-gateway** — Spring Cloud Gateway: routing, auth check, rate limiting.
- **Auth** — Keycloak as the OAuth2/OIDC server instead of hand-rolled JWT.

**Target architecture:**

```mermaid
flowchart TB
    C[Clients: web app, chat widget, MCP clients] --> G[API Gateway<br/>Spring Cloud Gateway, auth, rate limits]
    G --> T[ticket-service<br/>tickets, tenants]
    G --> A[ai-service<br/>Spring AI: chat, RAG, agent, tools, MCP]
    T <--> K[(Kafka: TicketCreated, TicketClassified, DocumentUploaded via outbox)]
    A <--> K
    I[ingestion-service<br/>chunks + embeds docs] <--> K
    N[notifications<br/>email, Slack, webhooks] <--> K
    subgraph Shared platform
      P[(PostgreSQL + pgvector)]
      R[(Redis: cache, limits)]
      L[LLM provider]
      KC[Keycloak: OAuth2 / OIDC]
      O[Observability: OTel, Grafana]
    end
```

The gateway calls ticket-service and ai-service directly; everything slow or optional (classification, ingestion, notifications) happens through Kafka events, so slow AI never blocks ticket creation.

**Learn and use:**

- **Kafka:** `TicketCreated` event → ai-service classifies it asynchronously → `TicketClassified` event → ticket-service updates it. Topics, partitions (key by `tenantId` for ordering), consumer groups, retries and dead-letter topics, idempotent consumers.
- **Transactional outbox pattern** so a DB write and its event never get out of sync.
- **Redis:** `@Cacheable` for hot reads, rate limiting per tenant, and a **semantic cache** for LLM answers (same question → cached answer, saves tokens and seconds).
- **Resilience4j:** circuit breaker, retry, timeout and bulkhead around LLM and inter-service calls.
- Service-to-service calls with Spring's declarative HTTP interface clients (`@HttpExchange`).
- **Observability:** Micrometer metrics → Prometheus → Grafana dashboards; distributed tracing with OpenTelemetry (one trace from gateway through Kafka to the LLM call); structured JSON logs with trace IDs; alerts on error rate, latency and token spend.
- Virtual threads switched on (`spring.threads.virtual.enabled=true`) for blocking I/O like LLM calls.

**Done when:** a k6 test of 500 concurrent users stays within your latency target, killing ai-service does not break ticket creation (tickets still save; classification catches up later), and you can follow one request across services in a trace.

**Interview angle:** "Why not microservices from day one?" Distributed systems cost a lot (network failures, data consistency, ops); you split only where scaling or team boundaries justify it. "Why Kafka over REST between services?" Decoupling, absorbing spikes, and replay. "How do you keep data consistent across services?" Outbox + idempotent consumers, eventual consistency, sagas for multi-step flows.

## Phase 6 — Production: Docker, Kubernetes, CI/CD, cloud

Goal: a deployed system with a demo you can show.

**Learn and use:**

- **Containers:** build images with Spring Boot buildpacks (`./mvnw spring-boot:build-image`) or a multi-stage Dockerfile; small images, non-root user. One `compose.yaml` that starts the whole system locally (works with Docker or Podman).
- **Kubernetes** (kind or minikube locally, then a managed cluster): Deployments, Services, ConfigMaps, Secrets, liveness/readiness probes wired to Actuator, Horizontal Pod Autoscaler on CPU or Kafka lag. Package with Helm.
- **CI/CD with GitHub Actions:** on every PR run build, unit + Testcontainers tests, AI eval suite, static analysis (SonarCloud or SpotBugs), dependency scan; on merge build and push the image and deploy.
- **Secrets:** API keys in Kubernetes Secrets or a cloud secret manager, never in Git.
- **Startup performance (optional, good talking point):** GraalVM native image or the JVM AOT cache in Java 25 for faster startup and lower memory.
- **Cloud:** deploy to AWS (EKS or ECS + RDS Postgres + MSK/Confluent Kafka + ElastiCache) or a cheaper option like a single VM for the demo. Keep the cost low; turn it off when not demoing.
- A small React or Thymeleaf front end so the demo is visual (optional; the backend is the point).

**Done when:** a push to `main` ships automatically, the README has an architecture diagram, setup steps and a demo, and you can show a Grafana dashboard during an interview.

**Interview angle:** "How do you deploy with zero downtime?" Rolling updates + readiness probes + backward-compatible Flyway migrations. "How does it scale?" Stateless services behind a load balancer, HPA, Kafka partitions as the unit of parallelism, Redis for shared state.

## Interview cheat sheet

For every technology, be ready with three things: the problem it solved in SupportPilot, the alternative you considered, and its cost.

| Technology | Problem it solved | Alternative considered | Trade-off / cost |
| --- | --- | --- | --- |
| Spring Boot | Fast setup, auto-config, production features (Actuator, security) | Quarkus, Micronaut | Slower startup and more memory; fixed with AOT / native if needed |
| Spring AI | One portable API for LLMs, embeddings, vector stores, tools, MCP | LangChain4j, calling provider SDKs directly | Younger project, APIs changed between versions |
| PostgreSQL | Relational data with transactions | MySQL, MongoDB | Needs schema design and migrations |
| pgvector | Vector search next to business data | Pinecone, Qdrant, Elasticsearch | Less tuned at very large scale |
| Flyway | Versioned, reviewable schema changes | Liquibase, `ddl-auto` | Migrations must stay backward compatible |
| JWT / OAuth2 + Keycloak | Stateless auth that scales horizontally | Server sessions | Token revocation is harder |
| Kafka | Async, decoupled, replayable events; absorbs spikes | RabbitMQ, REST calls | Operational complexity; eventual consistency |
| Redis | Caching, rate limits, semantic LLM cache | Caffeine (in-process) | Another system to run; cache invalidation |
| Resilience4j | Stops slow LLM or service calls cascading | Manual try/retry | Tuning thresholds needs real metrics |
| Testcontainers | Tests against real Postgres/Kafka | H2, mocks | Slower tests; needs a container runtime in CI |
| OpenTelemetry + Grafana | One trace across services and the LLM call | Logs only | Storage and setup cost |
| Kubernetes | Self-healing, autoscaling deployments | VMs, ECS, PaaS | Steep learning curve; overkill for tiny apps |

**How to tell the story (2 minutes):**

1. **Problem:** support teams drown in repetitive tickets.
2. **What I built:** a multi-tenant support platform where an AI agent answers from each company's docs and takes safe actions.
3. **How it evolved:** monolith → secured and tested → AI features → agent with tools and MCP → event-driven services → deployed on Kubernetes.
4. **One hard problem:** pick one you really hit (for example, slow LLM calls blocking threads, fixed with async Kafka + virtual threads + circuit breakers) and give numbers before and after.
5. **What I'd do next:** e.g. schema-per-tenant isolation, dedicated vector DB, fine-grained cost controls.

Keep `docs/DECISIONS.md` (architecture decision records) up to date: one short entry per choice above. Writing it is the best interview prep there is.

## Schedule, repo setup and how to learn each phase

**Weekly rhythm alongside the 26-week DSA / system design plan (about 9–10 hours of project work a week):**

| Slot | Time | What |
| --- | --- | --- |
| Weekdays (Mon–Thu) | 1 hr DSA + 30 min reading | Docs or one concept for the current phase |
| Friday | 1 hr | Update `docs/DECISIONS.md` + `docs/LEARNING.md` |
| Saturday | 3–4 hrs | Build the week's steps |
| Sunday | 2–3 hrs | Tests, refactor, commit; tie it to a system design topic |

Pair the system design topics with the phases: caching week → add Redis; message queues week → add Kafka. Each topic then has working code behind it.

**Repo setup:**

- Start as a single Maven project; in Phase 5 convert to a multi-module build (`ticket-service`, `ai-service`, `ingestion-service`, `notification-service`, `gateway`, `common`).
- Tag each phase (`v0-cli`, `v1-rest`, `v2-secure`, `v3-ai`, `v4-agent`, `v5-scale`, `v6-prod`) so the evolution is visible.
- `README.md` with an architecture diagram per phase, `docs/DECISIONS.md`, `compose.yaml`, and a Bruno or Postman collection.
- Small, meaningful commits — it shows professional habits.
- Where the repo lives (company GitHub, personal GitHub, or local only) depends on your company's policy; see the setup section in STEPS.md.

**How to learn each phase (practical loop):**

1. Read the official reference section for the feature (Spring Boot, Spring AI docs) for 20–30 minutes.
2. Build the smallest working version in SupportPilot.
3. Break it on purpose (wrong config, DB down, LLM timeout) and read the error.
4. Write a test for it.
5. Explain it out loud in 2 minutes, as if in an interview, and note the gaps.

**Good resources:** the official Spring Boot and Spring AI reference docs, the Spring AI examples repo on GitHub, Josh Long's "Bootiful" talks and Dan Vega's videos on YouTube, Baeldung for specific how-tos, and the book *Spring AI in Action* (Craig Walls) if you prefer a book.

**After SupportPilot (optional second projects, smaller):**

- **DocuMind:** a document Q&A service with GraalVM native image and hybrid (keyword + vector) search — shows depth in RAG.
- **Agent-ready internal tools via MCP:** an MCP server exposing Jira/GitHub-style data — shows agent integration skills relevant to FDE roles.

## Sources

- [Spring Boot 4.0.0 available now](https://spring.io/blog/2025/11/20/spring-boot-4-0-0-available-now/)
- [Spring Boot 4.0 release notes](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.0-Release-Notes)
- [Spring Boot 4.1 system requirements](https://docs.spring.io/spring-boot/4.1/system-requirements.html)
- [InfoQ: Spring Framework 7 and Spring Boot 4](https://www.infoq.com/news/2025/11/spring-7-spring-boot-4)
- [Spring AI 2.0.1 available now](https://spring.io/blog/2026/08/21/spring-ai-2-0-1-available-now)
- [Spring AI 2.1.0-M1 (Spring AI Agents plans)](https://spring.io/blog/2026/09/25/spring-ai-2-1-0-M1-available-now/)
- [Spring AI reference docs](https://docs.spring.io/spring-ai/reference/)

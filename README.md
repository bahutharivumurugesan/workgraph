# Workgraph
### Workflow Orchestration Engine

Workgraph is a backend-focused software engineering project for defining, validating, scheduling, and observing dependency-driven workflows.

The repository is intentionally structured around engineering fundamentals: graph algorithms, API design, persistence, testing, concurrency, reliability, and operational visibility.

**Repository name:** `workgraph`  
**Project status:** Foundation release (workflow definition and DAG validation). Execution workers and distributed reliability are planned milestones, not claimed as completed features.

## Why this project

Workgraph models a common product-engineering problem: a workflow consists of tasks, and some tasks can begin only after their dependencies finish. The system validates these dependencies and provides an API for managing workflow definitions.

The project is designed to grow into a small workflow platform while keeping each stage testable and explainable.

## Current capabilities

- Create and retrieve workflow definitions through a REST API.
- Validate task identifiers and dependency references.
- Detect dependency cycles using Kahn's topological-sort algorithm.
- Persist workflow definitions in PostgreSQL.
- Return consistent API error responses.
- Unit tests for valid graphs and invalid dependency structures.
- Minimal React dashboard starter.

## Planned capabilities

- Bounded worker pool and task scheduler.
- Task state machine and execution history.
- Retry policies, timeouts, and exponential backoff.
- Idempotency and safe duplicate-delivery handling.
- Real-time execution events and operational metrics.
- Containerized deployment and CI/CD hardening.

## Technology

| Area | Stack |
|---|---|
| Backend | Java 21, Spring Boot 3 |
| API | REST, JSON |
| Persistence | PostgreSQL, Spring Data JPA |
| Frontend | React, TypeScript, Vite |
| Testing | JUnit 5, Spring Boot Test |
| Local infrastructure | Docker Compose |
| CI | GitHub Actions |

## Repository structure

```text
workgraph/
├── backend/
│   ├── src/main/java/com/workgraph/
│   │   ├── common/
│   │   └── workflow/
│   ├── src/main/resources/
│   └── src/test/java/
├── frontend/
├── docs/
├── .github/workflows/
├── docker-compose.yml
├── .editorconfig
├── .gitignore
└── LICENSE
```

## Run locally

### Requirements

- JDK 21
- Maven 3.9+
- Node.js 20+
- Docker Desktop

### 1. Start PostgreSQL

```bash
docker compose up -d postgres
```

### 2. Start the backend

```bash
cd backend
mvn spring-boot:run
```

API base URL: `http://localhost:8080`

### 3. Run backend tests

```bash
cd backend
mvn test
```

### 4. Start the frontend

```bash
cd frontend
npm install
npm run dev
```

Frontend URL: `http://localhost:5173`

## API

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/v1/workflows` | Create a workflow |
| `GET` | `/api/v1/workflows` | List workflows |
| `GET` | `/api/v1/workflows/{id}` | Get a workflow |

### Example request

```json
{
  "name": "Customer onboarding",
  "description": "Prepare a new customer account",
  "tasks": [
    { "id": "validate", "name": "Validate customer", "dependsOn": [] },
    { "id": "enrich", "name": "Enrich profile", "dependsOn": ["validate"] },
    { "id": "notify", "name": "Send notification", "dependsOn": ["enrich"] }
  ]
}
```

## Engineering standards

- Keep controllers thin; put business rules in services.
- Validate all external input at the API boundary.
- Make workflow graph validation deterministic and independently testable.
- Add tests for both success paths and failure paths.
- Never claim throughput, latency, or reliability figures without reproducible measurements.
- Document trade-offs and design decisions in `docs/`.

## Roadmap

See [`docs/ROADMAP.md`](docs/ROADMAP.md) for milestones and acceptance criteria.

## Portfolio note

For placement use, add measured results only after running repeatable tests. A strong project explanation should cover graph validation, API contracts, persistence decisions, concurrency design, failure handling, and trade-offs.

## License

MIT. See [`LICENSE`](LICENSE).

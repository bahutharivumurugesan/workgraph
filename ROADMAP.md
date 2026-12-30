# Engineering Roadmap

## Milestone 1 — Workflow definition (current)

- [x] REST API for create/list/get
- [x] Request validation
- [x] DAG validation with cycle detection
- [x] PostgreSQL persistence
- [x] Unit tests for graph validation
- [x] Minimal dashboard shell

**Acceptance:** invalid graphs are rejected before persistence; valid workflows can be created and retrieved.

## Milestone 2 — Execution engine

- [ ] Define workflow and task state machines
- [ ] Implement topological ready-task scheduling
- [ ] Add bounded worker pool
- [ ] Persist task attempts and execution timestamps
- [ ] Prevent a task from running before all dependencies succeed

**Acceptance:** independent tasks can run concurrently while dependency constraints are preserved.

## Milestone 3 — Reliability

- [ ] Configurable retry policy
- [ ] Exponential backoff with jitter
- [ ] Per-task timeout
- [ ] Idempotency key and duplicate-delivery protection
- [ ] Worker heartbeat and stale-task recovery
- [ ] Dead-letter handling for exhausted retries

**Acceptance:** controlled failure-injection tests demonstrate expected recovery behavior.

## Milestone 4 — Observability

- [ ] Workflow execution timeline
- [ ] Structured logs with correlation IDs
- [ ] Queue depth and task duration metrics
- [ ] Real-time event stream
- [ ] Execution detail view in frontend

**Acceptance:** a user can inspect a workflow run and understand what happened to each task.

## Milestone 5 — Production readiness

- [ ] Docker images for services
- [ ] CI test and build pipeline
- [ ] Database migrations (Flyway)
- [ ] Authentication and authorization
- [ ] Rate limiting and request-size limits
- [ ] Load tests with documented environment and methodology
- [ ] Cloud deployment and operational runbook

**Acceptance:** reproducible deployment, automated checks, documented limitations, and measured performance.

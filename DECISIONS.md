# Architecture Decision Records

## ADR-001: Validate the dependency graph before persistence

**Decision:** Reject malformed workflow graphs in the service layer before saving.

**Reasoning:** Invalid dependency definitions should never become persisted workflow records. Keeping validation independent makes the algorithm easy to unit test.

**Trade-off:** Validation currently runs synchronously during workflow creation. This is appropriate for the foundation milestone; large workflow limits and request-size protections should be added before production use.

## ADR-002: Use Kahn's algorithm for cycle detection

**Decision:** Use a queue-based topological traversal.

**Reasoning:** It has `O(V + E)` time complexity and naturally detects cycles when fewer than V nodes can be visited.

## ADR-003: Store task definitions as JSON text in the initial schema

**Decision:** Store the task definition list as JSON text in the workflow row for the foundation release.

**Reasoning:** This keeps the first persistence model small while the task schema is still evolving.

**Trade-off:** Querying individual task attributes in SQL is limited. Once execution state is introduced, workflow definitions and task execution records should be separated into normalized tables with explicit migrations.

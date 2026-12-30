# Architecture

## Current foundation

```text
Browser / API client
        |
        v
WorkflowController
        |
        v
WorkflowService ------> WorkflowGraphValidator
        |
        v
WorkflowRepository
        |
        v
    PostgreSQL
```

## Request lifecycle

1. The controller receives and validates the request shape.
2. The service invokes `WorkflowGraphValidator`.
3. The validator checks unique task IDs, known dependencies, self-dependencies, duplicate dependencies, and cycles.
4. The service serializes the validated task definitions and persists the workflow.
5. The API returns the saved workflow representation.

## DAG validation

A workflow is represented as a directed graph where an edge `A -> B` means task B depends on task A.

Kahn's algorithm is used:
- Calculate each task's incoming-edge count (indegree).
- Add all zero-indegree tasks to a queue.
- Repeatedly remove a ready task and decrement the indegree of its dependants.
- If every task is visited, the graph is acyclic; otherwise, it contains a cycle.

Time complexity: `O(V + E)`  
Space complexity: `O(V + E)`

## Next architecture evolution

```text
API
 |
 v
Workflow Service ---> PostgreSQL
 |
 v
Scheduler ---> Ready Task Queue ---> Worker Pool
                                  |       |       |
                                  v       v       v
                                Worker  Worker  Worker
                                  |
                                  v
                         Execution State Store
                                  |
                                  v
                         Events / Observability
```

Before implementing distributed workers, define task state transitions, duplicate-delivery semantics, retry boundaries, and worker lease/heartbeat behavior.

package com.workgraph.workflow.service;

import com.workgraph.workflow.api.CreateWorkflowRequest.TaskRequest;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class WorkflowGraphValidatorTest {
    private final WorkflowGraphValidator validator = new WorkflowGraphValidator();

    @Test
    void acceptsValidDag() {
        var tasks = List.of(
                new TaskRequest("fetch", "Fetch data", List.of()),
                new TaskRequest("clean", "Clean data", List.of("fetch")),
                new TaskRequest("report", "Build report", List.of("clean")));
        assertDoesNotThrow(() -> validator.validate(tasks));
    }

    @Test
    void rejectsUnknownDependency() {
        var tasks = List.of(new TaskRequest("report", "Build report", List.of("missing")));
        assertThrows(IllegalArgumentException.class, () -> validator.validate(tasks));
    }

    @Test
    void rejectsDuplicateTaskIds() {
        var tasks = List.of(
                new TaskRequest("task", "First", List.of()),
                new TaskRequest("task", "Second", List.of()));
        assertThrows(IllegalArgumentException.class, () -> validator.validate(tasks));
    }

    @Test
    void rejectsDependencyCycle() {
        var tasks = List.of(
                new TaskRequest("a", "Task A", List.of("c")),
                new TaskRequest("b", "Task B", List.of("a")),
                new TaskRequest("c", "Task C", List.of("b")));
        assertThrows(IllegalArgumentException.class, () -> validator.validate(tasks));
    }

    @Test
    void rejectsSelfDependency() {
        var tasks = List.of(new TaskRequest("a", "Task A", List.of("a")));
        assertThrows(IllegalArgumentException.class, () -> validator.validate(tasks));
    }

    @Test
    void rejectsDuplicateDependencies() {
        var tasks = List.of(new TaskRequest("a", "Task A", List.of()),
                new TaskRequest("b", "Task B", List.of("a", "a")));
        assertThrows(IllegalArgumentException.class, () -> validator.validate(tasks));
    }
}

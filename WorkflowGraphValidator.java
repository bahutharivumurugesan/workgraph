package com.workgraph.workflow.service;

import com.workgraph.workflow.api.CreateWorkflowRequest.TaskRequest;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class WorkflowGraphValidator {

    /**
     * Validates a workflow DAG in O(V + E) time using Kahn's algorithm.
     */
    public void validate(List<TaskRequest> tasks) {
        Map<String, TaskRequest> byId = new LinkedHashMap<>();

        for (TaskRequest task : tasks) {
            if (byId.putIfAbsent(task.id(), task) != null) {
                throw new IllegalArgumentException("Duplicate task id: " + task.id());
            }
        }

        Map<String, Integer> indegree = new HashMap<>();
        Map<String, List<String>> outgoing = new HashMap<>();
        byId.keySet().forEach(id -> {
            indegree.put(id, 0);
            outgoing.put(id, new ArrayList<>());
        });

        for (TaskRequest task : tasks) {
            List<String> dependencies = task.dependsOn() == null ? List.of() : task.dependsOn();
            Set<String> seen = new HashSet<>();

            for (String dependency : dependencies) {
                if (!byId.containsKey(dependency)) {
                    throw new IllegalArgumentException(
                            "Task '%s' depends on unknown task '%s'".formatted(task.id(), dependency));
                }
                if (task.id().equals(dependency)) {
                    throw new IllegalArgumentException("Task '%s' cannot depend on itself".formatted(task.id()));
                }
                if (!seen.add(dependency)) {
                    throw new IllegalArgumentException(
                            "Task '%s' contains duplicate dependency '%s'".formatted(task.id(), dependency));
                }
                indegree.compute(task.id(), (ignored, value) -> value + 1);
                outgoing.get(dependency).add(task.id());
            }
        }

        Queue<String> ready = new ArrayDeque<>();
        indegree.forEach((id, degree) -> {
            if (degree == 0) ready.add(id);
        });

        int visited = 0;
        while (!ready.isEmpty()) {
            String current = ready.remove();
            visited++;
            for (String next : outgoing.get(current)) {
                int remaining = indegree.compute(next, (ignored, degree) -> degree - 1);
                if (remaining == 0) ready.add(next);
            }
        }

        if (visited != byId.size()) {
            throw new IllegalArgumentException("Workflow dependencies contain a cycle");
        }
    }
}

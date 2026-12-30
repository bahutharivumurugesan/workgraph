package com.workgraph.workflow.api;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record WorkflowResponse(
        UUID id,
        String name,
        String description,
        List<TaskResponse> tasks,
        Instant createdAt
) {
    public record TaskResponse(String id, String name, List<String> dependsOn) {}
}

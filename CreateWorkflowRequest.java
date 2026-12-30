package com.workgraph.workflow.api;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.List;

public record CreateWorkflowRequest(
        @NotBlank @Size(max = 120) String name,
        @Size(max = 1000) String description,
        @NotEmpty @Valid List<TaskRequest> tasks
) {
    public record TaskRequest(
            @NotBlank @Size(max = 80) String id,
            @NotBlank @Size(max = 120) String name,
            List<@NotBlank String> dependsOn
    ) {}
}

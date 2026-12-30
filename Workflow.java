package com.workgraph.workflow.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "workflows")
public class Workflow {
    @Id
    private UUID id;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(length = 1000)
    private String description;

    @Column(nullable = false, columnDefinition = "text")
    private String tasksJson;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    protected Workflow() {}

    public Workflow(UUID id, String name, String description, String tasksJson) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.tasksJson = tasksJson;
        this.createdAt = Instant.now();
    }

    public UUID getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getTasksJson() { return tasksJson; }
    public Instant getCreatedAt() { return createdAt; }
}

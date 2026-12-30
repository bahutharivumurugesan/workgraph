package com.workgraph.workflow.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.workgraph.workflow.api.CreateWorkflowRequest;
import com.workgraph.workflow.api.WorkflowResponse;
import com.workgraph.workflow.domain.Workflow;
import com.workgraph.workflow.repository.WorkflowRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class WorkflowService {
    private final WorkflowRepository repository;
    private final WorkflowGraphValidator validator;
    private final ObjectMapper objectMapper;

    public WorkflowService(
            WorkflowRepository repository,
            WorkflowGraphValidator validator,
            ObjectMapper objectMapper) {
        this.repository = repository;
        this.validator = validator;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public WorkflowResponse create(CreateWorkflowRequest request) {
        validator.validate(request.tasks());
        String tasksJson = writeTasks(request.tasks());
        Workflow saved = repository.save(new Workflow(
                UUID.randomUUID(), request.name(), request.description(), tasksJson));
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<WorkflowResponse> findAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public WorkflowResponse findById(UUID id) {
        return repository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new WorkflowNotFoundException(id));
    }

    private String writeTasks(List<CreateWorkflowRequest.TaskRequest> tasks) {
        try {
            return objectMapper.writeValueAsString(tasks);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Unable to serialize workflow tasks", exception);
        }
    }

    private WorkflowResponse toResponse(Workflow workflow) {
        try {
            List<CreateWorkflowRequest.TaskRequest> tasks = objectMapper.readValue(
                    workflow.getTasksJson(),
                    new TypeReference<>() {});
            var responseTasks = tasks.stream()
                    .map(task -> new WorkflowResponse.TaskResponse(
                            task.id(), task.name(),
                            task.dependsOn() == null ? List.of() : task.dependsOn()))
                    .toList();
            return new WorkflowResponse(
                    workflow.getId(), workflow.getName(), workflow.getDescription(),
                    responseTasks, workflow.getCreatedAt());
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Stored workflow data is invalid", exception);
        }
    }
}

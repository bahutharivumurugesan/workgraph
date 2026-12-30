package com.workgraph.workflow.api;

import com.workgraph.workflow.service.WorkflowService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/workflows")
public class WorkflowController {
    private final WorkflowService service;

    public WorkflowController(WorkflowService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public WorkflowResponse create(@Valid @RequestBody CreateWorkflowRequest request) {
        return service.create(request);
    }

    @GetMapping
    public List<WorkflowResponse> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public WorkflowResponse findById(@PathVariable UUID id) {
        return service.findById(id);
    }
}

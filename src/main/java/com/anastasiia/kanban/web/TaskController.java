package com.anastasiia.kanban.web;

import com.anastasiia.kanban.domain.Task;
import com.anastasiia.kanban.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService service;

    public TaskController(TaskService service) {
        this.service = service;
    }

    @GetMapping
    public List<TaskResponse> list(@RequestParam(required = false) String tag,
                                   @RequestParam(required = false) String q) {
        List<Task> tasks;
        if (tag != null) {
            tasks = service.byTag(tag);
        } else if (q != null) {
            tasks = service.searchByTitle(q);
        } else {
            tasks = service.findAll();
        }
        return toResponses(tasks);
    }

    @GetMapping("/overdue")
    public List<TaskResponse> overdue() {
        return toResponses(service.overdue());
    }

    @GetMapping("/{id}")
    public TaskResponse get(@PathVariable UUID id) {
        return toResponse(service.get(id));
    }

    @PostMapping
    public ResponseEntity<TaskResponse> create(@Valid @RequestBody CreateTaskRequest request) {
        Task task = service.create(request.title(), request.priority(),
                request.deadline(), request.tagsOrEmpty());
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(task.id())
                .toUri();
        return ResponseEntity.created(location).body(toResponse(task));
    }

    @PatchMapping("/{id}/status")
    public TaskResponse move(@PathVariable UUID id, @Valid @RequestBody MoveTaskRequest request) {
        return toResponse(service.move(id, request.status()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        service.delete(id);
    }

    private TaskResponse toResponse(Task task) {
        return TaskResponse.from(task, service.today());
    }

    private List<TaskResponse> toResponses(List<Task> tasks) {
        return tasks.stream().map(this::toResponse).toList();
    }
}

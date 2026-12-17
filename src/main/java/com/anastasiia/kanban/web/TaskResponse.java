package com.anastasiia.kanban.web;

import com.anastasiia.kanban.domain.Priority;
import com.anastasiia.kanban.domain.Status;
import com.anastasiia.kanban.domain.Task;

import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

public record TaskResponse(
        UUID id,
        String title,
        Status status,
        Priority priority,
        LocalDate deadline,
        Set<String> tags,
        boolean overdue
) {
    static TaskResponse from(Task task, LocalDate today) {
        return new TaskResponse(task.id(), task.title(), task.status(), task.priority(),
                task.deadline(), task.tags(), task.isOverdue(today));
    }
}

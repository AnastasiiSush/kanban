package com.anastasiia.kanban.domain;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;
import java.util.Set;


public record Task(
        UUID id,
        String title,
        Status status,
        Priority priority,
        LocalDate deadline,
        Set<String> tags
) {
    public Task{
        Objects.requireNonNull(id, "id is requiered");
        Objects.requireNonNull(status, "status is requiered");
        Objects.requireNonNull(priority, "priority is requiered");
        Objects.requireNonNull(tags, "tags is requiered");
        if(title == null || title.isBlank())
            throw new IllegalArgumentException("Title is required");
        tags = Set.copyOf(tags);
    }
    public boolean isOverdue(LocalDate today){
        return deadline != null && deadline.isBefore(today) && status != Status.DONE;
    }
    public Task withStatus(Status newStatus){

        return new Task(id, title, newStatus, priority, deadline, tags);
    }
}

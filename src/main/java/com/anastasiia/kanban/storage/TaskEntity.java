package com.anastasiia.kanban.storage;

import com.anastasiia.kanban.domain.Priority;
import com.anastasiia.kanban.domain.Status;
import com.anastasiia.kanban.domain.Task;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "tasks")
public class TaskEntity {

    @Id
    private UUID id;

    @Column(insertable = false, updatable = false)
    private Long seq;

    @Column(nullable = false, length = 200)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Status status;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Priority priority;

    private LocalDate deadline;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "task_tags", joinColumns = @JoinColumn(name = "task_id"))
    @Column(name = "tag", length = 50)
    private Set<String> tags = new HashSet<>();

    protected TaskEntity() {

    }

    static TaskEntity fromDomain(Task task) {
        TaskEntity entity = new TaskEntity();
        entity.id = task.id();
        entity.title = task.title();
        entity.status = task.status();
        entity.priority = task.priority();
        entity.deadline = task.deadline();
        entity.tags = new HashSet<>(task.tags());
        return entity;
    }

    Task toDomain() {
        return new Task(id, title, status, priority, deadline, tags);
    }
}
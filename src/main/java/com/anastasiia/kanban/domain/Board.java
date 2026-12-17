package com.anastasiia.kanban.domain;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class Board {
    private final String name;
    private final Map<UUID, Task> tasks = new LinkedHashMap<>();

    public Board(String name) {
        this.name = name;
    }

    public String name() {
        return name;
    }

    public void add(Task task) {
        Objects.requireNonNull(task, "task must not be null");
        tasks.put(task.id(), task);
    }

    public Optional<Task> findById(UUID id) {
        return Optional.ofNullable(tasks.get(id));
    }

    public Task moveTo(UUID id, Status newStatus) {
        Task task = findById(id)
                .orElseThrow(() -> new NoSuchElementException("Task not found: " + id));
        Task moved = task.withStatus(newStatus);
        tasks.put(id, moved);
        return moved;
    }

    public boolean remove(UUID id) {
        return tasks.remove(id) != null;
    }

    public List<Task> all() {
        return List.copyOf(tasks.values());
    }

    public List<Task> overdue(LocalDate today) {
        return tasks.values().stream()
                .filter(task -> task.isOverdue(today))
                .toList();
    }

    public List<Task> byTag(String tag) {
        return tasks.values().stream()
                .filter(task -> task.tags().contains(tag))
                .toList();
    }

    public List<Task> searchByTitle(String text) {
        String query = text.toLowerCase();
        return tasks.values().stream()
                .filter(task -> task.title().toLowerCase().contains(query))
                .toList();
    }

    public Map<Status, List<Task>> byStatus() {
        return tasks.values().stream()
                .collect(Collectors.groupingBy(
                        Task::status,
                        () -> new EnumMap<>(Status.class),
                        Collectors.toList()));
    }

    public Map<Status, Long> countByStatus() {
        return tasks.values().stream()
                .collect(Collectors.groupingBy(
                        Task::status,
                        () -> new EnumMap<>(Status.class),
                        Collectors.counting()));
    }

    public List<Task> sortedByPriority() {
        return tasks.values().stream()
                .sorted(Comparator.comparing(Task::priority)
                        .thenComparing(Task::deadline,
                                Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();
    }
}

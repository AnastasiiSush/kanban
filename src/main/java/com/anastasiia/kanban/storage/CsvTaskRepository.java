package com.anastasiia.kanban.storage;

import com.anastasiia.kanban.domain.Priority;
import com.anastasiia.kanban.domain.Status;
import com.anastasiia.kanban.domain.Task;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class CsvTaskRepository implements TaskRepository {
    private static final String HEADER = "id;title;status;priority;deadline;tags";
    private static final String SEPARATOR = ";";
    private static final String TAG_SEPARATOR = ",";
    private final Path file;

    public CsvTaskRepository(Path file) {
        this.file = file;
    }

    @Override
    public List<Task> findAll() {
        if (Files.notExists(file)) {
            return List.of();
        }
        try {
            List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
            return lines.stream()
                    .skip(1)
                    .filter(line -> !line.isBlank())
                    .map(this::parseLine)
                    .toList();
        } catch (IOException e) {
            throw new StorageException("Cannot read tasks from " + file, e);
        }
    }

    @Override
    public void save(Task task) {
        List<Task> tasks = new ArrayList<>(findAll());
        int index = indexOf(tasks, task.id());
        if (index >= 0) {
            tasks.set(index, task);
        } else {
            tasks.add(task);
        }
        writeAll(tasks);
    }

    @Override
    public void deleteById(UUID id) {
        List<Task> tasks = new ArrayList<>(findAll());
        if (tasks.removeIf(task -> task.id().equals(id))) {
            writeAll(tasks);
        }
    }

    private static int indexOf(List<Task> tasks, UUID id) {
        for (int i = 0; i < tasks.size(); i++) {
            if (tasks.get(i).id().equals(id)) {
                return i;
            }
        }
        return -1;
    }

    private void writeAll(List<Task> tasks) {
        List<String> lines = new ArrayList<>();
        lines.add(HEADER);
        for (Task task : tasks) {
            lines.add(toLine(task));
        }
        try {
            Files.write(file, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new StorageException("Cannot write tasks to " + file, e);
        }
    }


    private String toLine(Task task) {
        String deadline = task.deadline() == null ? "" : task.deadline().toString();
        String tags = String.join(TAG_SEPARATOR, task.tags());
        return String.join(SEPARATOR,
                task.id().toString(),
                task.title(),
                task.status().name(),
                task.priority().name(),
                deadline,
                tags);
    }

    private Task parseLine(String line) {
        String[] parts = line.split(SEPARATOR, -1);
        if (parts.length != 6) {
            throw new IllegalArgumentException("Invalid line in " + file + ": " + line);
        }
        UUID id = UUID.fromString(parts[0]);
        String title = parts[1];
        Status status = Status.valueOf(parts[2]);
        Priority priority = Priority.valueOf(parts[3]);
        LocalDate deadline = parts[4].isEmpty() ? null : LocalDate.parse(parts[4]);
        Set<String> tags = parts[5].isEmpty() ? Set.of() : Set.of(parts[5].split(TAG_SEPARATOR));
        return new Task(id, title, status, priority, deadline, tags);
    }
}

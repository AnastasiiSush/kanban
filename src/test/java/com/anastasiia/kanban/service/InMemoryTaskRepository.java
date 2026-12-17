package com.anastasiia.kanban.service;

import com.anastasiia.kanban.domain.Task;
import com.anastasiia.kanban.storage.TaskRepository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

class InMemoryTaskRepository implements TaskRepository {

    private final Map<UUID, Task> store = new LinkedHashMap<>();
    private int writeCount = 0;

    @Override
    public List<Task> findAll() {
        return List.copyOf(store.values());
    }

    @Override
    public void save(Task task) {
        store.put(task.id(), task);
        writeCount++;
    }

    @Override
    public void deleteById(UUID id) {
        store.remove(id);
        writeCount++;
    }

    int writeCount() {
        return writeCount;
    }
}
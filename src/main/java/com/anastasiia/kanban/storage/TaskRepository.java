package com.anastasiia.kanban.storage;

import com.anastasiia.kanban.domain.Task;
import java.util.List;
import java.util.UUID;

public interface TaskRepository {
    List<Task> findAll();
    void save(Task task);
    void deleteById (UUID id);
}

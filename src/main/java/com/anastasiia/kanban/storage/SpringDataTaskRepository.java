package com.anastasiia.kanban.storage;

import com.anastasiia.kanban.domain.Task;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public class SpringDataTaskRepository implements TaskRepository {

    private final TaskEntityRepository entities;

    public SpringDataTaskRepository(TaskEntityRepository entities) {
        this.entities = entities;
    }

    @Override
    public List<Task> findAll() {
        return entities.findAll(Sort.by("seq")).stream()
                .map(TaskEntity::toDomain)
                .toList();
    }

    @Override
    public void save(Task task) {
        entities.save(TaskEntity.fromDomain(task));
    }

    @Override
    public void deleteById(UUID id) {
        entities.deleteById(id);
    }
}
package com.anastasiia.kanban.storage;

import com.anastasiia.kanban.domain.Priority;
import com.anastasiia.kanban.domain.Status;
import com.anastasiia.kanban.domain.Task;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

abstract class TaskRepositoryContractTest {

    protected abstract TaskRepository createRepository();

    private TaskRepository repository;

    private final Task full = new Task(UUID.randomUUID(), "Квартальний звіт", Status.IN_PROGRESS,
            Priority.HIGH, LocalDate.of(2026, 12, 31), Set.of("робота", "терміново"));
    private final Task minimal = new Task(UUID.randomUUID(), "Купити хліб", Status.TODO,
            Priority.LOW, null, Set.of());

    @BeforeEach
    void setUpRepository() {
        repository = createRepository();
    }

    @Test
    void newRepositoryIsEmpty() {
        assertThat(repository.findAll()).isEmpty();
    }

    @Test
    void savedTasksCanBeLoadedBackInOrder() {
        repository.save(full);
        repository.save(minimal);

        assertThat(repository.findAll()).containsExactly(full, minimal);
    }

    @Test
    void savingExistingTaskUpdatesItInPlace() {
        repository.save(full);
        repository.save(minimal);

        Task moved = full.withStatus(Status.DONE);
        repository.save(moved);

        assertThat(repository.findAll()).containsExactly(moved, minimal);
    }

    @Test
    void savingTaskWithChangedTagsReplacesTags() {
        repository.save(full);

        Task retagged = new Task(full.id(), full.title(), full.status(), full.priority(),
                full.deadline(), Set.of("нове"));
        repository.save(retagged);

        assertThat(repository.findAll()).singleElement()
                .extracting(Task::tags)
                .isEqualTo(Set.of("нове"));
    }

    @Test
    void deletedTaskIsGone() {
        repository.save(full);
        repository.save(minimal);

        repository.deleteById(full.id());

        assertThat(repository.findAll()).containsExactly(minimal);
    }

    @Test
    void deletingUnknownIdDoesNothing() {
        repository.save(full);

        repository.deleteById(UUID.randomUUID());

        assertThat(repository.findAll()).containsExactly(full);
    }
}
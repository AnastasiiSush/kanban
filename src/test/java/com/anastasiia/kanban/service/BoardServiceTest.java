package com.anastasiia.kanban.service;

import com.anastasiia.kanban.domain.Board;
import com.anastasiia.kanban.domain.Priority;
import com.anastasiia.kanban.domain.Status;
import com.anastasiia.kanban.domain.Task;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

class BoardServiceTest {

    private InMemoryTaskRepository repository;
    private BoardService service;

    @BeforeEach
    void setUp() {
        repository = new InMemoryTaskRepository();
        service = new BoardService(new Board("Test"), repository);
    }

    @Test
    void createdTaskStartsInTodoAndIsSaved() {
        var task = service.createTask("Звіт", Priority.HIGH, null, Set.of("робота"));

        assertThat(task.status()).isEqualTo(Status.TODO);
        assertThat(service.allTasks()).containsExactly(task);
        assertThat(repository.findAll()).containsExactly(task);
    }

    @Test
    void movedTaskIsSavedWithNewStatus() {
        var task = service.createTask("Звіт", Priority.HIGH, null, Set.of());

        service.moveTask(task.id(), Status.DONE);

        assertThat(repository.findAll())
                .singleElement()
                .extracting(Task::status)
                .isEqualTo(Status.DONE);
    }

    @Test
    void deletedTaskIsRemovedFromStorage() {
        var task = service.createTask("Звіт", Priority.HIGH, null, Set.of());

        assertThat(service.deleteTask(task.id())).isTrue();
        assertThat(repository.findAll()).isEmpty();
    }

    @Test
    void deletingUnknownTaskDoesNotSave() {
        service.deleteTask(UUID.randomUUID());

        assertThat(repository.writeCount()).isZero();
    }
}
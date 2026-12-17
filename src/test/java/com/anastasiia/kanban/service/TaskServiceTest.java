package com.anastasiia.kanban.service;

import com.anastasiia.kanban.domain.Priority;
import com.anastasiia.kanban.domain.Status;
import com.anastasiia.kanban.domain.Task;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TaskServiceTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 6, 15);

    private final InMemoryTaskRepository repository = new InMemoryTaskRepository();
    private final Clock clock = Clock.fixed(TODAY.atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC);
    private final TaskService service = new TaskService(repository, clock, "Test board");

    @Test
    void createdTaskIsTodoAndSaved() {
        Task task = service.create("Report", Priority.HIGH, null, Set.of("work"));

        assertThat(task.status()).isEqualTo(Status.TODO);
        assertThat(repository.findAll()).containsExactly(task);
    }

    @Test
    void moveChangesStatusAndSaves() {
        Task task = service.create("Report", Priority.HIGH, null, Set.of());

        Task moved = service.move(task.id(), Status.DONE);

        assertThat(moved.status()).isEqualTo(Status.DONE);
        assertThat(service.get(task.id()).status()).isEqualTo(Status.DONE);
    }

    @Test
    void unknownTaskCannotBeFoundMovedOrDeleted() {
        UUID unknown = UUID.randomUUID();

        assertThatThrownBy(() -> service.get(unknown)).isInstanceOf(TaskNotFoundException.class);
        assertThatThrownBy(() -> service.move(unknown, Status.DONE)).isInstanceOf(TaskNotFoundException.class);
        assertThatThrownBy(() -> service.delete(unknown)).isInstanceOf(TaskNotFoundException.class);
        assertThat(repository.writeCount()).isZero();
    }

    @Test
    void deleteRemovesTask() {
        Task task = service.create("Report", Priority.HIGH, null, Set.of());

        service.delete(task.id());

        assertThat(service.findAll()).isEmpty();
    }

    @Test
    void overdueUsesTodayFromClock() {
        Task late = service.create("Late", Priority.HIGH, TODAY.minusDays(1), Set.of());
        service.create("Due today", Priority.HIGH, TODAY, Set.of());

        assertThat(service.today()).isEqualTo(TODAY);
        assertThat(service.overdue()).containsExactly(late);
    }

    @Test
    void columnsAndStatsContainEveryStatus() {
        service.create("Report", Priority.HIGH, null, Set.of());

        assertThat(service.columns()).containsOnlyKeys(Status.values());
        assertThat(service.columns().get(Status.DONE)).isEmpty();
        assertThat(service.stats())
                .containsEntry(Status.TODO, 1L)
                .containsEntry(Status.IN_PROGRESS, 0L)
                .containsEntry(Status.DONE, 0L);
    }
}

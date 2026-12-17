package com.anastasiia.kanban.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.Set;
import java.util.NoSuchElementException;
import static org.assertj.core.api.Assertions.*;

public class BoardTest {
    private static final LocalDate TODAY = LocalDate.of(2026,12,17);
    private Board board;

    @BeforeEach
    void setup(){
        board = new Board("Test board");
    }

    private static Task task(String title, Status status, Priority priority, LocalDate deadline, String... tags){
        return new Task(UUID.randomUUID(), title, status, priority, deadline, Set.of(tags));
    }

    @Test
    void addedTaskCanBeFoundById(){
        var task = task("Звіт", Status.TODO, Priority.HIGH, null);
        board.add(task);
        assertThat(board.findById(task.id())).contains(task);
    }
    @Test
    void findByIdReturnsEmptyForUnknownId() {
        assertThat(board.findById(UUID.randomUUID())).isEmpty();
    }

    @Test
    void moveToChangesStatus() {
        var task = task("Звіт", Status.TODO, Priority.HIGH, null);
        board.add(task);

        board.moveTo(task.id(), Status.IN_PROGRESS);

        assertThat(board.findById(task.id()).orElseThrow().status())
                .isEqualTo(Status.IN_PROGRESS);
    }
    @Test
    void moveToUnknownIdThrows() {
        assertThatThrownBy(() -> board.moveTo(UUID.randomUUID(), Status.DONE))
                .isInstanceOf(NoSuchElementException.class);
    }

    @Test
    void removeReturnsTrueOnlyIfTaskExisted() {
        var task = task("Звіт", Status.TODO, Priority.HIGH, null);
        board.add(task);

        assertThat(board.remove(task.id())).isTrue();
        assertThat(board.remove(task.id())).isFalse();
        assertThat(board.findById(task.id())).isEmpty();
    }

    @Test
    void allReturnsUnmodifiableList() {
        board.add(task("Звіт", Status.TODO, Priority.HIGH, null));

        assertThatThrownBy(() -> board.all().add(task("Хак", Status.TODO, Priority.LOW, null)))
                .isInstanceOf(UnsupportedOperationException.class);
    }
    @Test
    void overdueReturnsOnlyOverdueTasks() {
        var overdue = task("Прострочена", Status.TODO, Priority.HIGH, TODAY.minusDays(1));
        var dueToday = task("Сьогодні", Status.TODO, Priority.HIGH, TODAY);
        var done = task("Виконана", Status.DONE, Priority.HIGH, TODAY.minusDays(5));
        var noDeadline = task("Без дедлайну", Status.TODO, Priority.LOW, null);
        board.add(overdue);
        board.add(dueToday);
        board.add(done);
        board.add(noDeadline);

        assertThat(board.overdue(TODAY)).containsExactly(overdue);
    }

    @Test
    void byTagReturnsOnlyTasksWithThatTag() {
        var work1 = task("Звіт", Status.TODO, Priority.HIGH, null, "робота", "терміново");
        var home = task("Прибирання", Status.TODO, Priority.LOW, null, "дім");
        var work2 = task("Мітинг", Status.DONE, Priority.MEDIUM, null, "робота");
        board.add(work1);
        board.add(home);
        board.add(work2);

        assertThat(board.byTag("робота")).containsExactlyInAnyOrder(work1, work2);
        assertThat(board.byTag("неіснуючий")).isEmpty();
    }

    @Test
    void searchByTitleIsCaseInsensitive() {
        var report = task("Квартальний звіт", Status.TODO, Priority.HIGH, null);
        var other = task("Купити хліб", Status.TODO, Priority.LOW, null);
        board.add(report);
        board.add(other);

        assertThat(board.searchByTitle("ЗВІТ")).containsExactly(report);
    }

    @Test
    void byStatusGroupsTasksIntoColumns() {
        var todo1 = task("A", Status.TODO, Priority.HIGH, null);
        var done = task("B", Status.DONE, Priority.LOW, null);
        var todo2 = task("C", Status.TODO, Priority.MEDIUM, null);
        board.add(todo1);
        board.add(done);
        board.add(todo2);

        Map<Status, List<Task>> columns = board.byStatus();

        assertThat(columns.get(Status.TODO)).containsExactly(todo1, todo2);
        assertThat(columns.get(Status.DONE)).containsExactly(done);
        assertThat(columns).doesNotContainKey(Status.IN_PROGRESS);
    }

    @Test
    void countByStatusCountsTasksInEachColumn() {
        board.add(task("A", Status.TODO, Priority.HIGH, null));
        board.add(task("B", Status.TODO, Priority.LOW, null));
        board.add(task("C", Status.DONE, Priority.MEDIUM, null));

        assertThat(board.countByStatus())
                .containsEntry(Status.TODO, 2L)
                .containsEntry(Status.DONE, 1L)
                .doesNotContainKey(Status.IN_PROGRESS);
    }

    @Test
    void sortedByPriorityThenByDeadlineWithNullsLast() {
        var highLate = task("High late", Status.TODO, Priority.HIGH, TODAY.plusDays(20));
        var highNoDeadline = task("High none", Status.TODO, Priority.HIGH, null);
        var low = task("Low", Status.TODO, Priority.LOW, TODAY.plusDays(1));
        var medium = task("Medium", Status.TODO, Priority.MEDIUM, TODAY.plusDays(5));
        var highSoon = task("High soon", Status.TODO, Priority.HIGH, TODAY.plusDays(10));
        board.add(highLate);
        board.add(highNoDeadline);
        board.add(low);
        board.add(medium);
        board.add(highSoon);

        assertThat(board.sortedByPriority())
                .containsExactly(highSoon, highLate, highNoDeadline, medium, low);
    }
}

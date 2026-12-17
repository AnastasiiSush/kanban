package com.anastasiia.kanban.domain;

import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import static org.assertj.core.api.Assertions.*;

class   TaskTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 17);
    private static Task taskWith(Status status, LocalDate deadline){
        return new Task(UUID.randomUUID(), "Write Test", status, Priority.HIGH, deadline, Set.of());
    }

    @Test
    void taskWithPastDeadlineIsOverdue(){
        assertThat(taskWith(Status.TODO, TODAY.minusDays(1)).isOverdue(TODAY)).isTrue();
    }
    @Test
    void taskWithPastDeadlineIsNotOverdue(){
        assertThat(taskWith(Status.TODO, TODAY).isOverdue(TODAY)).isFalse();
    }

    @Test
    void taskIsNeverOverdue(){
        assertThat(taskWith(Status.DONE, TODAY.minusDays(10)).isOverdue(TODAY)).isFalse();
    }

    @Test
    void taskWithoutDeadlineIsOverdue(){
        assertThat(taskWith(Status.TODO, null).isOverdue(TODAY)).isFalse();
    }

    @Test
    void blankTitleIsRejected(){
        assertThatThrownBy(() -> new Task(UUID.randomUUID(), " ", Status.TODO, Priority.LOW,
                null, Set.of())).isInstanceOf(IllegalArgumentException.class).hasMessage("Title is required");;
    }
    @Test
    void nullStatusIsRejected(){
        assertThatThrownBy(() -> new Task(UUID.randomUUID(), "Title", null, Priority.LOW,
                null, Set.of())).isInstanceOf(NullPointerException.class);
    }
    @Test
    void tagsCannotBeModified() {
        var tags = new HashSet<>(Set.of("t1", "t2"));
        var task = new Task(UUID.randomUUID(), "ABC", Status.TODO, Priority.MEDIUM, null, tags);

        assertThatThrownBy(() -> task.tags().add("t3"))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void changingOriginalSetDoesNotAffectTask() {
        var tags = new HashSet<>(Set.of("t1"));
        var task = new Task(UUID.randomUUID(), "ABC", Status.TODO, Priority.MEDIUM, null, tags);

        tags.add("t2");

        assertThat(task.tags()).containsExactly("t1");
    }

}

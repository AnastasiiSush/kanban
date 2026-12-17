package com.anastasiia.kanban.web;

import com.anastasiia.kanban.domain.Priority;
import com.anastasiia.kanban.domain.Status;
import com.anastasiia.kanban.domain.Task;
import com.anastasiia.kanban.service.TaskNotFoundException;
import com.anastasiia.kanban.service.TaskService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@WebMvcTest(TaskController.class)
class TaskControllerTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 6, 15);

    @Autowired
    private MockMvcTester mvc;

    @MockitoBean
    private TaskService service;

    private final Task task = new Task(UUID.randomUUID(), "Report", Status.TODO,
            Priority.HIGH, TODAY.minusDays(1), Set.of("work"));

    @BeforeEach
    void setUp() {
        given(service.today()).willReturn(TODAY);
    }

    @Test
    void getReturnsTaskAsJson() {
        given(service.get(task.id())).willReturn(task);

        assertThat(mvc.get().uri("/api/tasks/{id}", task.id()))
                .hasStatusOk()
                .bodyJson()
                .isLenientlyEqualTo("""
                        {
                          "title": "Report",
                          "status": "TODO",
                          "priority": "HIGH",
                          "deadline": "2026-06-14",
                          "tags": ["work"],
                          "overdue": true
                        }
                        """);
    }

    @Test
    void unknownTaskGives404() {
        UUID id = UUID.randomUUID();
        given(service.get(id)).willThrow(new TaskNotFoundException(id));

        assertThat(mvc.get().uri("/api/tasks/{id}", id))
                .hasStatus(HttpStatus.NOT_FOUND)
                .bodyJson()
                .extractingPath("$.title").isEqualTo("Task not found");
    }

    @Test
    void createReturns201WithLocation() {
        given(service.create("Report", Priority.HIGH, null, Set.of("work"))).willReturn(task);

        assertThat(mvc.post().uri("/api/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"title": "Report", "priority": "HIGH", "tags": ["work"]}
                        """))
                .hasStatus(HttpStatus.CREATED)
                .hasHeader("Location", "http://localhost/api/tasks/" + task.id());
    }

    @Test
    void blankTitleGives400AndDoesNotCallService() {
        assertThat(mvc.post().uri("/api/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"title": "  ", "priority": "HIGH"}
                        """))
                .hasStatus(HttpStatus.BAD_REQUEST);

        verify(service, never()).create(any(), any(), any(), any());
    }

    @Test
    void moveChangesStatus() {
        given(service.move(task.id(), Status.DONE)).willReturn(task.withStatus(Status.DONE));

        assertThat(mvc.patch().uri("/api/tasks/{id}/status", task.id())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"status": "DONE"}
                        """))
                .hasStatusOk()
                .bodyJson()
                .extractingPath("$.status").isEqualTo("DONE");
    }

    @Test
    void deleteGives204() {
        assertThat(mvc.delete().uri("/api/tasks/{id}", task.id()))
                .hasStatus(HttpStatus.NO_CONTENT);

        verify(service).delete(task.id());
    }
}

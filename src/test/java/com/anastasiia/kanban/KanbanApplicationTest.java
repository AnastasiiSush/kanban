package com.anastasiia.kanban;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:kanban-test;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
class KanbanApplicationTest {

    @Autowired
    private MockMvcTester mvc;

    @Test
    void taskLifecycle() {
        MvcTestResult created = mvc.post().uri("/api/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"title": "Write stage 3", "priority": "HIGH", "tags": ["java"]}
                        """)
                .exchange();
        assertThat(created).hasStatus(HttpStatus.CREATED);
        String location = created.getResponse().getHeader("Location");

        assertThat(mvc.get().uri(location))
                .hasStatusOk()
                .bodyJson().extractingPath("$.status").isEqualTo("TODO");

        assertThat(mvc.patch().uri(location + "/status")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"status": "DONE"}
                        """))
                .hasStatusOk();

        assertThat(mvc.get().uri("/api/board/stats"))
                .hasStatusOk()
                .bodyJson().extractingPath("$.DONE").isEqualTo(1);

        assertThat(mvc.delete().uri(location)).hasStatus(HttpStatus.NO_CONTENT);
        assertThat(mvc.get().uri(location)).hasStatus(HttpStatus.NOT_FOUND);
    }
}

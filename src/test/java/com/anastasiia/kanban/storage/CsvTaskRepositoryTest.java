package com.anastasiia.kanban.storage;

import com.anastasiia.kanban.domain.Priority;
import com.anastasiia.kanban.domain.Status;
import com.anastasiia.kanban.domain.Task;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

class CsvTaskRepositoryTest extends TaskRepositoryContractTest {

    @TempDir
    Path tempDir;

    @Override
    protected TaskRepository createRepository() {
        return new CsvTaskRepository(tempDir.resolve("tasks.csv"));
    }

    @Test
    void fileStartsWithHeader() throws IOException {
        Path file = tempDir.resolve("tasks.csv");
        var repository = new CsvTaskRepository(file);

        repository.save(new Task(UUID.randomUUID(), "A", Status.TODO, Priority.LOW, null, Set.of()));

        assertThat(Files.readAllLines(file).getFirst())
                .isEqualTo("id;title;status;priority;deadline;tags");
    }

    @Test
    void brokenLineIsRejected() throws IOException {
        Path file = tempDir.resolve("tasks.csv");
        Files.writeString(file, "id;title;status;priority;deadline;tags\nбитий рядок\n");
        var repository = new CsvTaskRepository(file);

        assertThatThrownBy(repository::findAll)
                .isInstanceOf(IllegalArgumentException.class);
    }
}
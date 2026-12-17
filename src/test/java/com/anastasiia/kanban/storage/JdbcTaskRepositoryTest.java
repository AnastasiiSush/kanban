package com.anastasiia.kanban.storage;

import com.anastasiia.kanban.domain.Priority;
import com.anastasiia.kanban.domain.Status;
import com.anastasiia.kanban.domain.Task;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

class JdbcTaskRepositoryTest extends TaskRepositoryContractTest {

    private Database database;

    @Override
    protected TaskRepository createRepository() {
        database = new Database("jdbc:h2:mem:" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1", "sa", "");
        database.initSchema();
        return new JdbcTaskRepository(database);
    }

    @Test
    void deletingTaskAlsoDeletesItsTags() throws SQLException {
        var repository = new JdbcTaskRepository(database);
        var task = new Task(UUID.randomUUID(), "Звіт", Status.TODO, Priority.HIGH, null,
                Set.of("a", "b"));
        repository.save(task);

        repository.deleteById(task.id());

        try (Connection connection = database.getConnection();
             Statement statement = connection.createStatement();
             ResultSet rows = statement.executeQuery("SELECT COUNT(*) FROM task_tags")) {
            rows.next();
            assertThat(rows.getInt(1)).isZero();
        }
    }

    @Test
    void initSchemaCanBeRunTwice() {
        assertThatCode(() -> database.initSchema()).doesNotThrowAnyException();
    }
}
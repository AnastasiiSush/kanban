package com.anastasiia.kanban.storage;

import com.anastasiia.kanban.domain.Priority;
import com.anastasiia.kanban.domain.Status;
import com.anastasiia.kanban.domain.Task;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class JdbcTaskRepository implements TaskRepository{
    private final Database database;

    public JdbcTaskRepository(Database database) {
        this.database = database;
    }

    @Override
    public List<Task> findAll() {
        String sql = "SELECT id, title, status, priority, deadline FROM tasks ORDER BY seq";
        try (Connection connection = database.getConnection()) {
            Map<UUID, Set<String>> tagsByTask = loadAllTags(connection);
            List<Task> tasks = new ArrayList<>();
            try (PreparedStatement statement = connection.prepareStatement(sql);
                 ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    UUID id = rows.getObject("id", UUID.class);
                    tasks.add(new Task(
                            id,
                            rows.getString("title"),
                            Status.valueOf(rows.getString("status")),
                            Priority.valueOf(rows.getString("priority")),
                            rows.getObject("deadline", LocalDate.class),
                            tagsByTask.getOrDefault(id, Set.of())));
                }
            }
            return tasks;
        } catch (SQLException e) {
            throw new StorageException("Cannot load tasks", e);
        }
    }

    private Map<UUID, Set<String>> loadAllTags(Connection connection) throws SQLException {
        Map<UUID, Set<String>> tagsByTask = new HashMap<>();
        try (PreparedStatement statement = connection.prepareStatement("SELECT task_id, tag FROM task_tags");
             ResultSet rows = statement.executeQuery()) {
            while (rows.next()) {
                UUID taskId = rows.getObject("task_id", UUID.class);
                tagsByTask.computeIfAbsent(taskId, id -> new HashSet<>()).add(rows.getString("tag"));
            }
        }
        return tagsByTask;
    }

    @Override
    public void save(Task task) {
        try (Connection connection = database.getConnection()) {
            connection.setAutoCommit(false);
            try {
                if (updateTask(connection, task) == 0) {
                    insertTask(connection, task);
                }
                replaceTags(connection, task);
                connection.commit();
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new StorageException("Cannot save task " + task.id(), e);
        }
    }

    private int updateTask(Connection connection, Task task) throws SQLException {
        String sql = "UPDATE tasks SET title = ?, status = ?, priority = ?, deadline = ? WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, task.title());
            statement.setString(2, task.status().name());
            statement.setString(3, task.priority().name());
            setDate(statement, 4, task.deadline());
            statement.setObject(5, task.id());
            return statement.executeUpdate();
        }
    }
    private void insertTask(Connection connection, Task task) throws SQLException {
        String sql = "INSERT INTO tasks (id, title, status, priority, deadline) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setObject(1, task.id());
            statement.setString(2, task.title());
            statement.setString(3, task.status().name());
            statement.setString(4, task.priority().name());
            setDate(statement, 5, task.deadline());
            statement.executeUpdate();
        }
    }

    private void replaceTags(Connection connection, Task task) throws SQLException {
        try (PreparedStatement delete = connection.prepareStatement("DELETE FROM task_tags WHERE task_id = ?")) {
            delete.setObject(1, task.id());
            delete.executeUpdate();
        }
        if (task.tags().isEmpty()) {
            return;
        }
        try (PreparedStatement insert = connection.prepareStatement(
                "INSERT INTO task_tags (task_id, tag) VALUES (?, ?)")) {
            for (String tag : task.tags()) {
                insert.setObject(1, task.id());
                insert.setString(2, tag);
                insert.addBatch();
            }
            insert.executeBatch();
        }
    }

    private static void setDate(PreparedStatement statement, int index, LocalDate date) throws SQLException {
        if (date == null) {
            statement.setNull(index, Types.DATE);
        } else {
            statement.setObject(index, date);
        }
    }

    @Override
    public void deleteById(UUID id) {
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM tasks WHERE id = ?")) {
            statement.setObject(1, id);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new StorageException("Cannot delete task " + id, e);
        }
    }
}

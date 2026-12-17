package com.anastasiia.kanban.service;

import com.anastasiia.kanban.domain.Board;
import com.anastasiia.kanban.domain.Priority;
import com.anastasiia.kanban.domain.Status;
import com.anastasiia.kanban.domain.Task;
import com.anastasiia.kanban.storage.TaskRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class TaskService {

    private final TaskRepository repository;
    private final Clock clock;
    private final String boardName;

    public TaskService(TaskRepository repository, Clock clock,
                       @Value("${kanban.board-name}") String boardName) {
        this.repository = repository;
        this.clock = clock;
        this.boardName = boardName;
    }

    public String boardName() {
        return boardName;
    }

    public LocalDate today() {
        return LocalDate.now(clock);
    }

    // ---------- Reading ----------

    public List<Task> findAll() {
        return repository.findAll();
    }

    public Task get(UUID id) {
        return loadBoard().findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));
    }

    public Map<Status, List<Task>> columns() {
        Map<Status, List<Task>> found = loadBoard().byStatus();
        Map<Status, List<Task>> columns = new EnumMap<>(Status.class);
        for (Status status : Status.values()) {
            columns.put(status, found.getOrDefault(status, List.of()));
        }
        return columns;
    }

    public Map<Status, Long> stats() {
        Map<Status, Long> found = loadBoard().countByStatus();
        Map<Status, Long> stats = new EnumMap<>(Status.class);
        for (Status status : Status.values()) {
            stats.put(status, found.getOrDefault(status, 0L));
        }
        return stats;
    }

    public List<Task> overdue() {
        return loadBoard().overdue(today());
    }

    public List<Task> searchByTitle(String text) {
        return loadBoard().searchByTitle(text);
    }

    public List<Task> byTag(String tag) {
        return loadBoard().byTag(tag);
    }

    // ---------- Changing ----------

    @Transactional
    public Task create(String title, Priority priority, LocalDate deadline, Set<String> tags) {
        Task task = new Task(UUID.randomUUID(), title, Status.TODO, priority, deadline, tags);
        repository.save(task);
        return task;
    }

    @Transactional
    public Task move(UUID id, Status newStatus) {
        Task moved = get(id).withStatus(newStatus);
        repository.save(moved);
        return moved;
    }

    @Transactional
    public void delete(UUID id) {
        get(id);
        repository.deleteById(id);
    }

    private Board loadBoard() {
        Board board = new Board(boardName);
        repository.findAll().forEach(board::add);
        return board;
    }
}

package com.anastasiia.kanban.service;

import com.anastasiia.kanban.domain.Board;
import com.anastasiia.kanban.domain.Priority;
import com.anastasiia.kanban.domain.Status;
import com.anastasiia.kanban.domain.Task;
import com.anastasiia.kanban.storage.TaskRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class BoardService {
    private final Board board;
    private final TaskRepository repository;

    public BoardService(Board board, TaskRepository repository){
        this.board = board;
        this.repository = repository;
    }

    public String boardName(){
        return board.name();
    }

    public Task createTask(String title, Priority priority, LocalDate deadline, Set<String> tags) {
        Task task = new Task(UUID.randomUUID(), title, Status.TODO, priority, deadline, tags);
        board.add(task);
        repository.save(task);
        return task;
    }

    public void moveTask(UUID id, Status newStatus) {
        Task moved = board.moveTo(id, newStatus);
        repository.save(moved);
    }

    public boolean deleteTask(UUID id) {
        boolean removed = board.remove(id);
        if (removed) {
            repository.deleteById(id);
        }
        return removed;
    }

    public List<Task> allTasks() {
        return board.all();
    }

    public Map<Status, List<Task>> columns() {
        return board.byStatus();
    }

    public List<Task> overdue(LocalDate today) {
        return board.overdue(today);
    }

    public List<Task> searchByTitle(String text) {
        return board.searchByTitle(text);
    }

    public List<Task> byTag(String tag) {
        return board.byTag(tag);
    }

    public Map<Status, Long> stats() {
        return board.countByStatus();
    }
}

package com.anastasiia.kanban.web;

import com.anastasiia.kanban.domain.Status;
import com.anastasiia.kanban.domain.Task;
import com.anastasiia.kanban.service.TaskService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/board")
public class BoardController {

    private final TaskService service;

    public BoardController(TaskService service) {
        this.service = service;
    }

    @GetMapping
    public BoardResponse board() {
        LocalDate today = service.today();
        Map<Status, List<TaskResponse>> columns = new EnumMap<>(Status.class);
        for (Map.Entry<Status, List<Task>> column : service.columns().entrySet()) {
            List<TaskResponse> tasks = column.getValue().stream()
                    .map(task -> TaskResponse.from(task, today))
                    .toList();
            columns.put(column.getKey(), tasks);
        }
        return new BoardResponse(service.boardName(), columns);
    }

    @GetMapping("/stats")
    public Map<Status, Long> stats() {
        return service.stats();
    }
}

package com.anastasiia.kanban;

import com.anastasiia.kanban.cli.ConsoleApp;
import com.anastasiia.kanban.domain.Board;
import com.anastasiia.kanban.service.BoardService;
import com.anastasiia.kanban.storage.CsvTaskRepository;
import com.anastasiia.kanban.storage.Database;
import com.anastasiia.kanban.storage.JdbcTaskRepository;
import com.anastasiia.kanban.storage.JpaTaskRepository;
import com.anastasiia.kanban.storage.TaskRepository;

import java.nio.file.Path;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Main {

    private static final Logger HIBERNATE_LOG = Logger.getLogger("org.hibernate");

    public static void main(String[] args) {
        HIBERNATE_LOG.setLevel(Level.SEVERE);

        String storage = args.length > 0 ? args[0] : "jdbc";
        TaskRepository repository = createRepository(storage);

        Board board = new Board("My Board");
        repository.findAll().forEach(board::add);

        BoardService service = new BoardService(board, repository);
        System.out.println("Storage: " + storage);
        new ConsoleApp(service).run();
    }

    private static TaskRepository createRepository(String storage) {
        return switch (storage) {
            case "csv" -> new CsvTaskRepository(Path.of("tasks.csv"));
            case "jdbc" -> new JdbcTaskRepository(createDatabase());
            case "jpa" -> new JpaTaskRepository(JpaTaskRepository.createFactory(createDatabase()));
            default -> throw new IllegalArgumentException(
                    "Unknown storage: " + storage + " (use csv, jdbc or jpa)");
        };
    }

    private static Database createDatabase() {
        Database database = new Database("jdbc:h2:./kanban-db", "sa", "");
        database.initSchema();
        return database;
    }
}
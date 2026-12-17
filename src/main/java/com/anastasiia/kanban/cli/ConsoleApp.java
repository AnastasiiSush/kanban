package com.anastasiia.kanban.cli;

import com.anastasiia.kanban.domain.Priority;
import com.anastasiia.kanban.domain.Status;
import com.anastasiia.kanban.domain.Task;
import com.anastasiia.kanban.service.BoardService;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Scanner;
import java.util.Set;
import java.util.stream.Collectors;

public class ConsoleApp {

    private final BoardService service;
    private final Scanner scanner = new Scanner(System.in);

    public ConsoleApp(BoardService service) {
        this.service = service;
    }

    public void run() {
        System.out.println("=== Kanban: " + service.boardName() + " ===");
        boolean running = true;
        while (running) {
            printMenu();
            String choice = ask("> ");
            try {
                switch (choice) {
                    case "1" -> showBoard();
                    case "2" -> addTask();
                    case "3" -> moveTask();
                    case "4" -> deleteTask();
                    case "5" -> showOverdue();
                    case "6" -> search();
                    case "7" -> showStats();
                    case "0" -> running = false;
                    default -> System.out.println("Unknown command: " + choice);
                }
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
        System.out.println("Goodbye!");
    }

    private void printMenu() {
        System.out.println();
        System.out.println("1. Show board");
        System.out.println("2. Add task");
        System.out.println("3. Move task");
        System.out.println("4. Delete task");
        System.out.println("5. Overdue tasks");
        System.out.println("6. Search (#tag or text)");
        System.out.println("7. Statistics");
        System.out.println("0. Exit");
    }


    private void showBoard() {
        Map<Status, List<Task>> columns = service.columns();
        for (Status status : Status.values()) {
            List<Task> tasks = columns.getOrDefault(status, List.of());
            System.out.println();
            System.out.println("--- " + status + " (" + tasks.size() + ") ---");
            if (tasks.isEmpty()) {
                System.out.println("   (empty)");
            }
            for (Task task : tasks) {
                System.out.println("   " + format(task));
            }
        }
    }

    private void addTask() {
        String title = readTitle();
        Priority priority = choose("Priority", Priority.values());
        LocalDate deadline = readDeadline();
        Set<String> tags = readTags();

        Task task = service.createTask(title, priority, deadline, tags);
        System.out.println("Added: " + format(task));
    }

    private void moveTask() {
        Optional<Task> selected = selectTask();
        if (selected.isEmpty()) {
            return;
        }
        Task task = selected.get();
        Status newStatus = choose("New status", Status.values());
        service.moveTask(task.id(), newStatus);
        System.out.println("Task \"" + task.title() + "\" moved to " + newStatus);
    }

    private void deleteTask() {
        Optional<Task> selected = selectTask();
        if (selected.isEmpty()) {
            return;
        }
        Task task = selected.get();
        String answer = ask("Delete \"" + task.title() + "\"? (y/n): ");
        if (answer.equalsIgnoreCase("y")) {
            service.deleteTask(task.id());
            System.out.println("Deleted.");
        } else {
            System.out.println("Cancelled.");
        }
    }

    private void showOverdue() {
        printTasks(service.overdue(LocalDate.now()), "No overdue tasks 🎉");
    }

    private void search() {
        String query = ask("Search (#tag or text): ");
        if (query.isEmpty()) {
            return;
        }
        List<Task> found = query.startsWith("#")
                ? service.byTag(query.substring(1))
                : service.searchByTitle(query);
        printTasks(found, "Nothing found.");
    }

    private void showStats() {
        Map<Status, Long> stats = service.stats();
        long total = 0;
        for (Status status : Status.values()) {
            long count = stats.getOrDefault(status, 0L);
            total += count;
            System.out.printf("%-12s %d%n", status, count);
        }
        System.out.printf("%-12s %d%n", "Total", total);
    }

    private String ask(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private String readTitle() {
        while (true) {
            String title = ask("Title: ");
            if (title.isBlank()) {
                System.out.println("Title cannot be empty.");
            } else if (title.contains(";")) {
                System.out.println("Title cannot contain the ';' character.");
            } else {
                return title;
            }
        }
    }

    private LocalDate readDeadline() {
        while (true) {
            String input = ask("Deadline (YYYY-MM-DD, Enter for none): ");
            if (input.isEmpty()) {
                return null;
            }
            try {
                return LocalDate.parse(input);
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date format. Example: 2026-12-31");
            }
        }
    }

    private Set<String> readTags() {
        String input = ask("Tags, comma-separated (Enter for none): ");
        return Arrays.stream(input.split(","))
                .map(tag -> tag.replace(";", "").trim())
                .filter(tag -> !tag.isEmpty())
                .collect(Collectors.toSet());
    }

    private int readNumber(String prompt, int min, int max) {
        while (true) {
            String input = ask(prompt);
            try {
                int number = Integer.parseInt(input);
                if (number >= min && number <= max) {
                    return number;
                }
            } catch (NumberFormatException e) {
            }
            System.out.printf("Enter a number from %d to %d.%n", min, max);
        }
    }

    private <T> T choose(String title, T[] options) {
        System.out.println(title + ":");
        for (int i = 0; i < options.length; i++) {
            System.out.println("  " + (i + 1) + ". " + options[i]);
        }
        int number = readNumber("> ", 1, options.length);
        return options[number - 1];
    }

    private Optional<Task> selectTask() {
        List<Task> tasks = service.allTasks();
        if (tasks.isEmpty()) {
            System.out.println("There are no tasks on the board.");
            return Optional.empty();
        }
        for (int i = 0; i < tasks.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + format(tasks.get(i)) + "  [" + tasks.get(i).status() + "]");
        }
        int number = readNumber("Task number: ", 1, tasks.size());
        return Optional.of(tasks.get(number - 1));
    }


    private void printTasks(List<Task> tasks, String emptyMessage) {
        if (tasks.isEmpty()) {
            System.out.println(emptyMessage);
            return;
        }
        for (Task task : tasks) {
            System.out.println("   " + format(task) + "  [" + task.status() + "]");
        }
    }

    private String format(Task task) {
        String marker = switch (task.priority()) {
            case HIGH -> "[!!!]";
            case MEDIUM -> "[!! ]";
            case LOW -> "[!  ]";
        };
        StringBuilder text = new StringBuilder(marker).append(' ').append(task.title());
        if (task.deadline() != null) {
            text.append("  due ").append(task.deadline());
        }
        if (task.isOverdue(LocalDate.now())) {
            text.append(" (OVERDUE)");
        }
        if (!task.tags().isEmpty()) {
            text.append("  #").append(String.join(" #", task.tags()));
        }
        return text.toString();
    }
}
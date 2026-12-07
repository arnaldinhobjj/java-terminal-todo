package com.todo.cli;

import com.todo.model.Priority;
import com.todo.model.Task;
import com.todo.service.TaskManager;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class TodoCLI {
    private final TaskManager manager;
    private final Scanner scanner;

    public TodoCLI(TaskManager manager) {
        this.manager = manager;
        this.scanner = new Scanner(System.in);
    }

    public void start() {
        System.out.println("========================================");
        System.out.println("       JAVA TERMINAL TODO LIST");
        System.out.println("========================================");

        boolean running = true;
        while (running) {
            printMenu();
            System.out.print("Choose an option: ");
            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {
                    case "1" -> handleAddTask();
                    case "2" -> printTasks(manager.getAllTasks(), "All Tasks");
                    case "3" -> printTasks(manager.getTasksByCompletion(false), "Pending Tasks");
                    case "4" -> printTasks(manager.getTasksByCompletion(true), "Completed Tasks");
                    case "5" -> handleToggleComplete();
                    case "6" -> handleEditTask();
                    case "7" -> handleDeleteTask();
                    case "8" -> handleSearchTasks();
                    case "9" -> handleClearCompleted();
                    case "0", "q", "quit", "exit" -> {
                        running = false;
                        System.out.println("Goodbye!");
                    }
                    default -> System.out.println("Invalid option. Please enter a number from 0 to 9.");
                }
            } catch (IOException e) {
                System.err.println("Storage error: " + e.getMessage());
            }
        }
    }

    private void printMenu() {
        System.out.println();
        System.out.println("1. Add task");
        System.out.println("2. List all tasks");
        System.out.println("3. List pending tasks");
        System.out.println("4. List completed tasks");
        System.out.println("5. Toggle task completion");
        System.out.println("6. Edit task");
        System.out.println("7. Delete task");
        System.out.println("8. Search tasks");
        System.out.println("9. Clear completed tasks");
        System.out.println("0. Exit");
    }

    private void handleAddTask() throws IOException {
        System.out.print("Title: ");
        String title = scanner.nextLine().trim();
        if (title.isEmpty()) {
            System.out.println("Task title cannot be empty.");
            return;
        }

        System.out.print("Description (optional): ");
        String description = scanner.nextLine().trim();

        Priority priority = promptPriority("Priority [LOW/MEDIUM/HIGH] (default MEDIUM): ", Priority.MEDIUM);
        LocalDate dueDate = promptDate("Due date [YYYY-MM-DD] (optional, press Enter to skip): ");

        Task created = manager.addTask(title, description, priority, dueDate);
        System.out.println("Added task #" + created.getId() + ": " + created.getTitle());
    }

    private void handleToggleComplete() throws IOException {
        Integer id = promptTaskId("Enter task ID to toggle completion: ");
        if (id == null) return;

        Optional<Task> before = manager.findById(id);
        if (before.isEmpty()) {
            System.out.println("Task #" + id + " not found.");
            return;
        }
        manager.toggleComplete(id);
        String state = before.get().isCompleted() ? "COMPLETED" : "PENDING";
        System.out.println("Task #" + id + " marked as " + state + ".");
    }

    private void handleEditTask() throws IOException {
        Integer id = promptTaskId("Enter task ID to edit: ");
        if (id == null) return;

        Optional<Task> existingOpt = manager.findById(id);
        if (existingOpt.isEmpty()) {
            System.out.println("Task #" + id + " not found.");
            return;
        }
        Task existing = existingOpt.get();

        System.out.println("Press Enter to keep current value.");
        System.out.print("Title [" + existing.getTitle() + "]: ");
        String title = scanner.nextLine();

        System.out.print("Description [" + existing.getDescription() + "]: ");
        String descInput = scanner.nextLine();
        String newDesc = descInput.isEmpty() ? null : descInput;

        System.out.print("Priority [LOW/MEDIUM/HIGH] [" + existing.getPriority() + "]: ");
        String prioInput = scanner.nextLine().trim();
        Priority newPriority = null;
        if (!prioInput.isEmpty()) {
            try {
                newPriority = Priority.fromString(prioInput);
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage() + " Keeping existing priority.");
            }
        }

        System.out.print("Due date [YYYY-MM-DD, or 'none' to clear] [" + existing.getFormattedDueDate() + "]: ");
        String dateInput = scanner.nextLine().trim();
        LocalDate newDueDate = null;
        boolean clearDueDate = false;
        if (dateInput.equalsIgnoreCase("none")) {
            clearDueDate = true;
        } else if (!dateInput.isEmpty()) {
            try {
                newDueDate = LocalDate.parse(dateInput);
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date format. Keeping existing due date.");
            }
        }

        manager.updateTask(id, title, newDesc, newPriority, newDueDate, clearDueDate);
        System.out.println("Updated task #" + id + ".");
    }

    private void handleDeleteTask() throws IOException {
        Integer id = promptTaskId("Enter task ID to delete: ");
        if (id == null) return;

        if (manager.deleteTask(id)) {
            System.out.println("Deleted task #" + id + ".");
        } else {
            System.out.println("Task #" + id + " not found.");
        }
    }

    private void handleSearchTasks() {
        System.out.print("Search keyword: ");
        String keyword = scanner.nextLine().trim();
        if (keyword.isEmpty()) {
            System.out.println("Please enter a keyword.");
            return;
        }
        printTasks(manager.searchTasks(keyword), "Search Results for \"" + keyword + "\"");
    }

    private void handleClearCompleted() throws IOException {
        int removed = manager.clearCompleted();
        System.out.println("Cleared " + removed + " completed task(s).");
    }

    private void printTasks(List<Task> tasks, String heading) {
        System.out.println();
        System.out.println("--- " + heading + " (" + tasks.size() + ") ---");
        if (tasks.isEmpty()) {
            System.out.println("No tasks found.");
            return;
        }

        System.out.printf("%-4s %-6s %-8s %-12s %-28s %s%n",
                "ID", "DONE", "PRIORITY", "DUE DATE", "TITLE", "DESCRIPTION");
        System.out.println("-".repeat(86));

        for (Task task : tasks) {
            String status = task.isCompleted() ? "[x]" : "[ ]";
            System.out.printf("%-4d %-6s %-8s %-12s %-28s %s%n",
                    task.getId(),
                    status,
                    task.getPriority(),
                    task.getFormattedDueDate(),
                    truncate(task.getTitle(), 28),
                    truncate(task.getDescription(), 35));
        }
    }

    private Priority promptPriority(String prompt, Priority defaultPriority) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                return defaultPriority;
            }
            try {
                return Priority.fromString(input);
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    private LocalDate promptDate(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                return null;
            }
            try {
                return LocalDate.parse(input);
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date. Please use YYYY-MM-DD format (e.g. 2026-12-31).");
            }
        }
    }

    private Integer promptTaskId(String prompt) {
        System.out.print(prompt);
        String input = scanner.nextLine().trim();
        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException e) {
            System.out.println("Invalid ID. Please enter a numeric task ID.");
            return null;
        }
    }

    private String truncate(String text, int maxLength) {
        if (text == null) return "";
        if (text.length() <= maxLength) return text;
        return text.substring(0, maxLength - 3) + "...";
    }
}

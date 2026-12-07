# Build the Java Terminal Todo List from Zero

This guide shows how to type, build, and run the complete project as a normal Java application. It does not use Maven, Gradle, a database, or third-party libraries.

## What you will create

The finished app is a menu in the terminal:

```text
========================================
       JAVA TERMINAL TODO LIST
========================================

1. Add task
2. List all tasks
3. List pending tasks
4. List completed tasks
5. Toggle task completion
6. Edit task
7. Delete task
8. Search tasks
9. Clear completed tasks
0. Exit
```

Tasks are saved in `data/tasks.csv`.

---

# Step 1: Check Java

You need JDK 17 or newer.

Open a terminal and run:

```bash
java -version
javac -version
```

Both commands should print a version number. If they say “command not found,” install JDK 17+ and reopen the terminal.

---

# Step 2: Create the project folders

Create a folder for the project and enter it:

```bash
mkdir java-terminal-todo
cd java-terminal-todo
```

Create the Java package folders:

```bash
mkdir -p src/com/todo/model
mkdir -p src/com/todo/storage
mkdir -p src/com/todo/service
mkdir -p src/com/todo/cli
mkdir -p data
mkdir -p out
```

On Windows Command Prompt, use:

```cmd
mkdir java-terminal-todo
cd java-terminal-todo
mkdir src\com\todo\model
mkdir src\com\todo\storage
mkdir src\com\todo\service
mkdir src\com\todo\cli
mkdir data
mkdir out
```

Your structure should look like this:

```text
java-terminal-todo/
├── data/
├── out/
└── src/
    └── com/
        └── todo/
            ├── cli/
            ├── model/
            ├── service/
            └── storage/
```

---

# Step 3: Create `Priority.java`

Create this file:

```text
src/com/todo/model/Priority.java
```

Type this code:

```java
package com.todo.model;

public enum Priority {
    LOW,
    MEDIUM,
    HIGH;

    public static Priority fromString(String value) {
        if (value == null || value.isBlank()) {
            return MEDIUM;
        }

        return switch (value.trim().toUpperCase()) {
            case "1", "L", "LOW" -> LOW;
            case "2", "M", "MED", "MEDIUM" -> MEDIUM;
            case "3", "H", "HIGH" -> HIGH;
            default -> throw new IllegalArgumentException(
                    "Invalid priority: " + value + " (use LOW, MEDIUM, or HIGH)"
            );
        };
    }
}
```

This enum represents the three possible priorities.

The `fromString` method also allows common shorthand:

- `1`, `L`, or `LOW`
- `2`, `M`, `MED`, or `MEDIUM`
- `3`, `H`, or `HIGH`

Blank input returns `MEDIUM`.

---

# Step 4: Create `Task.java`

Create this file:

```text
src/com/todo/model/Task.java
```

Type this code:

```java
package com.todo.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Task {
    private static final DateTimeFormatter DATE_FMT =
            DateTimeFormatter.ISO_LOCAL_DATE;
    private static final DateTimeFormatter DATETIME_FMT =
            DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    private final int id;
    private String title;
    private String description;
    private Priority priority;
    private LocalDate dueDate;
    private boolean completed;
    private final LocalDateTime createdAt;

    public Task(
            int id,
            String title,
            String description,
            Priority priority,
            LocalDate dueDate
    ) {
        this(
                id,
                title,
                description,
                priority,
                dueDate,
                false,
                LocalDateTime.now()
        );
    }

    public Task(
            int id,
            String title,
            String description,
            Priority priority,
            LocalDate dueDate,
            boolean completed,
            LocalDateTime createdAt
    ) {
        this.id = id;
        this.title = title;
        this.description = description == null ? "" : description;
        this.priority = priority == null ? Priority.MEDIUM : priority;
        this.dueDate = dueDate;
        this.completed = completed;
        this.createdAt =
                createdAt == null ? LocalDateTime.now() : createdAt;
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description =
                description == null ? "" : description;
    }

    public Priority getPriority() {
        return priority;
    }

    public void setPriority(Priority priority) {
        this.priority =
                priority == null ? Priority.MEDIUM : priority;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public String getFormattedDueDate() {
        return dueDate == null
                ? "-"
                : dueDate.format(DATE_FMT);
    }

    public String getFormattedCreatedAt() {
        return createdAt.format(DATETIME_FMT);
    }
}
```

The ID and creation time do not change after a task is created.

The title, description, priority, due date, and completed status can change.

---

# Step 5: Create `TaskStorage.java`

Create this file:

```text
src/com/todo/storage/TaskStorage.java
```

Type this code:

```java
package com.todo.storage;

import com.todo.model.Priority;
import com.todo.model.Task;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class TaskStorage {
    private static final String HEADER =
            "id,title,description,priority,dueDate,completed,createdAt";

    private final Path filePath;

    public TaskStorage(Path filePath) {
        this.filePath = filePath;
    }

    public List<Task> load() throws IOException {
        List<Task> tasks = new ArrayList<>();

        if (!Files.exists(filePath)) {
            return tasks;
        }

        try (BufferedReader reader =
                     Files.newBufferedReader(
                             filePath,
                             StandardCharsets.UTF_8
                     )) {
            reader.readLine(); // Skip the header.

            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }

                List<String> fields = parseCsvLine(line);
                if (fields.size() < 7) {
                    continue;
                }

                int id = Integer.parseInt(fields.get(0));
                String title = fields.get(1);
                String description = fields.get(2);
                Priority priority =
                        Priority.fromString(fields.get(3));
                LocalDate dueDate =
                        fields.get(4).isEmpty()
                                ? null
                                : LocalDate.parse(fields.get(4));
                boolean completed =
                        Boolean.parseBoolean(fields.get(5));
                LocalDateTime createdAt =
                        LocalDateTime.parse(fields.get(6));

                tasks.add(
                        new Task(
                                id,
                                title,
                                description,
                                priority,
                                dueDate,
                                completed,
                                createdAt
                        )
                );
            }
        }

        return tasks;
    }

    public void save(List<Task> tasks) throws IOException {
        Path parent = filePath.getParent();
        if (parent != null && !Files.exists(parent)) {
            Files.createDirectories(parent);
        }

        try (BufferedWriter writer =
                     Files.newBufferedWriter(
                             filePath,
                             StandardCharsets.UTF_8
                     )) {
            writer.write(HEADER);
            writer.newLine();

            for (Task task : tasks) {
                String dueDate =
                        task.getDueDate() == null
                                ? ""
                                : task.getDueDate().toString();

                String row = String.join(
                        ",",
                        String.valueOf(task.getId()),
                        escapeCsv(task.getTitle()),
                        escapeCsv(task.getDescription()),
                        task.getPriority().name(),
                        dueDate,
                        String.valueOf(task.isCompleted()),
                        task.getFormattedCreatedAt()
                );

                writer.write(row);
                writer.newLine();
            }
        }
    }

    private String escapeCsv(String value) {
        if (value == null) {
            return "\"\"";
        }

        String sanitized =
                value.replace("\r", " ")
                        .replace("\n", " ");

        String escaped =
                sanitized.replace("\"", "\"\"");

        return "\"" + escaped + "\"";
    }

    private List<String> parseCsvLine(String line) {
        List<String> result = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);

            if (inQuotes) {
                if (c == '"') {
                    if (i + 1 < line.length()
                            && line.charAt(i + 1) == '"') {
                        current.append('"');
                        i++;
                    } else {
                        inQuotes = false;
                    }
                } else {
                    current.append(c);
                }
            } else {
                if (c == '"') {
                    inQuotes = true;
                } else if (c == ',') {
                    result.add(current.toString());
                    current.setLength(0);
                } else {
                    current.append(c);
                }
            }
        }

        result.add(current.toString());
        return result;
    }
}
```

The CSV header is:

```csv
id,title,description,priority,dueDate,completed,createdAt
```

CSV fields containing commas or quotes are escaped. The parser reverses that escaping when loading the file.

---

# Step 6: Create `TaskManager.java`

Create this file:

```text
src/com/todo/service/TaskManager.java
```

Type this code:

```java
package com.todo.service;

import com.todo.model.Priority;
import com.todo.model.Task;
import com.todo.storage.TaskStorage;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class TaskManager {
    private final TaskStorage storage;
    private final List<Task> tasks;
    private int nextId;

    public TaskManager(TaskStorage storage) throws IOException {
        this.storage = storage;
        this.tasks = new ArrayList<>(storage.load());
        this.nextId =
                this.tasks.stream()
                        .mapToInt(Task::getId)
                        .max()
                        .orElse(0) + 1;
    }

    public Task addTask(
            String title,
            String description,
            Priority priority,
            LocalDate dueDate
    ) throws IOException {
        Task task =
                new Task(
                        nextId++,
                        title.trim(),
                        description.trim(),
                        priority,
                        dueDate
                );

        tasks.add(task);
        save();
        return task;
    }

    public List<Task> getAllTasks() {
        return tasks.stream()
                .sorted(
                        Comparator.comparing(Task::isCompleted)
                                .thenComparing(
                                        Task::getPriority,
                                        Comparator.reverseOrder()
                                )
                                .thenComparing(Task::getId)
                )
                .collect(Collectors.toList());
    }

    public List<Task> getTasksByCompletion(boolean completed) {
        return getAllTasks().stream()
                .filter(task ->
                        task.isCompleted() == completed
                )
                .collect(Collectors.toList());
    }

    public List<Task> searchTasks(String keyword) {
        String query = keyword.trim().toLowerCase();

        return getAllTasks().stream()
                .filter(task ->
                        task.getTitle()
                                .toLowerCase()
                                .contains(query)
                                || task.getDescription()
                                .toLowerCase()
                                .contains(query)
                )
                .collect(Collectors.toList());
    }

    public Optional<Task> findById(int id) {
        return tasks.stream()
                .filter(task -> task.getId() == id)
                .findFirst();
    }

    public boolean toggleComplete(int id) throws IOException {
        Optional<Task> found = findById(id);
        if (found.isEmpty()) {
            return false;
        }

        Task task = found.get();
        task.setCompleted(!task.isCompleted());
        save();
        return true;
    }

    public boolean updateTask(
            int id,
            String newTitle,
            String newDescription,
            Priority newPriority,
            LocalDate newDueDate,
            boolean clearDueDate
    ) throws IOException {
        Optional<Task> found = findById(id);
        if (found.isEmpty()) {
            return false;
        }

        Task task = found.get();

        if (newTitle != null && !newTitle.isBlank()) {
            task.setTitle(newTitle.trim());
        }

        if (newDescription != null) {
            task.setDescription(newDescription.trim());
        }

        if (newPriority != null) {
            task.setPriority(newPriority);
        }

        if (clearDueDate) {
            task.setDueDate(null);
        } else if (newDueDate != null) {
            task.setDueDate(newDueDate);
        }

        save();
        return true;
    }

    public boolean deleteTask(int id) throws IOException {
        boolean removed =
                tasks.removeIf(task -> task.getId() == id);

        if (removed) {
            save();
        }

        return removed;
    }

    public int clearCompleted() throws IOException {
        int before = tasks.size();
        tasks.removeIf(Task::isCompleted);
        int removed = before - tasks.size();

        if (removed > 0) {
            save();
        }

        return removed;
    }

    private void save() throws IOException {
        storage.save(tasks);
    }
}
```

Every mutation calls `save()` after changing the in-memory list.

The list is sorted as follows:

1. Pending tasks before completed tasks
2. High priority before medium priority before low priority
3. Lower ID before higher ID

---

# Step 7: Create `TodoCLI.java`

Create this file:

```text
src/com/todo/cli/TodoCLI.java
```

Copy this code:

```java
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
            String choice =
                    scanner.nextLine().trim();

            try {
                switch (choice) {
                    case "1" -> handleAddTask();
                    case "2" ->
                            printTasks(
                                    manager.getAllTasks(),
                                    "All Tasks"
                            );
                    case "3" ->
                            printTasks(
                                    manager.getTasksByCompletion(false),
                                    "Pending Tasks"
                            );
                    case "4" ->
                            printTasks(
                                    manager.getTasksByCompletion(true),
                                    "Completed Tasks"
                            );
                    case "5" -> handleToggleComplete();
                    case "6" -> handleEditTask();
                    case "7" -> handleDeleteTask();
                    case "8" -> handleSearchTasks();
                    case "9" -> handleClearCompleted();
                    case "0", "q", "quit", "exit" -> {
                        running = false;
                        System.out.println("Goodbye!");
                    }
                    default ->
                            System.out.println(
                                    "Invalid option. "
                                            + "Please enter a number "
                                            + "from 0 to 9."
                            );
                }
            } catch (IOException e) {
                System.err.println(
                        "Storage error: " + e.getMessage()
                );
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
            System.out.println(
                    "Task title cannot be empty."
            );
            return;
        }

        System.out.print("Description (optional): ");
        String description =
                scanner.nextLine().trim();

        Priority priority =
                promptPriority(
                        "Priority [LOW/MEDIUM/HIGH] "
                                + "(default MEDIUM): ",
                        Priority.MEDIUM
                );

        LocalDate dueDate =
                promptDate(
                        "Due date [YYYY-MM-DD] "
                                + "(optional, press Enter to skip): "
                );

        Task created =
                manager.addTask(
                        title,
                        description,
                        priority,
                        dueDate
                );

        System.out.println(
                "Added task #" + created.getId()
                        + ": " + created.getTitle()
        );
    }

    private void handleToggleComplete()
            throws IOException {
        Integer id =
                promptTaskId(
                        "Enter task ID to toggle completion: "
                );
        if (id == null) {
            return;
        }

        Optional<Task> before = manager.findById(id);
        if (before.isEmpty()) {
            System.out.println("Task #" + id + " not found.");
            return;
        }

        manager.toggleComplete(id);

        String state =
                before.get().isCompleted()
                        ? "COMPLETED"
                        : "PENDING";

        System.out.println(
                "Task #" + id + " marked as "
                        + state + "."
        );
    }

    private void handleEditTask() throws IOException {
        Integer id =
                promptTaskId("Enter task ID to edit: ");
        if (id == null) {
            return;
        }

        Optional<Task> existingOpt =
                manager.findById(id);
        if (existingOpt.isEmpty()) {
            System.out.println(
                    "Task #" + id + " not found."
            );
            return;
        }

        Task existing = existingOpt.get();

        System.out.println(
                "Press Enter to keep current value."
        );

        System.out.print(
                "Title [" + existing.getTitle() + "]: "
        );
        String title = scanner.nextLine();

        System.out.print(
                "Description ["
                        + existing.getDescription()
                        + "]: "
        );
        String descInput = scanner.nextLine();
        String newDesc =
                descInput.isEmpty()
                        ? null
                        : descInput;

        System.out.print(
                "Priority [LOW/MEDIUM/HIGH] ["
                        + existing.getPriority()
                        + "]: "
        );
        String prioInput =
                scanner.nextLine().trim();
        Priority newPriority = null;

        if (!prioInput.isEmpty()) {
            try {
                newPriority =
                        Priority.fromString(prioInput);
            } catch (IllegalArgumentException e) {
                System.out.println(
                        e.getMessage()
                                + " Keeping existing priority."
                );
            }
        }

        System.out.print(
                "Due date [YYYY-MM-DD, or 'none' to clear] ["
                        + existing.getFormattedDueDate()
                        + "]: "
        );
        String dateInput =
                scanner.nextLine().trim();

        LocalDate newDueDate = null;
        boolean clearDueDate = false;

        if (dateInput.equalsIgnoreCase("none")) {
            clearDueDate = true;
        } else if (!dateInput.isEmpty()) {
            try {
                newDueDate =
                        LocalDate.parse(dateInput);
            } catch (DateTimeParseException e) {
                System.out.println(
                        "Invalid date format."
                                + " Keeping existing due date."
                );
            }
        }

        manager.updateTask(
                id,
                title,
                newDesc,
                newPriority,
                newDueDate,
                clearDueDate
        );

        System.out.println(
                "Updated task #" + id + "."
        );
    }

    private void handleDeleteTask()
            throws IOException {
        Integer id =
                promptTaskId(
                        "Enter task ID to delete: "
                );
        if (id == null) {
            return;
        }

        if (manager.deleteTask(id)) {
            System.out.println(
                    "Deleted task #" + id + "."
            );
        } else {
            System.out.println(
                    "Task #" + id + " not found."
            );
        }
    }

    private void handleSearchTasks() {
        System.out.print("Search keyword: ");
        String keyword =
                scanner.nextLine().trim();

        if (keyword.isEmpty()) {
            System.out.println(
                    "Please enter a keyword."
            );
            return;
        }

        printTasks(
                manager.searchTasks(keyword),
                "Search Results for \"" + keyword + "\""
        );
    }

    private void handleClearCompleted()
            throws IOException {
        int removed = manager.clearCompleted();
        System.out.println(
                "Cleared " + removed
                        + " completed task(s)."
        );
    }

    private void printTasks(
            List<Task> tasks,
            String heading
    ) {
        System.out.println();
        System.out.println(
                "--- " + heading
                        + " (" + tasks.size() + ") ---"
        );

        if (tasks.isEmpty()) {
            System.out.println("No tasks found.");
            return;
        }

        System.out.printf(
                "%-4s %-6s %-8s %-12s %-28s %s%n",
                "ID",
                "DONE",
                "PRIORITY",
                "DUE DATE",
                "TITLE",
                "DESCRIPTION"
        );
        System.out.println("-".repeat(86));

        for (Task task : tasks) {
            String status =
                    task.isCompleted()
                            ? "[x]"
                            : "[ ]";

            System.out.printf(
                    "%-4d %-6s %-8s %-12s %-28s %s%n",
                    task.getId(),
                    status,
                    task.getPriority(),
                    task.getFormattedDueDate(),
                    truncate(task.getTitle(), 28),
                    truncate(task.getDescription(), 35)
            );
        }
    }

    private Priority promptPriority(
            String prompt,
            Priority defaultPriority
    ) {
        while (true) {
            System.out.print(prompt);
            String input =
                    scanner.nextLine().trim();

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
            String input =
                    scanner.nextLine().trim();

            if (input.isEmpty()) {
                return null;
            }

            try {
                return LocalDate.parse(input);
            } catch (DateTimeParseException e) {
                System.out.println(
                        "Invalid date."
                                + " Please use YYYY-MM-DD format "
                                + "(e.g. 2026-12-31)."
                );
            }
        }
    }

    private Integer promptTaskId(String prompt) {
        System.out.print(prompt);
        String input =
                scanner.nextLine().trim();

        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException e) {
            System.out.println(
                    "Invalid ID."
                            + " Please enter a numeric task ID."
            );
            return null;
        }
    }

    private String truncate(
            String text,
            int maxLength
    ) {
        if (text == null) {
            return "";
        }

        if (text.length() <= maxLength) {
            return text;
        }

        return text.substring(0, maxLength - 3)
                + "...";
    }
}
```

---

# Step 8: Create `Main.java`

Create this file:

```text
src/com/todo/Main.java
```

Type this code:

```java
package com.todo;

import com.todo.cli.TodoCLI;
import com.todo.service.TaskManager;
import com.todo.storage.TaskStorage;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;

public class Main {
    public static void main(String[] args) {
        Path storagePath =
                args.length > 0
                        ? Paths.get(args[0])
                        : Paths.get("data", "tasks.csv");

        try {
            TaskStorage storage =
                    new TaskStorage(storagePath);

            TaskManager manager =
                    new TaskManager(storage);

            TodoCLI cli =
                    new TodoCLI(manager);

            cli.start();
        } catch (IOException e) {
            System.err.println(
                    "Failed to initialize task storage at "
                            + storagePath
                            + ": "
                            + e.getMessage()
            );
            System.exit(1);
        }
    }
}
```

Startup behavior:

1. Read the optional CSV path.
2. Default to `data/tasks.csv`.
3. Create the storage object.
4. Load tasks into the task manager.
5. Connect the task manager to the CLI.
6. Start the menu loop.

---

# Step 9: Create the default CSV file

Create this file:

```text
data/tasks.csv
```

For an empty app, type only this line:

```csv
id,title,description,priority,dueDate,completed,createdAt
```

You can also add a starting task. Remember that every CSV line must contain all seven fields:

```csv
id,title,description,priority,dueDate,completed,createdAt
1,"Hello","",MEDIUM,2026-11-29,false,2026-11-28T17:26:50.54908
```

Do not quote `dueDate`, `completed`, or `createdAt`.

Description text and title text should be CSV-escaped:

- Surround text fields with quotes
- Double an embedded quote: `"Hello ""friend"""`
- Replace line breaks with spaces

---

# Step 10: Add `run.sh`

Create this file:

```text
run.sh
```

Type:

```bash
#!/usr/bin/env bash

set -e

mkdir -p out

javac -d out $(find src -name "*.java")

java -cp out com.todo.Main "$@"
```

Make it executable:

```bash
chmod +x run.sh
```

This script:

1. Stops if a command fails.
2. Creates the `out` folder.
3. Finds all Java source files.
4. Compiles them into `out`.
5. Starts `com.todo.Main`.
6. Forwards extra arguments to the Java program.

---

# Step 11: Add `run.bat`

Create this file:

```text
run.bat
```

Type:

```bat
@echo off

if not exist out mkdir out

javac -d out ^
    src\com\todo\model\*.java ^
    src\com\todo\storage\*.java ^
    src\com\todo\service\*.java ^
    src\com\todo\cli\*.java ^
    src\com\todo\Main.java

if errorlevel 1 exit /b 1

java -cp out com.todo.Main %*
```

This script performs the same build and run steps on Windows.

---

# Step 12: Compile manually

If you do not want to use a launcher script, compile every source manually.

macOS or Linux:

```bash
javac -d out $(find src -name "*.java")
```

Windows:

```cmd
javac -d out src\com\todo\model\*.java src\com\todo\storage\*.java src\com\todo\service\*.java src\com\todo\cli\*.java src\com\todo\Main.java
```

If compilation succeeds, no success message is printed.

---

# Step 13: Run the app

macOS or Linux:

```bash
./run.sh
```

Or run the compiled classes:

```bash
java -cp out com.todo.Main
```

Windows:

```cmd
run.bat
```

Or run:

```cmd
java -cp out com.todo.Main
```

The app will print the menu and wait for an option.

---

# Step 14: Try every feature

## Add a task

Enter `1`, then type:

```text
Title: Finish README
Description (optional): Explain the Java todo project
Priority [LOW/MEDIUM/HIGH] (default MEDIUM): HIGH
Due date [YYYY-MM-DD] (optional, press Enter to skip): 2026-12-31
```

The app creates and immediately saves the task.

## List all tasks

Enter `2`.

## List pending tasks

Enter `3`.

## List completed tasks

Enter `4`.

## Toggle completion

Enter `5`, then type the task ID:

```text
Enter task ID to toggle completion: 1
```

If the task was pending, it becomes completed. If it was completed, it becomes pending.

## Edit a task

Enter `6`, then type the task ID.

Press Enter to keep a value.

To clear the due date, type:

```text
none
```

## Delete a task

Enter `7`, then type the task ID.

## Search tasks

Enter `8`, then enter a keyword:

```text
Search keyword: readme
```

The search is case-insensitive and checks titles and descriptions.

## Clear completed tasks

Enter `9`.

The app removes every completed task and reports the count.

## Exit

Enter `0`, `q`, `quit`, or `exit`.

---

# Step 15: Use a custom CSV file

To store data somewhere else:

```bash
java -cp out com.todo.Main my-tasks.csv
```

With the launcher:

```bash
./run.sh my-tasks.csv
```

On Windows:

```cmd
java -cp out com.todo.Main my-tasks.csv
run.bat my-tasks.csv
```

The parent folder is created automatically when the file is saved.

---

# Final project structure

```text
java-terminal-todo/
├── README.md
├── run.sh
├── run.bat
├── data/
│   └── tasks.csv
├── out/
└── src/
    └── com/
        └── todo/
            ├── Main.java
            ├── cli/
            │   └── TodoCLI.java
            ├── model/
            │   ├── Priority.java
            │   └── Task.java
            ├── service/
            │   └── TaskManager.java
            └── storage/
                └── TaskStorage.java
```

---

# How to continue recreating it yourself

Type the files in this order:

1. `Priority.java`
2. `Task.java`
3. `TaskStorage.java`
4. `TaskManager.java`
5. `TodoCLI.java`
6. `Main.java`
7. `tasks.csv`
8. `run.sh` or `run.bat`

The direction of the dependencies is:

```text
Main
  -> TaskStorage
  -> TaskManager
  -> TodoCLI

TodoCLI -> TaskManager -> TaskStorage -> tasks.csv
```

When a task is changed, the flow is:

```text
user types in terminal
  -> TodoCLI
  -> TaskManager changes the task
  -> TaskStorage rewrites the CSV file
  -> task is listed or reported
```

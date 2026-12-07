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
    private static final String HEADER = "id,title,description,priority,dueDate,completed,createdAt";
    private final Path filePath;

    public TaskStorage(Path filePath) {
        this.filePath = filePath;
    }

    public List<Task> load() throws IOException {
        List<Task> tasks = new ArrayList<>();
        if (!Files.exists(filePath)) {
            return tasks;
        }

        try (BufferedReader reader = Files.newBufferedReader(filePath, StandardCharsets.UTF_8)) {
            String line = reader.readLine(); // skip header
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
                Priority priority = Priority.fromString(fields.get(3));
                LocalDate dueDate = fields.get(4).isEmpty() ? null : LocalDate.parse(fields.get(4));
                boolean completed = Boolean.parseBoolean(fields.get(5));
                LocalDateTime createdAt = LocalDateTime.parse(fields.get(6));
                tasks.add(new Task(id, title, description, priority, dueDate, completed, createdAt));
            }
        }
        return tasks;
    }

    public void save(List<Task> tasks) throws IOException {
        Path parent = filePath.getParent();
        if (parent != null && !Files.exists(parent)) {
            Files.createDirectories(parent);
        }

        try (BufferedWriter writer = Files.newBufferedWriter(filePath, StandardCharsets.UTF_8)) {
            writer.write(HEADER);
            writer.newLine();
            for (Task task : tasks) {
                String dueDate = task.getDueDate() == null ? "" : task.getDueDate().toString();
                String row = String.join(",",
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
        String sanitized = value.replace("\r", " ").replace("\n", " ");
        String escaped = sanitized.replace("\"", "\"\"");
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
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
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

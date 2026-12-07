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
        this.nextId = this.tasks.stream()
                .mapToInt(Task::getId)
                .max()
                .orElse(0) + 1;
    }

    public Task addTask(String title, String description, Priority priority, LocalDate dueDate) throws IOException {
        Task task = new Task(nextId++, title.trim(), description.trim(), priority, dueDate);
        tasks.add(task);
        save();
        return task;
    }

    public List<Task> getAllTasks() {
        return tasks.stream()
                .sorted(Comparator.comparing(Task::isCompleted)
                        .thenComparing(Task::getPriority, Comparator.reverseOrder())
                        .thenComparing(Task::getId))
                .collect(Collectors.toList());
    }

    public List<Task> getTasksByCompletion(boolean completed) {
        return getAllTasks().stream()
                .filter(t -> t.isCompleted() == completed)
                .collect(Collectors.toList());
    }

    public List<Task> searchTasks(String keyword) {
        String query = keyword.trim().toLowerCase();
        return getAllTasks().stream()
                .filter(t -> t.getTitle().toLowerCase().contains(query)
                        || t.getDescription().toLowerCase().contains(query))
                .collect(Collectors.toList());
    }

    public Optional<Task> findById(int id) {
        return tasks.stream().filter(t -> t.getId() == id).findFirst();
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

    public boolean updateTask(int id, String newTitle, String newDescription, Priority newPriority, LocalDate newDueDate, boolean clearDueDate) throws IOException {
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
        boolean removed = tasks.removeIf(t -> t.getId() == id);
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

package com.todo;

import com.todo.cli.TodoCLI;
import com.todo.service.TaskManager;
import com.todo.storage.TaskStorage;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;

public class Main {
    public static void main(String[] args) {
        Path storagePath = args.length > 0
                ? Paths.get(args[0])
                : Paths.get("data", "tasks.csv");

        try {
            TaskStorage storage = new TaskStorage(storagePath);
            TaskManager manager = new TaskManager(storage);
            TodoCLI cli = new TodoCLI(manager);
            cli.start();
        } catch (IOException e) {
            System.err.println("Failed to initialize task storage at " + storagePath + ": " + e.getMessage());
            System.exit(1);
        }
    }
}

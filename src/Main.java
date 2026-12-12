import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.Scanner;

// The terminal menu for the to-do list.
public class Main {
    // Shared task list and input scanner.
    static TaskList taskList = new TaskList();
    static Scanner input = new Scanner(System.in);
    static final String FILE_NAME = "todo.txt";

    // Opens todo.txt if it exists and runs the menu until exit.
    public static void main(String[] args) {
        File todoFile = new File(FILE_NAME);
        if (todoFile.exists()) {
            openFile();
        }
        int choice = -1;
        while (choice != 0) {
            clearScreen();
            printMenu();
            choice = readNumber("Choose an option: ");

            // Switches between the numbered menu options.
            switch (choice) {
                case 1:
                    addTask();
                    break;
                case 2:
                    viewTasks();
                    break;
                case 3:
                    markTaskDone();
                    break;
                case 4:
                    deleteTask();
                    break;
                case 5:
                    searchTasks();
                    break;
                case 0:
                    System.out.println("Goodbye!");
                    break;
                default:
                    System.out.println("Invalid option.");
            }
            // Wait before clearing so the result stays visible.
            if (choice != 0) {
                readText("Press Enter to continue...");
            }
        }
        input.close();
    }

    // Clears the terminal screen.
    static void clearScreen() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }

    // Prints the numbered menu.
    static void printMenu() {
        System.out.println("=== TODO LIST ===");
        System.out.println("1. Add task");
        System.out.println("2. View tasks");
        System.out.println("3. Mark task as done");
        System.out.println("4. Delete task");
        System.out.println("5. Search tasks");
        System.out.println("0. Exit");
    }

    // Adds a task and saves it to todo.txt.
    static void addTask() {
        if (!createTodoFile()) {
            return;
        }
        String title = readText("Task title: ");
        if (title.length() == 0) {
            System.out.println("Title cannot be empty.");
            return;
        }
        taskList.add(new Task(title));
        System.out.println("Task added.");
        saveToFile();
    }

    // Creates todo.txt if missing and reports whether it succeeded.
    static boolean createTodoFile() {
        File file = new File(FILE_NAME);
        if (file.exists()) {
            return true;
        }
        try {
            if (file.createNewFile()) {
                return true;
            }
            System.out.println("Could not create " + FILE_NAME + ".");
            return false;
        } catch (IOException e) {
            System.out.println("Could not create " + FILE_NAME + ".");
            return false;
        }
    }

    // Prints every task with a one-based number.
    static void viewTasks() {
        if (taskList.size() == 0) {
            System.out.println("No tasks yet.");
            return;
        }
        for (int i = 0; i < taskList.size(); i++) {
            // toString adds the done or not-done mark.
            System.out.println((i + 1) + ". " + taskList.get(i));
        }
    }

    // Marks the chosen task as done.
    static void markTaskDone() {
        int index = readTaskIndex();
        if (index == -1) {
            return;
        }
        taskList.markDone(index);
        System.out.println("Task marked as done.");
        saveToFile();
    }

    // Deletes the chosen task.
    static void deleteTask() {
        int index = readTaskIndex();
        if (index == -1) {
            return;
        }
        taskList.remove(index);
        System.out.println("Task deleted.");
        saveToFile();
    }

    // Lists tasks whose titles contain the search word.
    static void searchTasks() {
        String word = readText("Search for: ");
        if (word.length() == 0) {
            System.out.println("Search word cannot be empty.");
            return;
        }
        ArrayList<Task> matchingTasks = taskList.search(word);
        if (matchingTasks.size() == 0) {
            System.out.println("No tasks match.");
            return;
        }
        for (Task task : matchingTasks) {
            System.out.println("- " + task);
        }
    }

    // Saves the complete task list to todo.txt.
    static void saveToFile() {
        if (TaskFile.save(taskList, FILE_NAME)) {
            System.out.println("Saved to " + FILE_NAME + ".");
        } else {
            System.out.println("Could not save " + FILE_NAME + ".");
        }
    }

    // Opens todo.txt and loads its tasks if valid.
    static boolean openFile() {
        File file = new File(FILE_NAME);
        if (file.exists()) {
            TaskList loadedList = TaskFile.load(FILE_NAME);
            if (loadedList == null) {
                System.out.println(FILE_NAME + " is not a to-do list file, so it was not used.");
                return false;
            }
            taskList = loadedList;
            System.out.println("Opened " + FILE_NAME + " (" + taskList.size() + " task(s)).");
        }
        return true;
    }

    // Reads and validates a one-based task number.
    static int readTaskIndex() {
        viewTasks();
        if (taskList.size() == 0) {
            return -1;
        }
        int index = readNumber("Task number: ") - 1;
        if (!taskList.isValidIndex(index)) {
            System.out.println("There is no task with that number.");
            return -1;
        }
        return index;
    }

    // Prints a prompt and returns the line entered by the user.
    static String readText(String prompt) {
        System.out.print(prompt);
        System.out.flush();
        return input.nextLine();
    }

    // Prints a prompt and reads a whole number safely.
    static int readNumber(String prompt) {
        System.out.print(prompt);
        System.out.flush();
        int number;
        try {
            number = input.nextInt();
        } catch (InputMismatchException e) {
            number = -1;
        }
        // nextInt leaves the rest of the line (and any bad text) behind, so clear it.
        input.nextLine();
        return number;
    }
}

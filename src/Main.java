import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.Scanner;

/**
 * The terminal menu for the to-do list.
 *
 * This class only talks to the user: it prints messages and reads input.
 * The work on the tasks is done by TaskList, and saving/loading by TaskFile.
 * Keeping these apart means each class has one job and can be tested on its own.
 */
public class Main {
    // Global variables (Week 3) because every menu method needs the same list and Scanner.
    static TaskList list = new TaskList();
    static Scanner input = new Scanner(System.in);

    /** Shows the menu again and again until the user chooses 0. */
    public static void main(String[] args) {
        int choice = -1;
        while (choice != 0) {
            printMenu();
            choice = readNumber("Choose an option: ");

            // A switch is used instead of an if-else ladder because there is one
            // value (choice) compared against many fixed numbers (Week 1).
            switch (choice) {
                case 1:
                    addTask();
                    break;
                case 2:
                    viewTasks();
                    break;
                case 3:
                    markDone();
                    break;
                case 4:
                    deleteTask();
                    break;
                case 5:
                    searchTasks();
                    break;
                case 6:
                    saveToFile();
                    break;
                case 7:
                    loadFromFile();
                    break;
                case 0:
                    System.out.println("Goodbye!");
                    break;
                default:
                    System.out.println("Invalid option.");
            }
        }
        input.close();
    }

    static void printMenu() {
        System.out.println();
        System.out.println("=== TODO LIST ===");
        System.out.println("1. Add task");
        System.out.println("2. View tasks");
        System.out.println("3. Mark task as done");
        System.out.println("4. Delete task");
        System.out.println("5. Search tasks");
        System.out.println("6. Save to file");
        System.out.println("7. Load from file");
        System.out.println("0. Exit");
    }

    /**
     * Asks for a title and an optional due date.
     * No due date makes a SimpleTask; a due date makes a DeadlineTask.
     */
    static void addTask() {
        String title = readText("Task title: ");
        if (title.length() == 0) {
            System.out.println("Title cannot be empty.");
            return;
        }
        String dueDate = readText("Due date (press Enter for none): ");
        if (dueDate.length() == 0) {
            list.add(new SimpleTask(title));
        } else {
            list.add(new DeadlineTask(title, dueDate));
        }
        System.out.println("Task added.");
    }

    /** Prints every task with its number. People count from 1, arrays count from 0. */
    static void viewTasks() {
        if (list.size() == 0) {
            System.out.println("No tasks yet.");
            return;
        }
        for (int i = 0; i < list.size(); i++) {
            // println calls toString, so a DeadlineTask also shows its date (polymorphism).
            System.out.println((i + 1) + ". " + list.get(i));
        }
    }

    static void markDone() {
        int index = readTaskIndex();
        if (index == -1) {
            return;
        }
        list.markDone(index);
        System.out.println("Task marked as done.");
    }

    static void deleteTask() {
        int index = readTaskIndex();
        if (index == -1) {
            return;
        }
        list.remove(index);
        System.out.println("Task deleted.");
    }

    static void searchTasks() {
        String word = readText("Search for: ");
        if (word.length() == 0) {
            System.out.println("Search word cannot be empty.");
            return;
        }
        ArrayList<Task> found = list.search(word);
        if (found.size() == 0) {
            System.out.println("No tasks match.");
            return;
        }
        for (Task task : found) {
            System.out.println("- " + task);
        }
    }

    static void saveToFile() {
        String fileName = readFileName();
        if (fileName.length() == 0) {
            return;
        }
        if (TaskFile.save(list, fileName)) {
            System.out.println("Saved " + list.size() + " task(s) to " + fileName);
        } else {
            System.out.println("Could not save the file.");
        }
    }

    /** Replaces the current list with the one in the file, but only if the file loaded correctly. */
    static void loadFromFile() {
        String fileName = readFileName();
        if (fileName.length() == 0) {
            return;
        }
        TaskList loaded = TaskFile.load(fileName);
        if (loaded == null) {
            System.out.println("Could not load " + fileName + ". Your current list is unchanged.");
            return;
        }
        list = loaded;
        System.out.println("Loaded " + list.size() + " task(s) from " + fileName);
    }

    /**
     * Asks for a file name and adds ".txt" if the user left it off.
     * Returns "" (and says why) when nothing was typed.
     */
    static String readFileName() {
        String fileName = readText("File name: ");
        if (fileName.length() == 0) {
            System.out.println("File name cannot be empty.");
            return "";
        }
        if (!fileName.contains(".txt")) {
            fileName = fileName + ".txt";
        }
        return fileName;
    }

    /**
     * Shows the tasks and asks the user to pick one.
     * Returns the array index of that task, or -1 if the list is empty or the number is wrong.
     * markDone and deleteTask both use this, so the checking code is written only once.
     */
    static int readTaskIndex() {
        viewTasks();
        if (list.size() == 0) {
            return -1;
        }
        int index = readNumber("Task number: ") - 1;
        if (!list.isValidIndex(index)) {
            System.out.println("There is no task with that number.");
            return -1;
        }
        return index;
    }

    /** Prints the prompt and returns the line the user types. */
    static String readText(String prompt) {
        System.out.print(prompt);
        System.out.flush();
        return input.nextLine();
    }

    /**
     * Prints the prompt and reads a whole number.
     * If the user types letters, nextInt throws an InputMismatchException (Lecture 10).
     * We catch it and return -1, so the program says "Invalid option" instead of crashing.
     */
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

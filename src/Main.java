import java.io.File;
import java.io.IOException;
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
    // static because main is static and every menu method uses the same list and Scanner.
    static TaskList taskList = new TaskList();
    // One Scanner for the whole program: closing a second one on System.in would close the input.
    static Scanner input = new Scanner(System.in);
    // final because the program always uses this one file; written once so it cannot be mistyped.
    static final String FILE_NAME = "todo.txt";
    // Set to false when todo.txt holds something that is not a to-do list, so it is never saved over.
    static boolean fileIsUsable = true;

    /**
     * Opens todo.txt if it is there, then shows the menu again and again until the user chooses 0.
     * The file is opened first because saving replaces the whole file: without loading it,
     * the first automatic save would wipe out the tasks from last time.
     */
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

            // A switch reads more clearly than a chain of if/else when one number picks the action.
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
            // Wait before the screen is cleared again, so the user can read the result.
            if (choice != 0) {
                readText("Press Enter to continue...");
            }
        }
        input.close();
    }

    /**
     * Clears the terminal so the menu always starts at the top of an empty screen.
     * "\033[H\033[2J" is a special code the terminal understands: move the cursor
     * to the top-left, then clear everything. flush() sends it to the screen straight away.
     */
    static void clearScreen() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }

    /**
     * Prints the menu. Options are numbered so the user types one number,
     * which is quicker than typing a command and simple to check.
     * 0 is Exit so it stays the same however many options are added above it.
     */
    static void printMenu() {
        System.out.println("=== TODO LIST ===");
        System.out.println("1. Add task");
        System.out.println("2. View tasks");
        System.out.println("3. Mark task as done");
        System.out.println("4. Delete task");
        System.out.println("5. Search tasks");
        System.out.println("0. Exit");
    }

    /**
     * Adds a normal or important task and saves it to the file straight away,
     * so nothing is lost if the program closes.
     * An empty title is refused because an empty task means nothing.
     * The answer to "Important?" must be y or n, so a typo does not silently pick one.
     */
    static void addTask() {
        if (!createTodoFile()) {
            return;
        }
        String title = readText("Task title: ");
        if (title.length() == 0) {
            System.out.println("Title cannot be empty.");
            return;
        }
        String answer = readText("Important? (y/n): ");
        Task task;
        if (answer.equals("y")) {
            task = new ImportantTask(title);
        } else if (answer.equals("n")) {
            task = new NormalTask(title);
        } else {
            System.out.println("Please answer y or n. The task was not added.");
            return;
        }
        // The list stores both kinds as Task, so nothing below needs to know which one it is.
        taskList.add(task);
        System.out.println("Task added.");
        saveToFile();
    }

    /**
     * Makes sure todo.txt exists before the first task is added, and says so if it cannot be made.
     * Checking first means the user finds out about a problem (for example a read-only folder)
     * before typing a task, not after.
     * createNewFile returns false if the file could not be made, and throws IOException on errors
     * (Lecture 10), so both cases give the same message.
     */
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

    /** Prints every task with its number. People count from 1, arrays count from 0. */
    static void viewTasks() {
        if (taskList.size() == 0) {
            System.out.println("No tasks yet.");
            return;
        }
        for (int i = 0; i < taskList.size(); i++) {
            // Printing a task calls its own toString, so important tasks show their label (polymorphism).
            System.out.println((i + 1) + ". " + taskList.get(i));
        }
    }

    /**
     * Marks the chosen task as done.
     * readTaskIndex has already checked the number, so -1 is the only "stop" signal needed here.
     */
    static void markTaskDone() {
        int index = readTaskIndex();
        if (index == -1) {
            return;
        }
        taskList.markDone(index);
        System.out.println("Task marked as done.");
        saveToFile();
    }

    /** Deletes the chosen task. Uses the same readTaskIndex check as markTaskDone. */
    static void deleteTask() {
        int index = readTaskIndex();
        if (index == -1) {
            return;
        }
        taskList.remove(index);
        System.out.println("Task deleted.");
        saveToFile();
    }

    /**
     * Lists the tasks whose title contains the word the user types.
     * An empty word is refused because every title "contains" the empty text,
     * so it would match everything and not be a real search.
     */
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

    /**
     * Saves the whole list to todo.txt, replacing what was there before.
     * Called after every change, so the file always matches the list on screen.
     */
    static void saveToFile() {
        // Bug found in testing (TC-017): without this check, adding a task wiped out a file we could not read.
        if (!fileIsUsable) {
            System.out.println(FILE_NAME + " was not changed, because it is not a to-do list file.");
            return;
        }
        if (TaskFile.save(taskList, FILE_NAME)) {
            System.out.println("Saved to " + FILE_NAME + ".");
        } else {
            System.out.println("Could not save " + FILE_NAME + ".");
        }
    }

    /**
     * Loads the tasks from todo.txt at start-up.
     * Returns false (and keeps the empty list) if the file is not a to-do list,
     * so the program still starts instead of crashing on a bad file.
     * It also marks the file as not usable, so saving can never overwrite what it holds.
     */
    static boolean openFile() {
        File file = new File(FILE_NAME);
        if (file.exists()) {
            TaskList loadedList = TaskFile.load(FILE_NAME);
            if (loadedList == null) {
                System.out.println(FILE_NAME + " is not a to-do list file, so it was not used.");
                fileIsUsable = false;
                return false;
            }
            taskList = loadedList;
            System.out.println("Opened " + FILE_NAME + " (" + taskList.size() + " task(s)).");
        }
        return true;
    }

    /**
     * Shows the tasks and asks the user to pick one.
     * Returns the array index of that task, or -1 if the list is empty or the number is wrong.
     * markTaskDone and deleteTask both use this, so the checking code is written only once.
     */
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

    /**
     * Prints the prompt and returns the line the user types.
     * flush() makes sure the prompt is on screen before the program waits for input.
     */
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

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
    static TaskList taskList = new TaskList();
    static Scanner input = new Scanner(System.in);

    // The list is always saved to and loaded from this one file, so the user never has to
    // type a file name and cannot mistype one. It is created in the folder the program runs from.
    static String todoFileName = "todo.txt";

    /** Shows the menu again and again until the user chooses 0. */
    public static void main(String[] args) {
        int choice = -1;
        while (choice != 0) {
            clearScreen();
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
                    markTaskDone();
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
            // Wait before the screen is cleared, otherwise the result
            // (for example the list of tasks) would disappear straight away.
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
        System.out.println("6. Save to " + todoFileName);
        System.out.println("7. Load from " + todoFileName);
        System.out.println("0. Exit");
    }

    /** Asks for a title and adds the task, unless the title is empty (an empty task means nothing). */
    static void addTask() {
        String title = readText("Task title: ");
        if (title.length() == 0) {
            System.out.println("Title cannot be empty.");
            return;
        }
        taskList.add(new Task(title));
        System.out.println("Task added.");
    }

    /** Prints every task with its number. People count from 1, arrays count from 0. */
    static void viewTasks() {
        if (taskList.size() == 0) {
            System.out.println("No tasks yet.");
            return;
        }
        for (int i = 0; i < taskList.size(); i++) {
            // println calls the task's toString, which adds the [x] or [ ] mark.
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
    }

    /** Deletes the chosen task. Uses the same readTaskIndex check as markTaskDone. */
    static void deleteTask() {
        int index = readTaskIndex();
        if (index == -1) {
            return;
        }
        taskList.remove(index);
        System.out.println("Task deleted.");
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

    /** Saves the list to todo.txt, replacing what was in the file before. */
    static void saveToFile() {
        if (TaskFile.save(taskList, todoFileName)) {
            System.out.println("Saved " + taskList.size() + " task(s) to " + todoFileName);
        } else {
            System.out.println("Could not save " + todoFileName + ".");
        }
    }

    /**
     * Replaces the current list with the one in todo.txt.
     * The new list is only used if the whole file loaded correctly, so a missing
     * or broken file never wipes out the tasks the user already has.
     */
    static void loadFromFile() {
        TaskList loadedList = TaskFile.load(todoFileName);
        if (loadedList == null) {
            System.out.println("Could not load " + todoFileName + ". Your current list is unchanged.");
            return;
        }
        taskList = loadedList;
        System.out.println("Loaded " + taskList.size() + " task(s) from " + todoFileName);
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

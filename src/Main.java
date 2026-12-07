import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Scanner;

public class Main {
    static Task[] tasks = new Task[10];
    static int count = 0;
    static Scanner input = new Scanner(System.in);

    public static void main(String[] args) {
        int choice = -1;
        while (choice != 0) {
            System.out.println();
            System.out.println("=== TODO LIST ===");
            System.out.println("1. Add task");
            System.out.println("2. View tasks");
            System.out.println("3. Mark task as done");
            System.out.println("4. Delete task");
            System.out.println("5. Save to file");
            System.out.println("0. Exit");
            choice = readNumber("Choose an option: ");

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
                    saveToFile();
                    break;
                case 0:
                    System.out.println("Goodbye!");
                    break;
                default:
                    System.out.println("Invalid option.");
            }
        }
    }

    static void addTask() {
        if (count == tasks.length) {
            System.out.println("The list is full.");
            return;
        }
        System.out.print("Task title: ");
        System.out.flush();
        String title = input.nextLine().trim();
        if (title.isEmpty()) {
            System.out.println("Title cannot be empty.");
            return;
        }
        tasks[count] = new Task(title);
        count++;
        System.out.println("Task added.");
    }

    static void viewTasks() {
        if (count == 0) {
            System.out.println("No tasks yet.");
            return;
        }
        for (int i = 0; i < count; i++) {
            System.out.println((i + 1) + ". " + tasks[i]);
        }
    }

    static void markDone() {
        int index = readTaskNumber();
        if (index == -1) {
            return;
        }
        tasks[index].done = true;
        System.out.println("Task marked as done.");
    }

    static void deleteTask() {
        int index = readTaskNumber();
        if (index == -1) {
            return;
        }
        // shift every later task one place left to fill the gap
        for (int i = index; i < count - 1; i++) {
            tasks[i] = tasks[i + 1];
        }
        count--;
        tasks[count] = null;
        System.out.println("Task deleted.");
    }

    // Writes every task to a text file with the name the user chooses.
    static void saveToFile() {
        System.out.print("File name: ");
        System.out.flush();
        String fileName = input.nextLine().trim();
        if (fileName.isEmpty()) {
            System.out.println("File name cannot be empty.");
            return;
        }
        if (!fileName.endsWith(".txt")) {
            fileName = fileName + ".txt";
        }
        try {
            File myFile = new File(fileName);
            FileWriter myWriter = new FileWriter(myFile);
            for (int i = 0; i < count; i++) {
                myWriter.write((i + 1) + ". " + tasks[i] + "\n");
            }
            myWriter.close();
            System.out.println("Saved " + count + " task(s) to " + fileName);
        } catch (IOException e) {
            System.out.println("Could not save the file: " + e.getMessage());
        }
    }

    // Returns the array index of the task the user picks, or -1 if the number is not valid.
    static int readTaskNumber() {
        viewTasks();
        if (count == 0) {
            return -1;
        }
        int number = readNumber("Task number: ");
        if (number < 1 || number > count) {
            System.out.println("There is no task with that number.");
            return -1;
        }
        return number - 1;
    }

    // Returns -1 when the input is not a whole number, so the menu shows "Invalid option."
    static int readNumber(String prompt) {
        System.out.print(prompt);
        System.out.flush();
        String text = input.nextLine().trim();
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}

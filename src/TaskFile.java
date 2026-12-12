import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Scanner;

// Saves and loads to-do task files.
public class TaskFile {

    // Saves the task list to the file.
    public static boolean save(TaskList taskList, String fileName) {
        try {
            File file = new File(fileName);
            FileWriter writer = new FileWriter(file);
            for (int i = 0; i < taskList.size(); i++) {
                Task task = taskList.get(i);
                writer.write(task.getTitle() + "\n");
                writer.write(task.isDone() + "\n");
            }
            writer.close();
            return true;
        } catch (IOException e) {
            // The file could not be written.
            return false;
        }
    }

    // Loads a task list or returns null if the file is invalid.
    public static TaskList load(String fileName) {
        TaskList taskList = new TaskList();
        // Reader is closed after loading.
        Scanner reader = null;
        try {
            File file = new File(fileName);
            reader = new Scanner(file);
            while (reader.hasNextLine()) {
                String title = reader.nextLine();
                String doneText = reader.nextLine();

                // The done value must be true or false.
                if (!doneText.equals("true") && !doneText.equals("false")) {
                    return null;
                }

                Task task = new Task(title);
                if (doneText.equals("true")) {
                    task.markDone();
                }
                taskList.add(task);
            }
        } catch (FileNotFoundException e) {
            return null;
        } catch (Exception e) {
            // The file has an invalid format.
            return null;
        } finally {
            // Close the reader if it was opened.
            if (reader != null) {
                reader.close();
            }
        }
        return taskList;
    }
}

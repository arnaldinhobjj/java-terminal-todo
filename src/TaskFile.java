import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Scanner;

/**
 * Saves a TaskList to a text file and loads it back (Lecture 10).
 *
 * Each task takes 2 lines in the file, always in this order:
 *   title
 *   done      (true or false)
 * Using one line per value means loading only needs nextLine(), with no
 * splitting of text, and a person can still read the file in any text editor.
 *
 * The file name is a parameter (not fixed here) so the tests can use their own
 * file and never overwrite the user's todo.txt.
 */
public class TaskFile {

    /**
     * Writes every task to the file, replacing what was there before.
     * Returns true or false instead of printing, so this class never talks to the
     * user; Main decides what message to show.
     */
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
            // For example, the folder is read-only or a folder already has this name.
            return false;
        }
    }

    /**
     * Reads the tasks from the file into a new TaskList.
     * Returns null if the file does not exist or is not in the right format,
     * so Main can tell the user and keep the list it already has.
     */
    public static TaskList load(String fileName) {
        TaskList taskList = new TaskList();
        // Declared before try so finally can see it and close it.
        Scanner reader = null;
        try {
            File file = new File(fileName);
            reader = new Scanner(file);
            while (reader.hasNextLine()) {
                String title = reader.nextLine();
                String doneText = reader.nextLine();

                // Our files always have true or false on this line.
                // Anything else means this is not a saved to-do list.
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
            // The file ended part-way through a task, so it is not one of our files.
            return null;
        } finally {
            // finally always runs, so the file is closed even when something went wrong.
            if (reader != null) {
                reader.close();
            }
        }
        return taskList;
    }
}

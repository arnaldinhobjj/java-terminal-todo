import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Scanner;

/**
 * Saves a TaskList to a text file and loads it back (Lecture 10).
 *
 * Each task takes 4 lines in the file, always in this order:
 *   type      (Simple or Deadline)
 *   title
 *   done      (true or false)
 *   due date  (- when there is none)
 * Using one line per value means loading only needs nextLine(), with no
 * splitting of text.
 */
public class TaskFile {

    /** Writes every task to the file. Returns false if the file could not be written. */
    public static boolean save(TaskList list, String fileName) {
        try {
            File myFile = new File(fileName);
            FileWriter myWriter = new FileWriter(myFile);
            for (int i = 0; i < list.size(); i++) {
                Task task = list.get(i);
                myWriter.write(task.getType() + "\n");
                myWriter.write(task.getTitle() + "\n");
                myWriter.write(task.isDone() + "\n");
                myWriter.write(task.getDueDate() + "\n");
            }
            myWriter.close();
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    /**
     * Reads the tasks from the file into a new TaskList.
     * Returns null if the file does not exist or is not in the right format,
     * so Main can tell the user and keep the list it already has.
     */
    public static TaskList load(String fileName) {
        TaskList list = new TaskList();
        Scanner myReader = null;
        try {
            File myFile = new File(fileName);
            myReader = new Scanner(myFile);
            while (myReader.hasNextLine()) {
                String type = myReader.nextLine();
                String title = myReader.nextLine();
                String done = myReader.nextLine();
                String dueDate = myReader.nextLine();

                Task task;
                if (type.equals("Deadline")) {
                    task = new DeadlineTask(title, dueDate);
                } else {
                    task = new SimpleTask(title);
                }
                if (done.equals("true")) {
                    task.markDone();
                }
                list.add(task);
            }
        } catch (FileNotFoundException e) {
            return null;
        } catch (Exception e) {
            // The file ended part-way through a task, so it is not one of our files.
            return null;
        } finally {
            // finally always runs, so the file is closed even when something went wrong.
            if (myReader != null) {
                myReader.close();
            }
        }
        return list;
    }
}

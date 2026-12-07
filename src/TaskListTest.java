import java.util.ArrayList;

/**
 * Unit tests for TaskList, Task and TaskFile, written the same way
 * as CartCalculatorTest in the Week 6 testing lecture.
 *
 * Each test method follows Arrange (set up the data), Act (call the method)
 * and Assert (check the result with check). Run it with: java -cp out TaskListTest
 */
public class TaskListTest {
    // Counters shared by every test, so main can print one total at the end.
    static int passed = 0;
    static int failed = 0;

    /** Prints PASS or FAIL for one expected result and counts it. */
    static void check(String description, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("  PASS: " + description);
        } else {
            failed++;
            System.out.println("  FAIL: " + description);
        }
    }

    /** Typical case: the simplest thing a user does. Also checks a new task starts not done. */
    static void addsTask() {
        System.out.println("addsTask");
        TaskList list = new TaskList();
        list.add(new Task("Buy milk"));
        check("size is 1", list.size() == 1);
        check("title is Buy milk", list.get(0).getTitle().equals("Buy milk"));
        check("new task is not done", !list.get(0).isDone());
    }

    /** Boundary test: the array starts with room for 5, so the 6th task makes it grow. */
    static void growsPastFiveTasks() {
        System.out.println("growsPastFiveTasks");
        TaskList list = new TaskList();
        for (int i = 1; i <= 6; i++) {
            list.add(new Task("Task " + i));
        }
        check("size is 6", list.size() == 6);
        check("first task kept after growing", list.get(0).getTitle().equals("Task 1"));
        check("6th task stored", list.get(5).getTitle().equals("Task 6"));
    }

    /** Checks only the chosen task changes, not its neighbour, so the index is used correctly. */
    static void marksTaskDone() {
        System.out.println("marksTaskDone");
        TaskList list = new TaskList();
        list.add(new Task("A"));
        list.add(new Task("B"));
        boolean result = list.markDone(0);
        check("returns true", result);
        check("task A is done", list.get(0).isDone());
        check("task B is not done", !list.get(1).isDone());
    }

    /** Boundary test: -1 and size() are just outside the valid positions 0 to size()-1. */
    static void rejectsInvalidPositions() {
        System.out.println("rejectsInvalidPositions");
        TaskList list = new TaskList();
        list.add(new Task("A"));
        check("markDone(-1) returns false", !list.markDone(-1));
        check("markDone(1) returns false", !list.markDone(1));
        check("remove(1) returns false", !list.remove(1));
        check("list unchanged", list.size() == 1 && !list.get(0).isDone());
    }

    /** The middle is the hardest place to remove from: the later tasks must move left with no gap. */
    static void removesFromMiddle() {
        System.out.println("removesFromMiddle");
        TaskList list = new TaskList();
        list.add(new Task("A"));
        list.add(new Task("B"));
        list.add(new Task("C"));
        boolean result = list.remove(1);
        check("returns true", result);
        check("size is 2", list.size() == 2);
        check("C moved into B's place", list.get(1).getTitle().equals("C"));
    }

    /** Checks a word that matches some tasks and a word that matches none (the empty result). */
    static void searchFindsMatches() {
        System.out.println("searchFindsMatches");
        TaskList list = new TaskList();
        list.add(new Task("Buy milk"));
        list.add(new Task("Study Java"));
        list.add(new Task("Buy bread"));
        ArrayList<Task> matchingTasks = list.search("Buy");
        check("finds 2 tasks", matchingTasks.size() == 2);
        check("no match gives empty result", list.search("Swim").size() == 0);
    }

    /** The [ ] and [x] marks are what the user sees, so both states are checked. */
    static void taskShowsItsState() {
        System.out.println("taskShowsItsState");
        Task task = new Task("Buy milk");
        check("not done shows [ ]", task.toString().equals("[ ] Buy milk"));
        task.markDone();
        check("done shows [x]", task.toString().equals("[x] Buy milk"));
    }

    /**
     * Round trip: whatever is saved must come back the same, including the done mark.
     * Uses its own file name so running the tests never overwrites the user's todo.txt.
     */
    static void saveThenLoadKeepsTasks() {
        System.out.println("saveThenLoadKeepsTasks");
        TaskList list = new TaskList();
        list.add(new Task("Buy milk"));
        list.add(new Task("Study Java"));
        list.markDone(0);

        boolean saved = TaskFile.save(list, "test-tasks.txt");
        TaskList loaded = TaskFile.load("test-tasks.txt");

        check("save returns true", saved);
        check("load gives a list", loaded != null);
        check("2 tasks loaded", loaded.size() == 2);
        check("first task still done", loaded.get(0).isDone());
        check("second task still not done", loaded.get(1).toString().equals("[ ] Study Java"));
    }

    /** Error case: a missing file must give null (not crash), so Main can keep the current list. */
    static void loadMissingFileReturnsNull() {
        System.out.println("loadMissingFileReturnsNull");
        TaskList loaded = TaskFile.load("this-file-does-not-exist.txt");
        check("returns null", loaded == null);
    }

    /** Runs every test, then prints the totals so one line shows whether everything passed. */
    public static void main(String[] args) {
        addsTask();
        growsPastFiveTasks();
        marksTaskDone();
        rejectsInvalidPositions();
        removesFromMiddle();
        searchFindsMatches();
        taskShowsItsState();
        saveThenLoadKeepsTasks();
        loadMissingFileReturnsNull();
        System.out.println();
        System.out.println(passed + " passed, " + failed + " failed");
    }
}

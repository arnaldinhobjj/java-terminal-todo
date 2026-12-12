import java.util.ArrayList;

// Unit tests for the to-do classes.
public class TaskListTest {
    // Test result counters.
    static int passed = 0;
    static int failed = 0;

    // Prints PASS or FAIL and counts the result.
    static void check(String description, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("  PASS: " + description);
        } else {
            failed++;
            System.out.println("  FAIL: " + description);
        }
    }

    // Tests adding a task.
    static void addsTask() {
        System.out.println("addsTask");
        TaskList list = new TaskList();
        list.add(new Task("Buy milk"));
        check("size is 1", list.size() == 1);
        check("title is Buy milk", list.get(0).getTitle().equals("Buy milk"));
        check("new task is not done", !list.get(0).isDone());
    }

    // Tests growing the task array.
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

    // Tests marking a task as done.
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

    // Tests invalid task positions.
    static void rejectsInvalidPositions() {
        System.out.println("rejectsInvalidPositions");
        TaskList list = new TaskList();
        list.add(new Task("A"));
        check("markDone(-1) returns false", !list.markDone(-1));
        check("markDone(1) returns false", !list.markDone(1));
        check("remove(1) returns false", !list.remove(1));
        check("list unchanged", list.size() == 1 && !list.get(0).isDone());
    }

    // Tests removing a middle task.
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

    // Tests searching for task titles.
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

    // Tests done and not-done display states.
    static void taskShowsItsState() {
        System.out.println("taskShowsItsState");
        Task task = new Task("Buy milk");
        check("not done shows [ ]", task.toString().equals("[ ] Buy milk"));
        task.markDone();
        check("done shows [x]", task.toString().equals("[x] Buy milk"));
    }

    // Tests saving and loading tasks.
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

    // Tests loading a missing file.
    static void loadMissingFileReturnsNull() {
        System.out.println("loadMissingFileReturnsNull");
        TaskList loaded = TaskFile.load("this-file-does-not-exist.txt");
        check("returns null", loaded == null);
    }

    // Runs all tests and prints totals.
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

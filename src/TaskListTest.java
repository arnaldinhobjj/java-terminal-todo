import java.util.ArrayList;

/**
 * Unit tests for TaskList, the Task classes and TaskFile, written the same way
 * as CartCalculatorTest in the Week 6 testing lecture.
 *
 * Each test method follows Arrange (set up the data), Act (call the method)
 * and Assert (check the result with check). Run it with: java -cp out TaskListTest
 */
public class TaskListTest {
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

    static void addsTask() {
        System.out.println("addsTask");
        TaskList list = new TaskList();
        list.add(new SimpleTask("Buy milk"));
        check("size is 1", list.size() == 1);
        check("title is Buy milk", list.get(0).getTitle().equals("Buy milk"));
        check("new task is not done", !list.get(0).isDone());
    }

    /** Boundary test: the array starts with room for 5, so the 6th task makes it grow. */
    static void growsPastFiveTasks() {
        System.out.println("growsPastFiveTasks");
        TaskList list = new TaskList();
        for (int i = 1; i <= 6; i++) {
            list.add(new SimpleTask("Task " + i));
        }
        check("size is 6", list.size() == 6);
        check("first task kept after growing", list.get(0).getTitle().equals("Task 1"));
        check("6th task stored", list.get(5).getTitle().equals("Task 6"));
    }

    static void marksTaskDone() {
        System.out.println("marksTaskDone");
        TaskList list = new TaskList();
        list.add(new SimpleTask("A"));
        list.add(new SimpleTask("B"));
        boolean result = list.markDone(0);
        check("returns true", result);
        check("task A is done", list.get(0).isDone());
        check("task B is not done", !list.get(1).isDone());
    }

    /** Boundary test: -1 and size() are just outside the valid positions 0 to size()-1. */
    static void rejectsInvalidPositions() {
        System.out.println("rejectsInvalidPositions");
        TaskList list = new TaskList();
        list.add(new SimpleTask("A"));
        check("markDone(-1) returns false", !list.markDone(-1));
        check("markDone(1) returns false", !list.markDone(1));
        check("remove(1) returns false", !list.remove(1));
        check("list unchanged", list.size() == 1 && !list.get(0).isDone());
    }

    static void removesFromMiddle() {
        System.out.println("removesFromMiddle");
        TaskList list = new TaskList();
        list.add(new SimpleTask("A"));
        list.add(new SimpleTask("B"));
        list.add(new SimpleTask("C"));
        boolean result = list.remove(1);
        check("returns true", result);
        check("size is 2", list.size() == 2);
        check("C moved into B's place", list.get(1).getTitle().equals("C"));
    }

    static void searchFindsMatches() {
        System.out.println("searchFindsMatches");
        TaskList list = new TaskList();
        list.add(new SimpleTask("Buy milk"));
        list.add(new SimpleTask("Study Java"));
        list.add(new SimpleTask("Buy bread"));
        ArrayList<Task> found = list.search("Buy");
        check("finds 2 tasks", found.size() == 2);
        check("no match gives empty result", list.search("Swim").size() == 0);
    }

    /** Polymorphism: both are Tasks, but each one describes itself in its own way. */
    static void taskTypesDescribeThemselves() {
        System.out.println("taskTypesDescribeThemselves");
        Task simple = new SimpleTask("Buy milk");
        Task deadline = new DeadlineTask("Hand in essay", "Friday");
        deadline.markDone();
        check("simple toString", simple.toString().equals("[ ] Buy milk"));
        check("deadline toString", deadline.toString().equals("[x] Hand in essay (due Friday)"));
        check("simple has no due date", simple.getDueDate().equals("-"));
        check("types are different", simple.getType().equals("Simple") && deadline.getType().equals("Deadline"));
    }

    static void saveThenLoadKeepsTasks() {
        System.out.println("saveThenLoadKeepsTasks");
        TaskList list = new TaskList();
        list.add(new SimpleTask("Buy milk"));
        list.add(new DeadlineTask("Hand in essay", "Friday"));
        list.markDone(0);

        boolean saved = TaskFile.save(list, "test-tasks.txt");
        TaskList loaded = TaskFile.load("test-tasks.txt");

        check("save returns true", saved);
        check("load gives a list", loaded != null);
        check("2 tasks loaded", loaded.size() == 2);
        check("first task still done", loaded.get(0).isDone());
        check("deadline task kept its date", loaded.get(1).toString().equals("[ ] Hand in essay (due Friday)"));
    }

    static void loadMissingFileReturnsNull() {
        System.out.println("loadMissingFileReturnsNull");
        TaskList loaded = TaskFile.load("this-file-does-not-exist.txt");
        check("returns null", loaded == null);
    }

    public static void main(String[] args) {
        addsTask();
        growsPastFiveTasks();
        marksTaskDone();
        rejectsInvalidPositions();
        removesFromMiddle();
        searchFindsMatches();
        taskTypesDescribeThemselves();
        saveThenLoadKeepsTasks();
        loadMissingFileReturnsNull();
        System.out.println();
        System.out.println(passed + " passed, " + failed + " failed");
    }
}

import java.util.ArrayList;

/**
 * Stores the tasks in an array and does all the work on them
 * (add, mark done, remove, search). Main only talks to the user.
 *
 * An array is used (not an ArrayList) so the program shows how arrays work.
 * The array starts with room for 5 tasks. When it is full it grows,
 * the same way as the Company class in Lab 8: make a bigger array,
 * copy every task across, then use the bigger array from then on.
 *
 * The array type is Task, so it can hold NormalTask and ImportantTask objects together.
 */
public class TaskList {
    // 5 is a small starting size: most lists are short, and grow() handles longer ones.
    private Task[] tasks = new Task[5];
    // How many slots are really used. tasks.length is only how much room there is.
    private int taskCount = 0;

    /** Returns how many tasks are in the list (not the size of the array). */
    public int size() {
        return taskCount;
    }

    /** Returns the task at the given position. 0 is the first task. */
    public Task get(int index) {
        return tasks[index];
    }

    /**
     * Returns true when the position points at a real task.
     * Used before every change, so a wrong number never reaches the array
     * and never causes an ArrayIndexOutOfBoundsException.
     */
    public boolean isValidIndex(int index) {
        return index >= 0 && index < taskCount;
    }

    /** Adds a task to the end of the list, growing the array first if it is full. */
    public void add(Task task) {
        if (taskCount == tasks.length) {
            grow();
        }
        tasks[taskCount] = task;
        taskCount++;
    }

    /**
     * Makes the array twice as big and copies the tasks across (Lab 8, Exercise 2).
     * Doubling (instead of adding 1 slot) means the copying happens rarely, not on every add.
     */
    private void grow() {
        Task[] biggerArray = new Task[tasks.length * 2];
        for (int i = 0; i < taskCount; i++) {
            biggerArray[i] = tasks[i];
        }
        tasks = biggerArray;
    }

    /** Marks the task at the given position as done. Returns false if there is no task there. */
    public boolean markDone(int index) {
        if (!isValidIndex(index)) {
            return false;
        }
        tasks[index].markDone();
        return true;
    }

    /**
     * Removes the task at the given position. Returns false if there is no task there.
     * Every later task moves one place left, so there is never a gap in the middle of the array.
     */
    public boolean remove(int index) {
        if (!isValidIndex(index)) {
            return false;
        }
        for (int i = index; i < taskCount - 1; i++) {
            tasks[i] = tasks[i + 1];
        }
        taskCount--;
        // The last slot still points at a task that was copied left; clear it so no copy is left over.
        tasks[taskCount] = null;
        return true;
    }

    /**
     * Returns every task whose title contains the word.
     * An ArrayList (Lecture 5) is used for the result because we do not know
     * in advance how many tasks will match.
     * The search is case-sensitive: "milk" does not find "Milk".
     */
    public ArrayList<Task> search(String word) {
        ArrayList<Task> matchingTasks = new ArrayList<Task>();
        for (int i = 0; i < taskCount; i++) {
            if (tasks[i].getTitle().contains(word)) {
                matchingTasks.add(tasks[i]);
            }
        }
        return matchingTasks;
    }
}

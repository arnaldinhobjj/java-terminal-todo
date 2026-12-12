import java.util.ArrayList;

// Stores and manages to-do tasks.
public class TaskList {
    // Initial array capacity.
    private Task[] tasks = new Task[5];
    // Number of tasks currently stored.
    private int taskCount = 0;

    // Returns how many tasks are in the list.
    public int size() {
        return taskCount;
    }

    // Returns the task at the given position.
    public Task get(int index) {
        return tasks[index];
    }

    // Returns whether the index points to a task.
    public boolean isValidIndex(int index) {
        return index >= 0 && index < taskCount;
    }

    // Adds a task, growing the array if needed.
    public void add(Task task) {
        if (taskCount == tasks.length) {
            grow();
        }
        tasks[taskCount] = task;
        taskCount++;
    }

    // Doubles the array and copies existing tasks.
    private void grow() {
        Task[] biggerArray = new Task[tasks.length * 2];
        for (int i = 0; i < taskCount; i++) {
            biggerArray[i] = tasks[i];
        }
        tasks = biggerArray;
    }

    // Marks the task at the index as done.
    public boolean markDone(int index) {
        if (!isValidIndex(index)) {
            return false;
        }
        tasks[index].markDone();
        return true;
    }

    // Removes the task at the index and closes the gap.
    public boolean remove(int index) {
        if (!isValidIndex(index)) {
            return false;
        }
        for (int i = index; i < taskCount - 1; i++) {
            tasks[i] = tasks[i + 1];
        }
        taskCount--;
        // Clear the last used slot.
        tasks[taskCount] = null;
        return true;
    }

    // Returns tasks whose titles contain the search word.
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

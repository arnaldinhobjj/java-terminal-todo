// Represents one to-do task.
public class Task {
    private String title;
    private boolean done;

    // Creates a new task that is not done yet.
    public Task(String title) {
        this.title = title;
        this.done = false;
    }

    // Returns the task title.
    public String getTitle() {
        return title;
    }

    // Returns whether the task is done.
    public boolean isDone() {
        return done;
    }

    // Marks the task as done.
    public void markDone() {
        done = true;
    }

    // Displays the done state and title.
    public String toString() {
        if (done) {
            return "[x] " + title;
        }
        return "[ ] " + title;
    }
}

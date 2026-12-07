/**
 * One item on the to-do list.
 *
 * Task is abstract (Week 9) because a task on its own is not complete: every real
 * task is either a SimpleTask or a DeadlineTask. The shared parts (title and done)
 * live here so the two subclasses do not repeat them.
 *
 * The fields are private (Week 7) so other classes can only change a task through
 * its methods. For example, nothing outside this class can set done back to false.
 */
public abstract class Task {
    private String title;
    private boolean done;

    public Task(String title) {
        this.title = title;
        this.done = false;
    }

    public String getTitle() {
        return title;
    }

    public boolean isDone() {
        return done;
    }

    public void markDone() {
        done = true;
    }

    /**
     * Returns "Simple" or "Deadline". Each subclass gives its own answer.
     * TaskFile writes this word to the file, so when it loads the file again
     * it knows which kind of task to create.
     */
    public abstract String getType();

    /**
     * Returns the due date, or "-" when the task has none.
     * DeadlineTask replaces this with its real date (polymorphism, Week 9).
     */
    public String getDueDate() {
        return "-";
    }

    /** Shows the task as "[x] title" when done, or "[ ] title" when not done. */
    public String toString() {
        if (done) {
            return "[x] " + title;
        }
        return "[ ] " + title;
    }
}

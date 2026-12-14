/**
 * One item on the to-do list: a title and whether it has been done.
 *
 * Task is abstract (Week 9) because every real task is either a NormalTask or an
 * ImportantTask, so a plain "Task" is never created. The code both kinds share
 * (title, done, markDone, toString) is written once here instead of twice.
 *
 * The fields are private (Week 7) so other classes can only change a task through
 * its methods. For example, nothing outside this class can set done back to false.
 */
public abstract class Task {
    private String title;
    private boolean done;

    /** Creates a new task that is not done yet. Called by the subclasses through super(title). */
    public Task(String title) {
        this.title = title;
        this.done = false;
    }

    /** Returns the title. There is no setTitle because a task's title never changes. */
    public String getTitle() {
        return title;
    }

    /** Returns true when the task has been done. Named isDone because it answers a yes/no question. */
    public boolean isDone() {
        return done;
    }

    /**
     * Marks the task as done. There is no way to undo this on purpose:
     * the program has no "mark not done" option, so the class does not offer one either.
     */
    public void markDone() {
        done = true;
    }

    /**
     * Returns the kind of task as one word ("normal" or "important").
     * It is abstract so every subclass must give its own answer; TaskFile saves this word
     * so it knows which class to create when the file is loaded again.
     */
    public abstract String getType();

    /** Shows the task as "[x] title" when done, or "[ ] title" when not done. */
    public String toString() {
        if (done) {
            return "[x] " + title;
        }
        return "[ ] " + title;
    }
}

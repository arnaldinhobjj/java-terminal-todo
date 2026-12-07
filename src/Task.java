public class Task {
    String title;
    boolean done;

    Task(String title) {
        this.title = title;
        this.done = false;
    }

    public String toString() {
        if (done) {
            return "[x] " + title;
        }
        return "[ ] " + title;
    }
}

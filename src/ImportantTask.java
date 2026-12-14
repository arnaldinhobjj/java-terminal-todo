/**
 * A task the user marked as important (Week 9: an ImportantTask is a Task).
 *
 * It behaves like every other task but shows "(important)" after its title.
 * Because toString is overridden here, the list can print any task with the same code
 * and each one shows itself the right way (polymorphism), with no if/else on the kind of task.
 */
public class ImportantTask extends Task {

    /** Creates an important task. super(title) lets Task set up the title and done fields. */
    public ImportantTask(String title) {
        super(title);
    }

    /** Saved in the file so loading knows to create an ImportantTask. */
    public String getType() {
        return "important";
    }

    /** Reuses Task's "[ ] title" (super.toString) and adds the label, so the mark is written in one place. */
    public String toString() {
        return super.toString() + " (important)";
    }
}

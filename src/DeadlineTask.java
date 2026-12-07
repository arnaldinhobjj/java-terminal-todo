/**
 * A task that also has a due date, for example "Hand in essay" due "Friday".
 *
 * The date is kept as a String because the user can type it in any form
 * ("Friday", "12/12/2026"); the program only shows it, it never calculates with it.
 */
public class DeadlineTask extends Task {
    private String dueDate;

    public DeadlineTask(String title, String dueDate) {
        super(title);
        this.dueDate = dueDate;
    }

    public String getType() {
        return "Deadline";
    }

    public String getDueDate() {
        return dueDate;
    }

    /** Uses Task's version of toString, then adds the date: "[ ] Hand in essay (due Friday)". */
    public String toString() {
        return super.toString() + " (due " + dueDate + ")";
    }
}

/**
 * A task with only a title, for example "Buy milk".
 * It gets everything else from Task (inheritance, Week 9).
 */
public class SimpleTask extends Task {

    public SimpleTask(String title) {
        super(title);
    }

    public String getType() {
        return "Simple";
    }
}

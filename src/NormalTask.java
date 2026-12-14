/**
 * An everyday task (Week 9: a NormalTask is a Task).
 *
 * It adds nothing to Task except its type, so it uses Task's toString as it is.
 */
public class NormalTask extends Task {

    /** Creates a normal task. super(title) lets Task set up the title and done fields. */
    public NormalTask(String title) {
        super(title);
    }

    /** Saved in the file so loading knows to create a NormalTask. */
    public String getType() {
        return "normal";
    }
}

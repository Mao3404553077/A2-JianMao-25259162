/** Records closed state, inspector and result for one inspectable object. */
public class InspectionLog {

    private boolean closed;
    private Staff inspector;
    private String lastResult = "none";

    /** Starts an inspection and closes the object. */
    public boolean begin(Staff staffMember) {
        if (closed || staffMember == null) {
            return false;
        }
        closed = true;
        inspector = staffMember;
        lastResult = "in progress";
        return true;
    }

    /** Records a result while the object is closed. */
    public boolean record(String result) {
        if (!closed || result == null || result.trim().isEmpty()) {
            return false;
        }
        lastResult = result.trim();
        return true;
    }

    /** Reopens the object. */
    public boolean end() {
        if (!closed) {
            return false;
        }
        closed = false;
        inspector = null;
        return true;
    }

    /** Reports whether the object is closed. */
    public boolean isClosed() {
        return closed;
    }

    /** Returns a readable status. */
    public String describe() {
        return closed
                ? "CLOSED by " + inspector.getName() + " (ID " + inspector.getId() + ")"
                : "OPEN - last: " + lastResult;
    }
}

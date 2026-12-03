/**
 * Records the inspection state shared by any {@link Inspectable} object.
 *
 * <p>Rides and toilets both need the same small piece of state: whether the
 * object is closed, who is inspecting it, the last result and how many
 * inspections have taken place. Keeping that state in one helper class and
 * giving each inspectable object its own instance is composition: the
 * behaviour is written once, but a ride and a toilet do not have to share a
 * superclass.</p>
 *
 * @author Jian Mao (25259162)
 * @version 1.0
 */
public class InspectionLog {

    private boolean closed;
    private Staff inspector;
    private String lastResult = "No inspection recorded";
    private int inspectionCount;

    /**
     * Starts an inspection and marks the object as closed.
     *
     * @param staffMember the inspector
     * @return {@code true} if the inspection started
     */
    public boolean begin(Staff staffMember) {
        if (closed) {
            return false;
        }
        if (staffMember == null) {
            return false;
        }
        closed = true;
        inspector = staffMember;
        lastResult = "Inspection in progress";
        inspectionCount++;
        return true;
    }

    /**
     * Records the result while the object is closed.
     *
     * @param result the inspection outcome
     * @return {@code true} if the result was recorded
     */
    public boolean record(String result) {
        if (!closed) {
            return false;
        }
        if (result == null || result.trim().isEmpty()) {
            return false;
        }
        lastResult = result.trim();
        return true;
    }

    /**
     * Finishes the inspection and reopens the object.
     *
     * @return {@code true} if the object was closed
     */
    public boolean end() {
        if (!closed) {
            return false;
        }
        closed = false;
        inspector = null;
        return true;
    }

    /**
     * Reports whether the object is closed.
     *
     * @return {@code true} while an inspection is underway
     */
    public boolean isClosed() {
        return closed;
    }

    /**
     * Returns the staff member currently inspecting the object.
     *
     * @return the inspector, or {@code null} when no inspection is underway
     */
    public Staff getInspector() {
        return inspector;
    }

    /**
     * Returns the last recorded result.
     *
     * @return the last result, or a message saying none has been recorded
     */
    public String getLastResult() {
        return lastResult;
    }

    /**
     * Returns how many inspections have been started.
     *
     * @return the inspection count
     */
    public int getInspectionCount() {
        return inspectionCount;
    }

    /**
     * Returns a readable status line.
     *
     * @return the current state and the last result
     */
    public String describe() {
        if (closed) {
            String who = (inspector == null) ? "unknown inspector" : inspector.getName()
                    + " (ID " + inspector.getId() + ")";
            return "CLOSED for inspection by " + who;
        }
        return "OPEN - last inspection: " + lastResult;
    }
}

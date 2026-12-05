/** Shared state for anything that can be closed and inspected. */
public interface Inspectable {

    /** Returns a description for messages. */
    String getInspectionName();

    /** Closes the object and starts an inspection. */
    boolean startInspection(Staff inspector);

    /** Records the result while the object is closed. */
    boolean recordInspectionResult(String result);

    /** Reopens the object. */
    boolean finishInspection();

    /** Reports whether the object is closed. */
    boolean isClosedForInspection();

    /** Returns the current inspection status. */
    String getInspectionStatus();
}

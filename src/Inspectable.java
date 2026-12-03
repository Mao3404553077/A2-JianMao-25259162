/**
 * A contract for anything in the park that staff can inspect for safety.
 *
 * <p>Rides and toilets have no common superclass, yet both must be closed while
 * an inspection is underway, both must record the result, and both must be
 * reopened afterwards. An interface expresses exactly that shared ability
 * without forcing unrelated classes into an artificial inheritance
 * relationship.</p>
 *
 * <p>The contract deliberately contains nothing about waiting lines, visitor
 * serving or cycles: those belong to attractions, not to every inspectable
 * object.</p>
 *
 * @author Jian Mao (25259162)
 * @version 1.0
 */
public interface Inspectable {

    /**
     * Returns a description used in inspection messages.
     *
     * @return a name such as {@code ride Thunder Coaster (ID R1)}
     */
    String getInspectionName();

    /**
     * Starts an inspection and closes the object so it cannot be used.
     *
     * @param inspector the staff member carrying out the inspection
     * @return {@code true} if the inspection started; {@code false} if it was
     *         already closed for inspection or the inspector is missing
     */
    boolean startInspection(Staff inspector);

    /**
     * Records the outcome of the current inspection.
     *
     * @param result a short description of the outcome; cannot be blank
     * @return {@code true} if the result was recorded; {@code false} if no
     *         inspection is currently underway or the result is blank
     */
    boolean recordInspectionResult(String result);

    /**
     * Finishes the inspection and reopens the object.
     *
     * @return {@code true} if the object was closed and is now reopened;
     *         {@code false} if no inspection was underway
     */
    boolean finishInspection();

    /**
     * Reports whether the object is currently closed for inspection.
     *
     * @return {@code true} while an inspection is underway
     */
    boolean isClosedForInspection();

    /**
     * Returns a readable description of the current inspection state.
     *
     * @return the current status, including the last recorded result
     */
    String getInspectionStatus();
}

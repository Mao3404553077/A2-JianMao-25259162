/**
 * A park facility that staff can inspect but that is not an attraction.
 *
 * <p>A toilet has no waiting line, no visitors and no operator. It shares the
 * inspection contract with a ride through {@link Inspectable}, not through
 * inheritance, because the two have no common ancestor beyond
 * {@link Object}. The inspection state itself is held in an
 * {@link InspectionLog}.</p>
 *
 * @author Jian Mao (25259162)
 * @version 1.0
 */
public class Toilet implements Inspectable {

    private final String facilityId;
    private final String name;
    private final String location;
    private final boolean accessible;
    private final InspectionLog inspectionLog;

    /**
     * Creates a toilet facility.
     *
     * @param facilityId identifier made of letters and digits only
     * @param name       the facility name
     * @param location   where it is in the park
     * @param accessible whether it is wheelchair accessible
     * @throws IllegalArgumentException if any value is not valid
     */
    public Toilet(String facilityId, String name, String location, boolean accessible) {
        this.facilityId = requireId(facilityId);
        this.name = requireText(name, "Toilet name");
        this.location = requireText(location, "Toilet location");
        this.accessible = accessible;
        this.inspectionLog = new InspectionLog();
    }

    /**
     * Returns the facility identifier.
     *
     * @return the identifier
     */
    public String getFacilityId() {
        return facilityId;
    }

    /**
     * Returns the facility name.
     *
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns where the facility is.
     *
     * @return the location
     */
    public String getLocation() {
        return location;
    }

    /**
     * Reports whether the facility is wheelchair accessible.
     *
     * @return {@code true} if accessible
     */
    public boolean isAccessible() {
        return accessible;
    }

    /**
     * Uses the toilet when it is open.
     *
     * <p>This is the facility's normal operation. It refuses while an
     * inspection is underway, which demonstrates what "closed for inspection"
     * means for a non-attraction.</p>
     *
     * @param visitorName the person using the facility
     * @return {@code true} if the toilet was open and could be used
     */
    public boolean use(String visitorName) {
        String who = (visitorName == null || visitorName.trim().isEmpty())
                ? "a visitor"
                : visitorName.trim();
        if (isClosedForInspection()) {
            System.out.println("Toilet " + name + " (ID " + facilityId + ") is closed for "
                    + "inspection; " + who + " cannot use it.");
            return false;
        }
        System.out.println("Toilet " + name + " (ID " + facilityId + ") used by " + who + ".");
        return true;
    }

    /**
     * Starts an inspection and closes the toilet.
     *
     * @param inspector the staff member inspecting it
     * @return {@code true} if the inspection started
     */
    @Override
    public boolean startInspection(Staff inspector) {
        return inspectionLog.begin(inspector);
    }

    /**
     * Records the inspection outcome while the toilet is closed.
     *
     * @param result the outcome
     * @return {@code true} if the result was recorded
     */
    @Override
    public boolean recordInspectionResult(String result) {
        return inspectionLog.record(result);
    }

    /**
     * Finishes the inspection and reopens the toilet.
     *
     * @return {@code true} if the toilet was closed and is now open
     */
    @Override
    public boolean finishInspection() {
        return inspectionLog.end();
    }

    /**
     * Reports whether the toilet is closed for inspection.
     *
     * @return {@code true} while the inspection is underway
     */
    @Override
    public boolean isClosedForInspection() {
        return inspectionLog.isClosed();
    }

    /**
     * Returns a readable inspection status.
     *
     * @return the status and the last result
     */
    @Override
    public String getInspectionStatus() {
        return inspectionLog.describe();
    }

    /**
     * Returns the name used in inspection messages.
     *
     * @return a description of this toilet
     */
    @Override
    public String getInspectionName() {
        return "toilet " + name + " (ID " + facilityId + ")";
    }

    /**
     * Returns the number of inspections started.
     *
     * @return the inspection count
     */
    public int getInspectionCount() {
        return inspectionLog.getInspectionCount();
    }

    /**
     * Returns the last inspection result.
     *
     * @return the last result, or a message saying none has been recorded
     */
    public String getLastInspectionResult() {
        return inspectionLog.getLastResult();
    }

    /**
     * Returns every toilet detail, including accessibility and status.
     *
     * @return a formatted line describing the toilet
     */
    @Override
    public String toString() {
        return String.format("[%s] %-20s (Toilet) | Location: %-18s | Accessible: %-3s | %s",
                facilityId, name, location, accessible, inspectionLog.describe());
    }

    private static String requireId(String value) {
        String trimmed = (value == null) ? "" : value.trim();
        if (!trimmed.matches("[A-Za-z0-9]+")) {
            throw new IllegalArgumentException(
                    "A facility ID must contain letters or digits only, but was: " + value);
        }
        return trimmed;
    }

    private static String requireText(String value, String field) {
        String trimmed = (value == null) ? "" : value.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException(field + " cannot be blank.");
        }
        return trimmed;
    }
}

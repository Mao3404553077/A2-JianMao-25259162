/**
 * A ride in the theme park.
 *
 * <p>A ride may run only when it has an operator, at least one visitor is
 * waiting and it is not closed for a safety inspection. It can be inspected,
 * so it implements {@link Inspectable} and owns an {@link InspectionLog}.</p>
 *
 * <p>The shared queue, history and cycle bookkeeping stay in
 * {@link Attraction}; this class supplies only the ride-specific rule and the
 * ride-specific details.</p>
 *
 * @author Jian Mao (25259162)
 * @version 1.0
 */
public class Ride extends Attraction implements Inspectable {

    private final String rideType;
    private final int minimumHeightCm;
    private final InspectionLog inspectionLog;

    /**
     * Creates a ride.
     *
     * @param id              identifier made of letters and digits only
     * @param name            the ride's name
     * @param visitorsPerCycle how many visitors one dispatch can serve
     * @param rideType        a short description such as {@code Roller coaster}
     * @param minimumHeightCm the minimum height in centimetres, from 0 to 250
     * @throws IllegalArgumentException if any value is not valid
     */
    public Ride(String id, String name, int visitorsPerCycle, String rideType, int minimumHeightCm) {
        super(id, name, visitorsPerCycle);
        this.rideType = requireText(rideType, "Ride type");
        if (minimumHeightCm < 0 || minimumHeightCm > 250) {
            throw new IllegalArgumentException(
                    "Minimum height must be between 0 and 250 cm, but was: " + minimumHeightCm);
        }
        this.minimumHeightCm = minimumHeightCm;
        this.inspectionLog = new InspectionLog();
    }

    /**
     * Returns {@code Ride}.
     *
     * @return the attraction type
     */
    @Override
    public String getAttractionType() {
        return "Ride";
    }

    /**
     * A ride runs only with an operator, a non-empty queue and no open
     * inspection.
     *
     * @return {@code true} when all three conditions hold
     */
    @Override
    protected boolean canRunCycle() {
        return getOperator() != null
                && getWaitingCount() > 0
                && !isClosedForInspection();
    }

    /**
     * Explains which ride condition stopped the cycle.
     *
     * @return the first failing condition
     */
    @Override
    protected String getRefusalReason() {
        if (getOperator() == null) {
            return "no operator is assigned, so the ride cannot be dispatched.";
        }
        if (isClosedForInspection()) {
            return "the ride is closed for a safety inspection.";
        }
        return "no visitors are waiting, so the ride does nothing.";
    }

    /**
     * Starts a safety inspection and closes the ride.
     *
     * @param inspector the staff member inspecting the ride
     * @return {@code true} if the inspection started
     */
    @Override
    public boolean startInspection(Staff inspector) {
        return inspectionLog.begin(inspector);
    }

    /**
     * Records the inspection outcome while the ride is closed.
     *
     * @param result the outcome
     * @return {@code true} if the result was recorded
     */
    @Override
    public boolean recordInspectionResult(String result) {
        return inspectionLog.record(result);
    }

    /**
     * Finishes the inspection and reopens the ride.
     *
     * @return {@code true} if the ride was closed and is now open
     */
    @Override
    public boolean finishInspection() {
        return inspectionLog.end();
    }

    /**
     * Reports whether the ride is closed for inspection.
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
     * @return a description of this ride
     */
    @Override
    public String getInspectionName() {
        return "ride " + getName() + " (ID " + getId() + ")";
    }

    /**
     * Returns the ride type.
     *
     * @return the short description
     */
    public String getRideType() {
        return rideType;
    }

    /**
     * Returns the minimum height.
     *
     * @return the minimum height in centimetres
     */
    public int getMinimumHeightCm() {
        return minimumHeightCm;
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
     * Returns the shared details plus the ride-specific details.
     *
     * @return a formatted line describing the ride
     */
    @Override
    public String toString() {
        return super.toString() + " | Ride: " + rideType + " | Min height: " + minimumHeightCm + " cm";
    }
}

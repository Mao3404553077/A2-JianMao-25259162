/** A ride: needs an operator, a waiting visitor and no open inspection. */
public class Ride extends Attraction implements Inspectable {

    private final String rideType;
    private final int minimumHeightCm;
    private final InspectionLog inspection = new InspectionLog();

    /** Creates a ride. */
    public Ride(String id, String name, int capacity, String rideType, int minimumHeightCm) {
        super(id, name, capacity);
        this.rideType = text(rideType, "Ride type");
        if (minimumHeightCm < 0 || minimumHeightCm > 250) {
            throw new IllegalArgumentException("Invalid minimum height: " + minimumHeightCm);
        }
        this.minimumHeightCm = minimumHeightCm;
    }

    @Override
    public String getAttractionType() {
        return "Ride";
    }

    @Override
    protected boolean canRunCycle() {
        return getOperator() != null && getWaitingCount() > 0 && !isClosedForInspection();
    }

    @Override
    protected String getRefusalReason() {
        if (getOperator() == null) {
            return "no operator.";
        }
        return isClosedForInspection() ? "closed for inspection." : "no waiting visitors.";
    }

    @Override
    public boolean startInspection(Staff inspector) {
        return inspection.begin(inspector);
    }

    @Override
    public boolean recordInspectionResult(String result) {
        return inspection.record(result);
    }

    @Override
    public boolean finishInspection() {
        return inspection.end();
    }

    @Override
    public boolean isClosedForInspection() {
        return inspection.isClosed();
    }

    @Override
    public String getInspectionStatus() {
        return inspection.describe();
    }

    @Override
    public String getInspectionName() {
        return "ride " + getName() + " (ID " + getId() + ")";
    }

    /** Returns the ride type. */
    public String getRideType() {
        return rideType;
    }

    /** Returns the minimum height in centimetres. */
    public int getMinimumHeightCm() {
        return minimumHeightCm;
    }

    @Override
    public String toString() {
        return super.toString() + " | ride=" + rideType + " | minHeight=" + minimumHeightCm;
    }
}

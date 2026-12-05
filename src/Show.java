/** A show: needs an operator but runs even to an empty house. */
public class Show extends Attraction {

    private final String showType;
    private final int durationMinutes;

    /** Creates a show. */
    public Show(String id, String name, int capacity, String showType, int durationMinutes) {
        super(id, name, capacity);
        this.showType = text(showType, "Show type");
        if (durationMinutes < 1 || durationMinutes > 600) {
            throw new IllegalArgumentException("Invalid duration: " + durationMinutes);
        }
        this.durationMinutes = durationMinutes;
    }

    @Override
    public String getAttractionType() {
        return "Show";
    }

    @Override
    protected boolean canRunCycle() {
        return getOperator() != null;
    }

    @Override
    protected String getRefusalReason() {
        return "no operator.";
    }

    /** Returns the show type. */
    public String getShowType() {
        return showType;
    }

    /** Returns the duration in minutes. */
    public int getDurationMinutes() {
        return durationMinutes;
    }

    @Override
    public String toString() {
        return super.toString() + " | show=" + showType + " | minutes=" + durationMinutes;
    }
}

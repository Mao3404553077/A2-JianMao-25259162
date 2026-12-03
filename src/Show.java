/**
 * A show in the theme park.
 *
 * <p>A show needs an operator, but unlike a ride it goes ahead even when nobody
 * is waiting: an empty performance still counts as a cycle. A show is not
 * inspected, so it does not implement {@link Inspectable}.</p>
 *
 * <p>The waiting line, history and cycle count are inherited from
 * {@link Attraction}. This class contributes only the show-specific rule and
 * details.</p>
 *
 * @author Jian Mao (25259162)
 * @version 1.0
 */
public class Show extends Attraction {

    private final String showType;
    private final int durationMinutes;

    /**
     * Creates a show.
     *
     * @param id               identifier made of letters and digits only
     * @param name             the show's name
     * @param visitorsPerCycle how many visitors one performance admits
     * @param showType         a short description such as {@code Aquatic show}
     * @param durationMinutes  the performance length, from 1 to 600 minutes
     * @throws IllegalArgumentException if any value is not valid
     */
    public Show(String id, String name, int visitorsPerCycle, String showType, int durationMinutes) {
        super(id, name, visitorsPerCycle);
        this.showType = requireText(showType, "Show type");
        if (durationMinutes < 1 || durationMinutes > 600) {
            throw new IllegalArgumentException(
                    "Show duration must be between 1 and 600 minutes, but was: " + durationMinutes);
        }
        this.durationMinutes = durationMinutes;
    }

    /**
     * Returns {@code Show}.
     *
     * @return the attraction type
     */
    @Override
    public String getAttractionType() {
        return "Show";
    }

    /**
     * A show runs whenever it has an operator, even with an empty queue.
     *
     * @return {@code true} when an operator is assigned
     */
    @Override
    protected boolean canRunCycle() {
        return getOperator() != null;
    }

    /**
     * Explains why a show cannot run.
     *
     * @return the reason, which can only be a missing operator
     */
    @Override
    protected String getRefusalReason() {
        return "no operator is assigned, so the performance cannot start.";
    }

    /**
     * Returns the show type.
     *
     * @return the short description
     */
    public String getShowType() {
        return showType;
    }

    /**
     * Returns the performance length.
     *
     * @return the duration in minutes
     */
    public int getDurationMinutes() {
        return durationMinutes;
    }

    /**
     * Returns the shared details plus the show-specific details.
     *
     * @return a formatted line describing the show
     */
    @Override
    public String toString() {
        return super.toString() + " | Show: " + showType + " | Duration: " + durationMinutes + " min";
    }
}

/**
 * A visitor to the theme park.
 *
 * <p>A visitor is a {@link Person} with a ticket type. Visitors are ordered by
 * age so that a collection can be sorted directly without a separate
 * comparator. Ties are broken by name and then identifier, which keeps the
 * order stable when two visitors are the same age.</p>
 *
 * <p>The class also inherits {@code equals} and {@code hashCode} from
 * {@link Person}, so the park can count the same visitor only once even when
 * the program holds more than one object for that person.</p>
 *
 * @author Jian Mao (25259162)
 * @version 1.0
 */
public class Visitor extends Person implements Comparable<Visitor> {

    /** Ticket type used when the caller does not supply one. */
    public static final String DEFAULT_TICKET_TYPE = "DAY_PASS";

    private static final String[] VALID_TICKET_TYPES = {"DAY_PASS", "ANNUAL_PASS", "VIP"};

    private final String ticketType;

    /**
     * Creates a visitor with an explicit ticket type.
     *
     * @param id         identifier containing digits only
     * @param name       the visitor's name
     * @param age        the visitor's age
     * @param ticketType one of {@code DAY_PASS}, {@code ANNUAL_PASS} or {@code VIP}
     * @throws IllegalArgumentException if any value is not valid
     */
    public Visitor(String id, String name, int age, String ticketType) {
        super(id, name, age);
        this.ticketType = requireTicketType(ticketType);
    }

    /**
     * Creates a visitor with the default ticket type.
     *
     * <p>This overload is useful in demonstrations and tests where the ticket
     * type is not important. It keeps the caller from repeating the same
     * default value everywhere.</p>
     *
     * @param id   identifier containing digits only
     * @param name the visitor's name
     * @param age  the visitor's age
     * @throws IllegalArgumentException if any value is not valid
     */
    public Visitor(String id, String name, int age) {
        this(id, name, age, DEFAULT_TICKET_TYPE);
    }

    /**
     * Returns the ticket type.
     *
     * @return the ticket type in upper case
     */
    public String getTicketType() {
        return ticketType;
    }

    /**
     * Orders visitors by age, then by name and identifier.
     *
     * <p>This is the natural ordering required by the brief: it is implemented
     * in the visitor class itself, so {@code Collections.sort} can sort a list
     * of visitors without any extra object.</p>
     *
     * @param other the visitor to compare with
     * @return a negative number, zero or a positive number
     */
    @Override
    public int compareTo(Visitor other) {
        int byAge = Integer.compare(getAge(), other.getAge());
        if (byAge != 0) {
            return byAge;
        }
        int byName = getName().compareToIgnoreCase(other.getName());
        if (byName != 0) {
            return byName;
        }
        return getId().compareTo(other.getId());
    }

    /**
     * Returns every visitor detail, including the ticket type.
     *
     * @return a formatted line describing the visitor
     */
    @Override
    public String toString() {
        return super.toString() + " | Ticket: " + ticketType;
    }

    private static String requireTicketType(String value) {
        String normalised = (value == null) ? "" : value.trim().toUpperCase();
        for (String valid : VALID_TICKET_TYPES) {
            if (valid.equals(normalised)) {
                return normalised;
            }
        }
        throw new IllegalArgumentException(
                "Ticket type must be DAY_PASS, ANNUAL_PASS or VIP, but was: " + value);
    }
}

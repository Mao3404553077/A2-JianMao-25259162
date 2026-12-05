/** A park visitor, ordered naturally by age. */
public class Visitor extends Person implements Comparable<Visitor> {

    /** Ticket used when none is supplied. */
    public static final String DEFAULT_TICKET_TYPE = "DAY_PASS";

    private final String ticketType;

    /** Creates a visitor with an explicit ticket type. */
    public Visitor(String id, String name, int age, String ticketType) {
        super(id, name, age);
        this.ticketType = ticket(ticketType);
    }

    /** Creates a visitor with the default ticket type. */
    public Visitor(String id, String name, int age) {
        this(id, name, age, DEFAULT_TICKET_TYPE);
    }

    /** Returns the ticket type. */
    public String getTicketType() {
        return ticketType;
    }

    /** Orders by age, then name, then ID. */
    @Override
    public int compareTo(Visitor other) {
        int result = Integer.compare(getAge(), other.getAge());
        if (result == 0) {
            result = getName().compareToIgnoreCase(other.getName());
        }
        return result == 0 ? getId().compareTo(other.getId()) : result;
    }

    /** Returns every detail. */
    @Override
    public String toString() {
        return super.toString() + " | Ticket: " + ticketType;
    }

    private static String ticket(String value) {
        String type = value == null ? "" : value.trim().toUpperCase();
        if (!type.equals("DAY_PASS") && !type.equals("ANNUAL_PASS") && !type.equals("VIP")) {
            throw new IllegalArgumentException("Unknown ticket type: " + value);
        }
        return type;
    }
}

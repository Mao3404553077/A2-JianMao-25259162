/** An inspectable facility that is not an attraction. */
public class Toilet implements Inspectable {

    private final String id;
    private final String name;
    private final String location;
    private final boolean accessible;
    private final InspectionLog inspection = new InspectionLog();

    /** Creates a toilet with an alphanumeric ID. */
    public Toilet(String id, String name, String location, boolean accessible) {
        this.id = requireId(id);
        this.name = text(name, "Toilet name");
        this.location = text(location, "Location");
        this.accessible = accessible;
    }

    /** Uses the toilet; refused while an inspection is in progress. */
    public boolean use(String visitorName) {
        String who = visitorName == null || visitorName.trim().isEmpty()
                ? "a visitor" : visitorName.trim();
        if (isClosedForInspection()) {
            System.out.println("Toilet " + name + " is closed for inspection; " + who + " refused.");
            return false;
        }
        System.out.println("Toilet " + name + " used by " + who + ".");
        return true;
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
        return "toilet " + name + " (ID " + id + ")";
    }

    /** Returns the facility ID. */
    public String getFacilityId() {
        return id;
    }

    /** Returns the facility name. */
    public String getName() {
        return name;
    }

    /** Returns the location. */
    public String getLocation() {
        return location;
    }

    /** Reports wheelchair accessibility. */
    public boolean isAccessible() {
        return accessible;
    }

    @Override
    public String toString() {
        return String.format("[%s] %-18s (Toilet) | %-14s | accessible=%s | %s",
                id, name, location, accessible, inspection.describe());
    }

    private static String requireId(String value) {
        String trimmed = value == null ? "" : value.trim();
        if (!trimmed.matches("[A-Za-z0-9]+")) {
            throw new IllegalArgumentException("Facility ID must be alphanumeric: " + value);
        }
        return trimmed;
    }

    private static String text(String value, String field) {
        String trimmed = value == null ? "" : value.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException(field + " cannot be blank.");
        }
        return trimmed;
    }
}

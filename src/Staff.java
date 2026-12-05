/** A staff member who operates an attraction or performs inspections. */
public class Staff extends Person {

    private final String role;
    private Attraction assignedAttraction;

    /** Creates a staff member; staff must be at least 16. */
    public Staff(String id, String name, int age, String role) {
        super(id, name, age);
        if (age < 16) {
            throw new IllegalArgumentException("Staff must be at least 16 years old.");
        }
        this.role = text(role, "Role");
    }

    /** Returns the job role. */
    public String getRole() {
        return role;
    }

    /** Returns the attraction being operated, or null. */
    public Attraction getAssignedAttraction() {
        return assignedAttraction;
    }

    /** Closes, inspects and reopens any inspectable object. */
    public boolean performInspection(Inspectable target, String result) {
        if (target == null || result == null || result.trim().isEmpty()) {
            System.out.println("Warning: an inspectable object and a result are required.");
            return false;
        }
        System.out.println("Inspecting " + target.getInspectionName() + " with "
                + getName() + " (ID " + getId() + ").");
        if (!target.startInspection(this)) {
            System.out.println("  Inspection refused: already closed.");
            return false;
        }
        System.out.println("  " + target.getInspectionStatus());
        boolean recorded = target.recordInspectionResult(result);
        target.finishInspection();
        System.out.println("  " + target.getInspectionStatus());
        return recorded;
    }

    /** Records the attraction on the staff side. */
    void recordAssignment(Attraction attraction) {
        this.assignedAttraction = attraction;
    }

    /** Clears the attraction on the staff side. */
    void clearAssignment(Attraction attraction) {
        if (this.assignedAttraction == attraction) {
            this.assignedAttraction = null;
        }
    }

    /** Returns every staff detail. */
    @Override
    public String toString() {
        String where = assignedAttraction == null ? "none"
                : assignedAttraction.getName() + " (" + assignedAttraction.getId() + ")";
        return super.toString() + String.format(" | Role: %-16s | Operates: %s", role, where);
    }
}

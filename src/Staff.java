/**
 * A member of staff who operates an attraction or inspects park facilities.
 *
 * <p>Staff have a job role in addition to the common person details. A staff
 * member may be assigned to at most one attraction at a time; the link is kept
 * on both sides so the attraction can report its operator and the staff member
 * can report where they are working.</p>
 *
 * <p>The class also owns the inspection workflow. Because the workflow is
 * written once against the {@link Inspectable} interface, the same method can
 * inspect a ride or a toilet without knowing which concrete class it is
 * dealing with.</p>
 *
 * @author Jian Mao (25259162)
 * @version 1.0
 */
public class Staff extends Person {

    /** Youngest age accepted for an employee. */
    private static final int MINIMUM_WORKING_AGE = 16;

    private final String role;
    private Attraction assignedAttraction;

    /**
     * Creates a staff member.
     *
     * @param id   identifier containing digits only
     * @param name the staff member's name
     * @param age  age in years, at least 16
     * @param role the job role, for example {@code Ride Operator}
     * @throws IllegalArgumentException if any value is not valid
     */
    public Staff(String id, String name, int age, String role) {
        super(id, name, age);
        if (age < MINIMUM_WORKING_AGE) {
            throw new IllegalArgumentException(
                    "A staff member must be at least " + MINIMUM_WORKING_AGE + " years old.");
        }
        this.role = requireText(role, "Staff role");
    }

    /**
     * Returns the staff member's job role.
     *
     * @return the role
     */
    public String getRole() {
        return role;
    }

    /**
     * Returns the attraction this staff member operates.
     *
     * @return the assigned attraction, or {@code null} when not assigned
     */
    public Attraction getAssignedAttraction() {
        return assignedAttraction;
    }

    /**
     * Assigns this staff member to an attraction.
     *
     * <p>Delegating to the attraction keeps both sides of the relationship in
     * step and reuses the attraction's own validation.</p>
     *
     * @param attraction the attraction to operate
     */
    public void assignToAttraction(Attraction attraction) {
        if (attraction == null) {
            System.out.println("Warning: cannot assign " + getName() + " to a null attraction.");
            return;
        }
        attraction.assignOperator(this);
    }

    /**
     * Removes this staff member from the attraction they currently operate.
     */
    public void removeFromAttraction() {
        if (assignedAttraction == null) {
            System.out.println("Warning: " + getName() + " (ID " + getId()
                    + ") is not assigned to an attraction.");
            return;
        }
        assignedAttraction.removeOperator();
    }

    /**
     * Carries out a complete inspection of any inspectable object.
     *
     * <p>The object is closed before the result is recorded and reopened
     * afterwards, so it cannot be used while the inspection is in progress.
     * The method works for a ride or a toilet because both honour the
     * {@link Inspectable} contract.</p>
     *
     * @param target  the ride, toilet or other inspectable object
     * @param outcome a short description of the result
     * @return {@code true} if the inspection was completed and recorded
     */
    public boolean performInspection(Inspectable target, String outcome) {
        if (target == null) {
            System.out.println("Warning: " + getName() + " has nothing to inspect.");
            return false;
        }
        if (outcome == null || outcome.trim().isEmpty()) {
            System.out.println("Warning: an inspection result is required.");
            return false;
        }

        System.out.println("Staff " + getName() + " (ID " + getId() + ", " + role
                + ") starts inspecting " + target.getInspectionName() + ".");
        if (!target.startInspection(this)) {
            System.out.println("   Inspection could not start: the object is already closed.");
            return false;
        }
        System.out.println("   Status while inspection is underway: " + target.getInspectionStatus());

        boolean recorded = target.recordInspectionResult(outcome);
        if (recorded) {
            System.out.println("   Result recorded: " + outcome.trim());
        } else {
            System.out.println("   Warning: the inspection result could not be recorded.");
        }

        boolean reopened = target.finishInspection();
        System.out.println("   Status after inspection: " + target.getInspectionStatus());
        if (!reopened) {
            System.out.println("   Warning: the object could not be reopened.");
        }
        return recorded && reopened;
    }

    /**
     * Records the attraction on the staff side of the relationship.
     *
     * <p>Called by {@link Attraction#assignOperator(Staff)}. It is not public
     * because callers should use the attraction method, which also updates the
     * attraction's own field.</p>
     *
     * @param attraction the attraction being operated
     */
    void recordAssignment(Attraction attraction) {
        this.assignedAttraction = attraction;
    }

    /**
     * Clears the attraction on the staff side of the relationship.
     *
     * @param attraction the attraction being left
     */
    void clearAssignment(Attraction attraction) {
        if (this.assignedAttraction == attraction) {
            this.assignedAttraction = null;
        }
    }

    /**
     * Returns every staff detail, including the current assignment.
     *
     * @return a formatted line describing the staff member
     */
    @Override
    public String toString() {
        String workingAt = (assignedAttraction == null)
                ? "not assigned"
                : assignedAttraction.getName() + " (ID " + assignedAttraction.getId() + ")";
        return super.toString() + String.format(" | Role: %-18s | Operates: %s", role, workingAt);
    }
}

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

/**
 * The shared machinery of every attraction in the park.
 *
 * <p>An attraction owns a first-in-first-out waiting line, a history of the
 * visitors it has served, an operator, the number of visitors it can serve in
 * one cycle and the number of cycles it has run. The line is a
 * {@link Queue} backed by a {@link LinkedList}: visitors must be served in the
 * exact order they arrived, a linked list can grow without a fixed limit and
 * removing from the front is cheap.</p>
 *
 * <p>The class is abstract and {@link #runCycle()} is final. That is the
 * template-method pattern: the shared steps of running a cycle live here once,
 * while each concrete attraction supplies only its own rule in
 * {@link #canRunCycle()} and its own explanation in
 * {@link #getRefusalReason()}. No code can create a "generic attraction" that
 * is none of the specific kinds.</p>
 *
 * @author Jian Mao (25259162)
 * @version 1.0
 */
public abstract class Attraction {

    private static final Object LOG_LOCK = new Object();

    private final String id;
    private final String name;
    private final int visitorsPerCycle;
    private final Queue<Visitor> waitingLine;
    private final List<Visitor> visitHistory;

    private Staff operator;
    private int cyclesRun;

    /**
     * Creates an attraction and validates its shared details.
     *
     * @param id               identifier made of letters and digits only
     * @param name             the attraction's name
     * @param visitorsPerCycle how many visitors one cycle can serve, at least 1
     * @throws IllegalArgumentException if any value is not valid
     */
    protected Attraction(String id, String name, int visitorsPerCycle) {
        this.id = requireId(id);
        this.name = requireText(name, "Attraction name");
        if (visitorsPerCycle < 1) {
            throw new IllegalArgumentException(
                    "An attraction must serve at least one visitor per cycle.");
        }
        this.visitorsPerCycle = visitorsPerCycle;
        this.waitingLine = new LinkedList<>();
        this.visitHistory = new ArrayList<>();
    }

    /**
     * Returns the kind of attraction, for example {@code Ride} or {@code Show}.
     *
     * @return the concrete attraction type
     */
    public abstract String getAttractionType();

    /**
     * Decides whether this attraction may run a cycle now.
     *
     * <p>Each subclass supplies its own rule; the shared waiting line and
     * history are not duplicated.</p>
     *
     * @return {@code true} when a cycle may run
     */
    protected abstract boolean canRunCycle();

    /**
     * Explains why a cycle cannot run.
     *
     * @return a short reason suitable for the console log
     */
    protected abstract String getRefusalReason();

    /**
     * Runs one cycle using the rule supplied by the concrete attraction.
     *
     * <p>The method is final so every kind of attraction follows the same
     * sequence: check the rule, remove visitors from the front of the line,
     * move them into the history and count the cycle. If the rule refuses, the
     * line and the history are left untouched and the reason is printed.</p>
     */
    public final void runCycle() {
        StringBuilder log = new StringBuilder();
        log.append("[").append(id).append("] ").append(name)
                .append(": cycle attempt ").append(cyclesRun + 1).append(".");

        if (!canRunCycle()) {
            log.append(System.lineSeparator()).append("   Refused: ").append(getRefusalReason());
            printCycleLog(log);
            return;
        }

        int available = waitingLine.size();
        int toServe = Math.min(visitorsPerCycle, available);
        List<Visitor> served = new ArrayList<>();
        for (int i = 0; i < toServe; i++) {
            Visitor next = waitingLine.poll();
            if (next != null) {
                served.add(next);
            }
        }
        for (Visitor visitor : served) {
            visitHistory.add(visitor);
        }
        cyclesRun++;

        if (served.isEmpty()) {
            log.append(System.lineSeparator())
                    .append("   Cycle completed with an empty house: 0 visitors served.");
        } else {
            log.append(System.lineSeparator()).append("   Cycle completed: served ")
                    .append(served.size()).append(" visitor(s) - ")
                    .append(describeVisitors(served)).append(".");
        }
        log.append(System.lineSeparator()).append("   Cycle count is now ").append(cyclesRun)
                .append("; waiting line has ").append(waitingLine.size()).append(" visitor(s).");
        printCycleLog(log);
    }

    /**
     * Prints one complete cycle record under a shared lock.
     *
     * <p>Attractions may run on different threads. Without a lock the lines
     * from two cycles could interleave halfway through a record, which makes the
     * concurrency demonstration unreadable. Only the printing is serialised;
     * the cycles themselves still run at the same time.</p>
     *
     * @param log the complete record to print
     */
    private static void printCycleLog(StringBuilder log) {
        synchronized (LOG_LOCK) {
            System.out.println(log.toString());
        }
    }

    /**
     * Adds a visitor to the back of the waiting line.
     *
     * @param visitor the visitor joining the line
     */
    public void addVisitorToLine(Visitor visitor) {
        if (visitor == null) {
            System.out.println("Warning: a null visitor cannot join the line at " + name + ".");
            return;
        }
        waitingLine.offer(visitor);
        System.out.println("Queued at " + name + " (ID " + id + "): " + visitor.getName()
                + " (ID " + visitor.getId() + "), position " + waitingLine.size() + ".");
    }

    /**
     * Removes and returns the visitor at the front of the line.
     *
     * @return the next visitor to be served, or {@code null} when the line is empty
     */
    public Visitor removeNextVisitor() {
        if (waitingLine.isEmpty()) {
            System.out.println("Warning: the waiting line at " + name + " is empty; "
                    + "there is no next visitor.");
            return null;
        }
        Visitor next = waitingLine.poll();
        System.out.println("Next to be served at " + name + " (ID " + id + "): "
                + next.getName() + " (ID " + next.getId() + ").");
        return next;
    }

    /**
     * Prints every waiting visitor in the order they joined.
     */
    public void displayWaitingLine() {
        System.out.println("Waiting line at " + name + " (ID " + id + "): "
                + waitingLine.size() + " visitor(s).");
        if (waitingLine.isEmpty()) {
            System.out.println("   (the line is empty)");
            return;
        }
        int position = 1;
        for (Visitor visitor : waitingLine) {
            System.out.printf("   %2d. %s%n", position, visitor);
            position++;
        }
    }

    /**
     * Records a served visitor in the visit history.
     *
     * <p>The history is a {@link List}, so the same visitor may appear more than
     * once if they were served on several cycles. That is different from the
     * park-wide distinct count.</p>
     *
     * @param visitor the visitor who was served
     */
    public void recordVisitor(Visitor visitor) {
        if (visitor == null) {
            System.out.println("Warning: a null visitor cannot be recorded at " + name + ".");
            return;
        }
        visitHistory.add(visitor);
        System.out.println("Visit recorded at " + name + ": " + visitor.getName()
                + " (ID " + visitor.getId() + "), history size " + visitHistory.size() + ".");
    }

    /**
     * Checks whether a visitor appears in the visit history.
     *
     * <p>The check uses {@link Visitor#equals(Object)}, which compares the
     * concrete class and identifier, so a different object for the same person
     * is still recognised.</p>
     *
     * @param visitor the visitor to look for
     * @return {@code true} if the visitor appears at least once
     */
    public boolean containsVisitor(Visitor visitor) {
        boolean found = visitHistory.contains(visitor);
        String who = (visitor == null) ? "null" : visitor.getName() + " (ID " + visitor.getId() + ")";
        System.out.println("History check at " + name + ": " + who + " -> " + found + ".");
        return found;
    }

    /**
     * Returns how many visitors the attraction has served.
     *
     * <p>This is the "seat" count: the same visitor served twice counts twice.</p>
     *
     * @return the number of entries in the visit history
     */
    public int getServedSeatCount() {
        return visitHistory.size();
    }

    /**
     * Returns how many visitors are waiting.
     *
     * @return the waiting line size
     */
    public int getWaitingCount() {
        return waitingLine.size();
    }

    /**
     * Prints the whole history in the order visitors were served.
     */
    public void displayHistory() {
        System.out.println("Visit history at " + name + " (ID " + id + ") in service order:");
        printVisitorList(visitHistory);
    }

    /**
     * Prints the history ordered by visitor age.
     *
     * <p>A copy is sorted so the stored history keeps its original service
     * order. {@link Visitor} already implements {@link Comparable}, so no
     * separate comparator is needed for this order.</p>
     */
    public void displayHistoryByAge() {
        List<Visitor> sorted = new ArrayList<>(visitHistory);
        Collections.sort(sorted);
        System.out.println("Visit history at " + name + " ordered by age:");
        printVisitorList(sorted);
    }

    /**
     * Prints the history ordered by visitor name and then age.
     *
     * <p>This order is independent of the age order and uses two pieces of
     * visitor information: the name decides first and the age breaks ties.</p>
     */
    public void displayHistoryByNameAndAge() {
        List<Visitor> sorted = new ArrayList<>(visitHistory);
        Collections.sort(sorted, new VisitorNameAgeComparator());
        System.out.println("Visit history at " + name + " ordered by name, then age:");
        printVisitorList(sorted);
    }

    /**
     * Returns a read-only copy of the visitors currently waiting.
     *
     * @return an unmodifiable list in queue order
     */
    public List<Visitor> getWaitingVisitors() {
        return Collections.unmodifiableList(new ArrayList<>(waitingLine));
    }

    /**
     * Returns a read-only copy of the visit history.
     *
     * @return an unmodifiable list in service order
     */
    public List<Visitor> getVisitHistory() {
        return Collections.unmodifiableList(new ArrayList<>(visitHistory));
    }

    /**
     * Assigns a staff member to operate this attraction.
     *
     * <p>Both sides of the relationship are updated. If the staff member was
     * already operating another attraction, that attraction is left first.</p>
     *
     * @param staffMember the new operator
     */
    public void assignOperator(Staff staffMember) {
        if (staffMember == null) {
            System.out.println("Warning: " + name + " cannot be assigned a null operator.");
            return;
        }
        if (this.operator == staffMember) {
            System.out.println(name + " is already operated by " + staffMember.getName() + ".");
            return;
        }
        if (this.operator != null) {
            Staff previous = this.operator;
            this.operator = null;
            previous.clearAssignment(this);
            System.out.println("Operator removed from " + name + ": " + previous.getName()
                    + " (ID " + previous.getId() + ").");
        }
        Attraction otherAttraction = staffMember.getAssignedAttraction();
        if (otherAttraction != null && otherAttraction != this) {
            otherAttraction.removeOperator();
        }
        this.operator = staffMember;
        staffMember.recordAssignment(this);
        System.out.println("Operator assigned to " + name + ": " + staffMember.getName()
                + " (ID " + staffMember.getId() + ", " + staffMember.getRole() + ").");
    }

    /**
     * Removes the current operator so the attraction cannot serve a cycle.
     */
    public void removeOperator() {
        if (operator == null) {
            System.out.println("Warning: " + name + " has no operator to remove.");
            return;
        }
        Staff previous = operator;
        operator = null;
        previous.clearAssignment(this);
        System.out.println("Operator removed from " + name + ": " + previous.getName()
                + " (ID " + previous.getId() + ").");
    }

    /**
     * Restores an operator without logging, used when a backup is loaded.
     *
     * @param staffMember the restored operator
     */
    void restoreOperator(Staff staffMember) {
        this.operator = staffMember;
        if (staffMember != null) {
            staffMember.recordAssignment(this);
        }
    }

    /**
     * Restores a waiting visitor without logging, used when a backup is loaded.
     *
     * @param visitor the restored visitor
     */
    void restoreWaitingVisitor(Visitor visitor) {
        if (visitor != null) {
            waitingLine.offer(visitor);
        }
    }

    /**
     * Restores a history entry without logging, used when a backup is loaded.
     *
     * @param visitor the restored visitor
     */
    void restoreHistoryVisitor(Visitor visitor) {
        if (visitor != null) {
            visitHistory.add(visitor);
        }
    }

    /**
     * Restores the cycle count from a backup.
     *
     * @param cycles the saved number of cycles
     */
    void setCyclesRun(int cycles) {
        if (cycles >= 0) {
            this.cyclesRun = cycles;
        }
    }

    /**
     * Returns the identifier used for lookups.
     *
     * @return the attraction ID
     */
    public String getId() {
        return id;
    }

    /**
     * Returns the attraction name.
     *
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the number of visitors served in one cycle.
     *
     * @return the cycle capacity
     */
    public int getVisitorsPerCycle() {
        return visitorsPerCycle;
    }

    /**
     * Returns the current operator.
     *
     * @return the operator, or {@code null} when the attraction is unstaffed
     */
    public Staff getOperator() {
        return operator;
    }

    /**
     * Returns how many cycles the attraction has run.
     *
     * @return the cycle count
     */
    public int getCyclesRun() {
        return cyclesRun;
    }

    /**
     * Returns the shared attraction details.
     *
     * @return a formatted line describing the attraction
     */
    @Override
    public String toString() {
        String operatorText = (operator == null)
                ? "none"
                : operator.getName() + " (ID " + operator.getId() + ")";
        return String.format("[%s] %-20s (%s) | Operator: %-24s | Capacity: %d/cycle"
                        + " | Waiting: %d | Served: %d | Cycles: %d",
                id, name, getAttractionType(), operatorText, visitorsPerCycle,
                waitingLine.size(), visitHistory.size(), cyclesRun);
    }

    private static String describeVisitors(List<Visitor> visitors) {
        StringBuilder text = new StringBuilder();
        for (Visitor visitor : visitors) {
            if (text.length() > 0) {
                text.append(", ");
            }
            text.append(visitor.getName()).append(" (").append(visitor.getId()).append(")");
        }
        return text.toString();
    }

    private void printVisitorList(List<Visitor> visitors) {
        if (visitors.isEmpty()) {
            System.out.println("   (no visitors)");
            return;
        }
        int position = 1;
        for (Visitor visitor : visitors) {
            System.out.printf("   %2d. %s%n", position, visitor);
            position++;
        }
    }

    private static String requireId(String value) {
        String trimmed = (value == null) ? "" : value.trim();
        if (!trimmed.matches("[A-Za-z0-9]+")) {
            throw new IllegalArgumentException(
                    "An attraction ID must contain letters or digits only, but was: " + value);
        }
        return trimmed;
    }

    /**
     * Validates a value that must contain visible text.
     *
     * <p>Subclasses use this for their own descriptive fields, so the rule is
     * written once for the whole attraction family.</p>
     *
     * @param value the value supplied by the caller
     * @param field the field name used in the error message
     * @return the trimmed text
     * @throws IllegalArgumentException if the value is null or blank
     */
    protected static String requireText(String value, String field) {
        String trimmed = (value == null) ? "" : value.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException(field + " cannot be blank.");
        }
        return trimmed;
    }
}

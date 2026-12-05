import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

/** Shared queue, history, operator and cycle logic for every attraction. */
public abstract class Attraction {

    private static final Object LOCK = new Object();

    private final String id;
    private final String name;
    private final int capacity;
    private final Queue<Visitor> waiting = new LinkedList<>();
    private final List<Visitor> history = new ArrayList<>();

    private Staff operator;
    private int cycles;

    /** Creates an attraction with an alphanumeric ID and a positive capacity. */
    protected Attraction(String id, String name, int capacity) {
        this.id = requireId(id);
        this.name = text(name, "Attraction name");
        if (capacity < 1) {
            throw new IllegalArgumentException("Capacity must be at least 1.");
        }
        this.capacity = capacity;
    }

    /** Returns the concrete type, Ride or Show. */
    public abstract String getAttractionType();

    /** Returns whether this attraction may run now. */
    protected abstract boolean canRunCycle();

    /** Returns why a cycle is refused. */
    protected abstract String getRefusalReason();

    /** Runs one cycle; subclasses only supply the rule. */
    public final void runCycle() {
        StringBuilder log = new StringBuilder("[" + id + "] " + name
                + ": cycle " + (cycles + 1) + ".");
        if (!canRunCycle()) {
            log.append("\n  Refused: ").append(getRefusalReason());
            print(log);
            return;
        }

        List<Visitor> served = new ArrayList<>();
        for (int i = 0; i < capacity && !waiting.isEmpty(); i++) {
            served.add(waiting.poll());
        }
        history.addAll(served);
        cycles++;

        log.append("\n  Served ").append(served.size()).append(": ").append(names(served));
        log.append("\n  Cycles=").append(cycles).append(", waiting=").append(waiting.size());
        print(log);
    }

    /** Adds a visitor to the back of the line. */
    public void addVisitorToLine(Visitor visitor) {
        if (visitor == null) {
            System.out.println("Warning: null visitor.");
            return;
        }
        waiting.offer(visitor);
        System.out.println("Queued at " + name + ": " + visitor.getName()
                + " (ID " + visitor.getId() + "), position " + waiting.size() + ".");
    }

    /** Removes and returns the next visitor, or null when empty. */
    public Visitor removeNextVisitor() {
        if (waiting.isEmpty()) {
            System.out.println("Warning: " + name + " has no waiting visitors.");
            return null;
        }
        Visitor next = waiting.poll();
        System.out.println("Next at " + name + ": " + next.getName()
                + " (ID " + next.getId() + ").");
        return next;
    }

    /** Prints the line in arrival order. */
    public void displayWaitingLine() {
        System.out.println("Waiting at " + name + " (" + waiting.size() + "):");
        show(new ArrayList<>(waiting));
    }

    /** Records a visit; duplicates are allowed. */
    public void recordVisitor(Visitor visitor) {
        if (visitor == null) {
            System.out.println("Warning: null visitor.");
            return;
        }
        history.add(visitor);
        System.out.println("Recorded at " + name + ": " + visitor.getName()
                + " (ID " + visitor.getId() + "), visits=" + history.size() + ".");
    }

    /** Checks membership using Visitor.equals. */
    public boolean containsVisitor(Visitor visitor) {
        boolean found = history.contains(visitor);
        System.out.println("Contains " + (visitor == null ? "null" : visitor.getName())
                + " at " + name + ": " + found + ".");
        return found;
    }

    /** Returns the number of seats served, counting repeat visits. */
    public int getServedCount() {
        return history.size();
    }

    /** Returns the number of waiting visitors. */
    public int getWaitingCount() {
        return waiting.size();
    }

    /** Prints history in service order. */
    public void displayHistory() {
        System.out.println("History at " + name + " (service order):");
        show(history);
    }

    /** Prints history by age. */
    public void displayHistoryByAge() {
        List<Visitor> sorted = new ArrayList<>(history);
        Collections.sort(sorted);
        System.out.println("History at " + name + " (by age):");
        show(sorted);
    }

    /** Prints history by name, then age. */
    public void displayHistoryByNameAndAge() {
        List<Visitor> sorted = new ArrayList<>(history);
        Collections.sort(sorted, new VisitorNameAgeComparator());
        System.out.println("History at " + name + " (by name, then age):");
        show(sorted);
    }

    /** Returns an unmodifiable copy of the waiting line. */
    public List<Visitor> getWaitingVisitors() {
        return Collections.unmodifiableList(new ArrayList<>(waiting));
    }

    /** Returns an unmodifiable copy of the history. */
    public List<Visitor> getVisitHistory() {
        return Collections.unmodifiableList(new ArrayList<>(history));
    }

    /** Assigns an operator, moving them from any previous attraction. */
    public void assignOperator(Staff staffMember) {
        if (staffMember == null) {
            System.out.println("Warning: null operator.");
            return;
        }
        if (operator == staffMember) {
            return;
        }
        if (operator != null) {
            operator.clearAssignment(this);
        }
        if (staffMember.getAssignedAttraction() != null) {
            staffMember.getAssignedAttraction().removeOperator();
        }
        operator = staffMember;
        staffMember.recordAssignment(this);
        System.out.println("Operator at " + name + ": " + staffMember.getName() + ".");
    }

    /** Removes the current operator. */
    public void removeOperator() {
        if (operator == null) {
            System.out.println("Warning: " + name + " has no operator.");
            return;
        }
        Staff previous = operator;
        operator = null;
        previous.clearAssignment(this);
        System.out.println("Operator removed from " + name + ": " + previous.getName() + ".");
    }

    /** Restores an operator without logging. */
    void restoreOperator(Staff staffMember) {
        operator = staffMember;
        if (staffMember != null) {
            staffMember.recordAssignment(this);
        }
    }

    /** Restores a waiting visitor without logging. */
    void restoreWaitingVisitor(Visitor visitor) {
        if (visitor != null) {
            waiting.offer(visitor);
        }
    }

    /** Restores a history entry without logging. */
    void restoreHistoryVisitor(Visitor visitor) {
        if (visitor != null) {
            history.add(visitor);
        }
    }

    /** Restores the cycle count. */
    void setCyclesRun(int value) {
        cycles = Math.max(0, value);
    }

    /** Returns the attraction ID. */
    public String getId() {
        return id;
    }

    /** Returns the attraction name. */
    public String getName() {
        return name;
    }

    /** Returns the per-cycle capacity. */
    public int getVisitorsPerCycle() {
        return capacity;
    }

    /** Returns the operator, or null. */
    public Staff getOperator() {
        return operator;
    }

    /** Returns the number of cycles run. */
    public int getCyclesRun() {
        return cycles;
    }

    /** Returns the shared details. */
    @Override
    public String toString() {
        String who = operator == null ? "none"
                : operator.getName() + " (" + operator.getId() + ")";
        return String.format("[%s] %-18s (%s) | operator=%-20s | cap=%d | waiting=%d"
                        + " | served=%d | cycles=%d",
                id, name, getAttractionType(), who, capacity, waiting.size(),
                history.size(), cycles);
    }

    private static void print(StringBuilder log) {
        synchronized (LOCK) {
            System.out.println(log);
        }
    }

    private static String names(List<Visitor> visitors) {
        if (visitors.isEmpty()) {
            return "(empty house)";
        }
        StringBuilder text = new StringBuilder();
        for (Visitor visitor : visitors) {
            if (text.length() > 0) {
                text.append(", ");
            }
            text.append(visitor.getName()).append(" (").append(visitor.getId()).append(")");
        }
        return text.toString();
    }

    private void show(List<Visitor> visitors) {
        if (visitors.isEmpty()) {
            System.out.println("  (none)");
            return;
        }
        for (int i = 0; i < visitors.size(); i++) {
            System.out.printf("  %2d. %s%n", i + 1, visitors.get(i));
        }
    }

    private static String requireId(String value) {
        String trimmed = value == null ? "" : value.trim();
        if (!trimmed.matches("[A-Za-z0-9]+")) {
            throw new IllegalArgumentException("Attraction ID must be alphanumeric: " + value);
        }
        return trimmed;
    }

    /** Validates a non-blank text field for subclasses. */
    protected static String text(String value, String field) {
        String trimmed = value == null ? "" : value.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException(field + " cannot be blank.");
        }
        return trimmed;
    }
}

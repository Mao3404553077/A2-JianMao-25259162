import java.util.Comparator;

/**
 * Orders visitors by name and then by age.
 *
 * <p>The brief asks for a second history order that is independent of the age
 * ordering already implemented by {@link Visitor#compareTo(Visitor)}. This
 * comparator uses the visitor's name first; when two visitors have the same
 * name, the age decides, and the identifier keeps the result deterministic.
 * It is a separate class so the rule can be reused and tested on its own.</p>
 *
 * @author Jian Mao (25259162)
 * @version 1.0
 */
public class VisitorNameAgeComparator implements Comparator<Visitor> {

    /**
     * Compares two visitors by name, then age, then identifier.
     *
     * @param first  the first visitor
     * @param second the second visitor
     * @return a negative number, zero or a positive number
     */
    @Override
    public int compare(Visitor first, Visitor second) {
        int byName = first.getName().compareToIgnoreCase(second.getName());
        if (byName != 0) {
            return byName;
        }
        int byAge = Integer.compare(first.getAge(), second.getAge());
        if (byAge != 0) {
            return byAge;
        }
        return first.getId().compareTo(second.getId());
    }
}

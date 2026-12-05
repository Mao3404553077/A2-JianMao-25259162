import java.util.Comparator;

/** Orders visitors by name, then age, then ID. */
public class VisitorNameAgeComparator implements Comparator<Visitor> {

    @Override
    public int compare(Visitor first, Visitor second) {
        int result = first.getName().compareToIgnoreCase(second.getName());
        if (result == 0) {
            result = Integer.compare(first.getAge(), second.getAge());
        }
        return result == 0 ? first.getId().compareTo(second.getId()) : result;
    }
}

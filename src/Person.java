import java.util.Objects;

/** Shared identity for every person in the park. */
public abstract class Person {

    private final String id;
    private final String name;
    private final int age;

    /** Creates a person; ID must be digits only and age must be 0-120. */
    protected Person(String id, String name, int age) {
        this.id = digits(id);
        this.name = text(name, "Name");
        if (age < 0 || age > 120) {
            throw new IllegalArgumentException("Invalid age: " + age);
        }
        this.age = age;
    }

    /** Returns the ID. */
    public final String getId() {
        return id;
    }

    /** Returns the name. */
    public final String getName() {
        return name;
    }

    /** Returns the age. */
    public final int getAge() {
        return age;
    }

    /** Two people are the same when their class and ID match. */
    @Override
    public boolean equals(Object other) {
        return this == other || (other != null && getClass() == other.getClass()
                && id.equals(((Person) other).id));
    }

    /** Consistent with {@link #equals(Object)}. */
    @Override
    public int hashCode() {
        return Objects.hash(getClass(), id);
    }

    /** Returns the shared details. */
    @Override
    public String toString() {
        return String.format("ID: %-4s | Name: %-18s | Age: %2d", id, name, age);
    }

    /** Validates a non-blank field. */
    protected static String text(String value, String field) {
        String trimmed = value == null ? "" : value.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException(field + " cannot be blank.");
        }
        return trimmed;
    }

    private static String digits(String value) {
        String trimmed = value == null ? "" : value.trim();
        if (!trimmed.matches("\\d+")) {
            throw new IllegalArgumentException("ID must contain digits only: " + value);
        }
        return trimmed;
    }
}

import java.util.Objects;

/**
 * Common state and behaviour shared by every person in the park.
 *
 * <p>A person always has an identifier made only of digits, a name and an age.
 * The fields are private and final, so an object cannot be changed into an
 * invalid state after it has been constructed. Subclasses can read the values
 * through getters but can never replace them.</p>
 *
 * <p>Two people are considered the same when they are of the same concrete
 * class and have the same identifier. This lets collections such as
 * {@code HashSet} recognise the same visitor or staff member even when the
 * program is holding a different object with the same details.</p>
 *
 * @author Jian Mao (25259162)
 * @version 1.0
 */
public abstract class Person {

    /** Largest age accepted for any person in the park. */
    private static final int MAX_AGE = 120;

    private final String id;
    private final String name;
    private final int age;

    /**
     * Creates a person and validates every value.
     *
     * @param id   identifier containing digits only
     * @param name full name; cannot be blank
     * @param age  age in years, from 0 to 120
     * @throws IllegalArgumentException if any value is not valid
     */
    protected Person(String id, String name, int age) {
        this.id = requireDigits(id, "Person ID");
        this.name = requireText(name, "Person name");
        this.age = requireAge(age);
    }

    /**
     * Returns the identifier.
     *
     * @return the digits-only identifier
     */
    public final String getId() {
        return id;
    }

    /**
     * Returns the name.
     *
     * @return the person's name
     */
    public final String getName() {
        return name;
    }

    /**
     * Returns the age.
     *
     * @return the age in years
     */
    public final int getAge() {
        return age;
    }

    /**
     * Checks whether another object represents the same person.
     *
     * <p>The identifier alone is not enough: a staff member and a visitor could
     * accidentally share the same number, so the concrete class is checked as
     * well as the identifier.</p>
     *
     * @param other the object to compare with
     * @return {@code true} when both objects are the same type and have the same ID
     */
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || getClass() != other.getClass()) {
            return false;
        }
        Person that = (Person) other;
        return id.equals(that.id);
    }

    /**
     * Returns a hash code consistent with {@link #equals(Object)}.
     *
     * @return a hash code based on the concrete class and the identifier
     */
    @Override
    public int hashCode() {
        return Objects.hash(getClass(), id);
    }

    /**
     * Returns the shared details in a readable form.
     *
     * <p>Subclasses add their own details by calling this method and appending
     * to the result.</p>
     *
     * @return a formatted line containing ID, name and age
     */
    @Override
    public String toString() {
        return String.format("ID: %-4s | Name: %-18s | Age: %2d", id, name, age);
    }

    /**
     * Validates an identifier that must contain digits only.
     *
     * @param value the value supplied by the caller
     * @param field the field name used in the error message
     * @return the trimmed identifier
     * @throws IllegalArgumentException if the value is null, blank or not numeric
     */
    protected static String requireDigits(String value, String field) {
        String trimmed = (value == null) ? "" : value.trim();
        if (!trimmed.matches("\\d+")) {
            throw new IllegalArgumentException(field + " must contain numbers only, but was: " + value);
        }
        return trimmed;
    }

    /**
     * Validates a value that must contain visible text.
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

    private static int requireAge(int age) {
        if (age < 0 || age > MAX_AGE) {
            throw new IllegalArgumentException(
                    "Age must be between 0 and " + MAX_AGE + ", but was: " + age);
        }
        return age;
    }
}

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The outcome of loading a park backup.
 *
 * <p>A load can succeed with warnings (for example one malformed line was
 * skipped) or fail completely (for example the file is missing). Keeping the
 * park, the success flag, the summary message and the warnings together lets
 * the demonstration report exactly what happened without the storage class
 * having to print every detail itself.</p>
 *
 * @author Jian Mao (25259162)
 * @version 1.0
 */
public class ParkLoadResult {

    private final ThemePark park;
    private final boolean success;
    private final String message;
    private final List<String> warnings;

    /**
     * Creates a load result.
     *
     * @param park     the park that was restored, or an empty park on failure
     * @param success  whether the file could be read
     * @param message  a summary of what happened
     * @param warnings problems found while reading individual records
     */
    public ParkLoadResult(ThemePark park, boolean success, String message, List<String> warnings) {
        this.park = park;
        this.success = success;
        this.message = (message == null) ? "" : message;
        this.warnings = (warnings == null)
                ? Collections.<String>emptyList()
                : Collections.unmodifiableList(new ArrayList<>(warnings));
    }

    /**
     * Returns the restored park.
     *
     * @return the park, which is empty when {@link #isSuccess()} is false
     */
    public ThemePark getPark() {
        return park;
    }

    /**
     * Reports whether the file could be read.
     *
     * @return {@code true} when the load succeeded, even if there were warnings
     */
    public boolean isSuccess() {
        return success;
    }

    /**
     * Returns the summary message.
     *
     * @return a human-readable summary
     */
    public String getMessage() {
        return message;
    }

    /**
     * Returns the warnings collected while reading.
     *
     * @return an unmodifiable list of warnings
     */
    public List<String> getWarnings() {
        return warnings;
    }

    /**
     * Reports whether any record was skipped.
     *
     * @return {@code true} when at least one warning was collected
     */
    public boolean hasWarnings() {
        return !warnings.isEmpty();
    }
}

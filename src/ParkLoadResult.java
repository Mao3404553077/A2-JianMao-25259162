import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** The restored park, a success flag and any skipped-record warnings. */
public class ParkLoadResult {

    private final ThemePark park;
    private final boolean success;
    private final List<String> warnings;

    /** Creates a load result. */
    public ParkLoadResult(ThemePark park, boolean success, List<String> warnings) {
        this.park = park;
        this.success = success;
        this.warnings = warnings == null
                ? Collections.emptyList()
                : Collections.unmodifiableList(new ArrayList<>(warnings));
    }

    /** Returns the restored park. */
    public ThemePark getPark() {
        return park;
    }

    /** Reports whether the file was read. */
    public boolean isSuccess() {
        return success;
    }

    /** Returns warnings for skipped records. */
    public List<String> getWarnings() {
        return warnings;
    }
}

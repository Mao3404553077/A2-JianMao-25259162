import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Saves a park to a text file and restores it again.
 *
 * <p>The file uses one record per line with {@code |} between the values. Staff
 * and visitors are written once, then attractions, then the queue and history
 * entries that refer to those people by identifier. That keeps the file small
 * and lets the loader rebuild one object per person so the same visitor in two
 * queues is still the same object after a restore.</p>
 *
 * <p>File handling follows Module 5: every reader and writer is opened in a
 * try-with-resources block, so it is closed whether the operation succeeds or
 * fails. The loader treats one bad line as a warning, not as a reason to throw
 * away the rest of the park. A missing or unreadable file returns a failed
 * {@link ParkLoadResult} instead of crashing the program.</p>
 *
 * @author Jian Mao (25259162)
 * @version 1.0
 */
public class ParkStorage {

    private static final String HEADER = "PARK";
    private static final int FORMAT_VERSION = 1;
    private static final String SEPARATOR = "|";
    private static final String NO_OPERATOR = "-";

    private ParkStorage() {
        // Utility class: it is never instantiated.
    }

    /**
     * Writes the park to a text file.
     *
     * @param park     the park to save
     * @param fileName the file to write
     * @return {@code true} if the backup completed
     */
    public static boolean save(ThemePark park, String fileName) {
        if (park == null || fileName == null || fileName.trim().isEmpty()) {
            System.out.println("Backup failed: a park and a file name are required.");
            return false;
        }

        File file = new File(fileName.trim());
        File parent = file.getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs()) {
            System.out.println("Backup failed: could not create directory " + parent.getAbsolutePath());
            return false;
        }

        List<Attraction> attractions = park.getAttractions();
        Set<Staff> staff = new LinkedHashSet<>();
        Set<Visitor> visitors = new LinkedHashSet<>();
        for (Attraction attraction : attractions) {
            if (attraction.getOperator() != null) {
                staff.add(attraction.getOperator());
            }
            visitors.addAll(attraction.getWaitingVisitors());
            visitors.addAll(attraction.getVisitHistory());
        }

        int queueRecords = 0;
        int historyRecords = 0;
        try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {
            writer.println(HEADER + SEPARATOR + FORMAT_VERSION + SEPARATOR + safe(park.getName()));

            for (Staff staffMember : staff) {
                writer.println("STAFF" + SEPARATOR + staffMember.getId() + SEPARATOR
                        + safe(staffMember.getName()) + SEPARATOR + staffMember.getAge() + SEPARATOR
                        + safe(staffMember.getRole()));
            }
            for (Visitor visitor : visitors) {
                writer.println("VISITOR" + SEPARATOR + visitor.getId() + SEPARATOR
                        + safe(visitor.getName()) + SEPARATOR + visitor.getAge() + SEPARATOR
                        + visitor.getTicketType());
            }

            for (Attraction attraction : attractions) {
                writeAttraction(writer, attraction);
            }
            for (Attraction attraction : attractions) {
                for (Visitor visitor : attraction.getWaitingVisitors()) {
                    writer.println("QUEUE" + SEPARATOR + attraction.getId() + SEPARATOR
                            + visitor.getId());
                    queueRecords++;
                }
                for (Visitor visitor : attraction.getVisitHistory()) {
                    writer.println("HISTORY" + SEPARATOR + attraction.getId() + SEPARATOR
                            + visitor.getId());
                    historyRecords++;
                }
            }

            writer.flush();
            if (writer.checkError()) {
                System.out.println("Backup failed: the file could not be written completely.");
                return false;
            }
        } catch (IOException exception) {
            System.out.println("Backup failed: " + exception.getMessage());
            return false;
        }

        System.out.println("Backup complete: " + attractions.size() + " attraction(s), "
                + staff.size() + " staff member(s), " + visitors.size() + " visitor(s), "
                + queueRecords + " queue record(s) and " + historyRecords + " history record(s) "
                + "written to " + file.getPath() + ".");
        return true;
    }

    /**
     * Reads a park from a text file.
     *
     * <p>A missing file, an unreadable file or an I/O error produces a failed
     * result. A malformed individual line produces a warning and is skipped.</p>
     *
     * @param fileName the file to read
     * @return the load result, never {@code null}
     */
    public static ParkLoadResult load(String fileName) {
        if (fileName == null || fileName.trim().isEmpty()) {
            return failure("No backup file name was supplied.");
        }
        File file = new File(fileName.trim());
        if (!file.exists()) {
            return failure("Backup file not found: " + file.getPath());
        }
        if (!file.isFile() || !file.canRead()) {
            return failure("Backup path is not a readable file: " + file.getPath());
        }

        System.out.println("Restoring park from: " + file.getPath());
        List<String> warnings = new ArrayList<>();
        Map<String, Staff> staffById = new LinkedHashMap<>();
        Map<String, Visitor> visitorsById = new LinkedHashMap<>();
        Map<String, Attraction> attractionsById = new LinkedHashMap<>();
        List<String[]> queueRecords = new ArrayList<>();
        List<String[]> historyRecords = new ArrayList<>();

        String parkName = "Restored Park";
        boolean headerSeen = false;
        int lineNumber = 0;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }
                String[] parts = trimmed.split("\\|", -1);
                String recordType = parts[0].trim().toUpperCase();
                try {
                    if ("PARK".equals(recordType)) {
                        if (parts.length < 3) {
                            throw new IllegalArgumentException("PARK record needs a version and a name");
                        }
                        headerSeen = true;
                        if (!String.valueOf(FORMAT_VERSION).equals(parts[1].trim())) {
                            warnings.add("Line " + lineNumber + ": format version " + parts[1].trim()
                                    + " is not " + FORMAT_VERSION + "; attempting to read anyway.");
                        }
                        if (!parts[2].trim().isEmpty()) {
                            parkName = parts[2].trim();
                        }
                    } else if ("STAFF".equals(recordType)) {
                        if (parts.length != 5) {
                            throw new IllegalArgumentException(
                                    "STAFF record needs 5 fields but had " + parts.length);
                        }
                        Staff staffMember = new Staff(parts[1].trim(), parts[2].trim(),
                                parseInt(parts[3], "staff age"), parts[4].trim());
                        if (staffById.containsKey(staffMember.getId())) {
                            warnings.add("Line " + lineNumber + ": duplicate staff ID "
                                    + staffMember.getId() + " - line skipped.");
                        } else {
                            staffById.put(staffMember.getId(), staffMember);
                        }
                    } else if ("VISITOR".equals(recordType)) {
                        if (parts.length != 5) {
                            throw new IllegalArgumentException(
                                    "VISITOR record needs 5 fields but had " + parts.length);
                        }
                        Visitor visitor = new Visitor(parts[1].trim(), parts[2].trim(),
                                parseInt(parts[3], "visitor age"), parts[4].trim());
                        if (visitorsById.containsKey(visitor.getId())) {
                            warnings.add("Line " + lineNumber + ": duplicate visitor ID "
                                    + visitor.getId() + " - line skipped.");
                        } else {
                            visitorsById.put(visitor.getId(), visitor);
                        }
                    } else if ("ATTRACTION".equals(recordType)) {
                        // Check the ID before parsing, because parsing links the operator
                        // to the new object and a discarded duplicate must not steal that link.
                        if (parts.length >= 3 && attractionsById.containsKey(parts[2].trim())) {
                            warnings.add("Line " + lineNumber + ": duplicate attraction ID "
                                    + parts[2].trim() + " - line skipped.");
                        } else {
                            Attraction attraction = parseAttraction(parts, staffById, warnings,
                                    lineNumber);
                            if (attraction != null) {
                                attractionsById.put(attraction.getId(), attraction);
                            }
                        }
                    } else if ("QUEUE".equals(recordType) || "HISTORY".equals(recordType)) {
                        if (parts.length != 3) {
                            throw new IllegalArgumentException(recordType
                                    + " record needs 3 fields but had " + parts.length);
                        }
                        if ("QUEUE".equals(recordType)) {
                            queueRecords.add(parts);
                        } else {
                            historyRecords.add(parts);
                        }
                    } else {
                        warnings.add("Line " + lineNumber + ": unknown record type '"
                                + parts[0].trim() + "' - line skipped.");
                    }
                } catch (IllegalArgumentException exception) {
                    warnings.add("Line " + lineNumber + ": " + exception.getMessage()
                            + " - line skipped.");
                }
            }
        } catch (IOException exception) {
            return failure("Backup could not be read: " + exception.getMessage());
        }

        if (!headerSeen) {
            warnings.add("No PARK header was found; using the default park name '"
                    + parkName + "'.");
        }

        for (String[] record : queueRecords) {
            applyReference(record, attractionsById, visitorsById, true, warnings);
        }
        for (String[] record : historyRecords) {
            applyReference(record, attractionsById, visitorsById, false, warnings);
        }

        ThemePark park = new ThemePark(parkName);
        for (Attraction attraction : attractionsById.values()) {
            park.restoreAttraction(attraction);
        }

        String message = "Restored " + attractionsById.size() + " attraction(s), "
                + staffById.size() + " staff member(s) and " + visitorsById.size()
                + " visitor(s) from " + file.getPath() + ".";
        System.out.println(message);
        if (!warnings.isEmpty()) {
            System.out.println("Restore warnings (" + warnings.size() + "):");
            for (String warning : warnings) {
                System.out.println("   " + warning);
            }
        }
        return new ParkLoadResult(park, true, message, warnings);
    }

    private static void writeAttraction(PrintWriter writer, Attraction attraction) {
        String operatorId = (attraction.getOperator() == null)
                ? NO_OPERATOR
                : attraction.getOperator().getId();
        if (attraction instanceof Ride) {
            Ride ride = (Ride) attraction;
            writer.println("ATTRACTION" + SEPARATOR + "RIDE" + SEPARATOR + ride.getId()
                    + SEPARATOR + safe(ride.getName()) + SEPARATOR + ride.getVisitorsPerCycle()
                    + SEPARATOR + safe(ride.getRideType()) + SEPARATOR + ride.getMinimumHeightCm()
                    + SEPARATOR + operatorId + SEPARATOR + ride.getCyclesRun());
        } else if (attraction instanceof Show) {
            Show show = (Show) attraction;
            writer.println("ATTRACTION" + SEPARATOR + "SHOW" + SEPARATOR + show.getId()
                    + SEPARATOR + safe(show.getName()) + SEPARATOR + show.getVisitorsPerCycle()
                    + SEPARATOR + safe(show.getShowType()) + SEPARATOR + show.getDurationMinutes()
                    + SEPARATOR + operatorId + SEPARATOR + show.getCyclesRun());
        }
    }

    private static Attraction parseAttraction(String[] parts,
                                              Map<String, Staff> staffById,
                                              List<String> warnings,
                                              int lineNumber) {
        if (parts.length != 9) {
            throw new IllegalArgumentException(
                    "ATTRACTION record needs 9 fields but had " + parts.length);
        }
        String kind = parts[1].trim().toUpperCase();
        String id = parts[2].trim();
        String name = parts[3].trim();
        int capacity = parseInt(parts[4], "cycle capacity");
        String detail = parts[5].trim();
        int extra = parseInt(parts[6], "ride height or show duration");
        String operatorId = parts[7].trim();
        int cycles = parseInt(parts[8], "cycle count");

        Attraction attraction;
        if ("RIDE".equals(kind)) {
            attraction = new Ride(id, name, capacity, detail, extra);
        } else if ("SHOW".equals(kind)) {
            attraction = new Show(id, name, capacity, detail, extra);
        } else {
            throw new IllegalArgumentException("unknown attraction kind '" + parts[1].trim() + "'");
        }

        if (!operatorId.isEmpty() && !NO_OPERATOR.equals(operatorId)) {
            Staff operator = staffById.get(operatorId);
            if (operator == null) {
                warnings.add("Line " + lineNumber + ": operator ID " + operatorId
                        + " was not found; " + id + " was restored without an operator.");
            } else {
                attraction.restoreOperator(operator);
            }
        }
        attraction.setCyclesRun(cycles);
        return attraction;
    }

    private static void applyReference(String[] record,
                                       Map<String, Attraction> attractionsById,
                                       Map<String, Visitor> visitorsById,
                                       boolean queue,
                                       List<String> warnings) {
        String attractionId = record[1].trim();
        String visitorId = record[2].trim();
        Attraction attraction = attractionsById.get(attractionId);
        Visitor visitor = visitorsById.get(visitorId);
        if (attraction == null) {
            warnings.add("Record for unknown attraction ID '" + attractionId + "' was skipped.");
            return;
        }
        if (visitor == null) {
            warnings.add("Record for unknown visitor ID '" + visitorId + "' was skipped.");
            return;
        }
        if (queue) {
            attraction.restoreWaitingVisitor(visitor);
        } else {
            attraction.restoreHistoryVisitor(visitor);
        }
    }

    private static int parseInt(String value, String field) {
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(
                    field + " must be a whole number but was '" + value.trim() + "'");
        }
    }

    private static String safe(String value) {
        if (value == null) {
            return "";
        }
        return value.replace(SEPARATOR, "/").replace("\r", " ").replace("\n", " ").trim();
    }

    private static ParkLoadResult failure(String message) {
        System.out.println("Restore failed: " + message);
        return new ParkLoadResult(new ThemePark("Empty Park"), false, message,
                Collections.<String>emptyList());
    }
}

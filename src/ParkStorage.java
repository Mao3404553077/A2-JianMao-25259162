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

/** Saves a park to a pipe-delimited text file and restores it. */
public class ParkStorage {

    private static final String HEADER = "PARK";
    private static final int VERSION = 1;
    private static final String NO_OPERATOR = "-";

    private ParkStorage() {
    }

    /** Writes attractions, operators, queues and histories to a file. */
    public static boolean save(ThemePark park, String fileName) {
        if (park == null || fileName == null || fileName.trim().isEmpty()) {
            System.out.println("Backup failed: park and file name required.");
            return false;
        }
        File file = new File(fileName.trim());
        File parent = file.getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs()) {
            System.out.println("Backup failed: cannot create " + parent.getPath());
            return false;
        }

        List<Attraction> list = park.getAttractions();
        Set<Staff> staff = new LinkedHashSet<>();
        Set<Visitor> visitors = new LinkedHashSet<>();
        for (Attraction attraction : list) {
            if (attraction.getOperator() != null) {
                staff.add(attraction.getOperator());
            }
            visitors.addAll(attraction.getWaitingVisitors());
            visitors.addAll(attraction.getVisitHistory());
        }

        int queued = 0;
        int records = 0;
        try (PrintWriter out = new PrintWriter(new FileWriter(file))) {
            out.println(HEADER + "|" + VERSION + "|" + safe(park.getName()));
            for (Staff member : staff) {
                out.println("STAFF|" + member.getId() + "|" + safe(member.getName())
                        + "|" + member.getAge() + "|" + safe(member.getRole()));
            }
            for (Visitor visitor : visitors) {
                out.println("VISITOR|" + visitor.getId() + "|" + safe(visitor.getName())
                        + "|" + visitor.getAge() + "|" + visitor.getTicketType());
            }
            for (Attraction attraction : list) {
                writeAttraction(out, attraction);
            }
            for (Attraction attraction : list) {
                for (Visitor visitor : attraction.getWaitingVisitors()) {
                    out.println("QUEUE|" + attraction.getId() + "|" + visitor.getId());
                    queued++;
                }
                for (Visitor visitor : attraction.getVisitHistory()) {
                    out.println("HISTORY|" + attraction.getId() + "|" + visitor.getId());
                    records++;
                }
            }
            out.flush();
            if (out.checkError()) {
                System.out.println("Backup failed: write error.");
                return false;
            }
        } catch (IOException exception) {
            System.out.println("Backup failed: " + exception.getMessage());
            return false;
        }

        System.out.println("Backup complete: " + list.size() + " attractions, " + staff.size()
                + " staff, " + visitors.size() + " visitors, " + queued + " queued, "
                + records + " history -> " + file.getPath());
        return true;
    }

    /** Reads a park; a bad line is a warning and does not discard the rest. */
    public static ParkLoadResult load(String fileName) {
        File file = new File(fileName == null ? "" : fileName.trim());
        if (!file.exists()) {
            return failure("File not found: " + file.getPath());
        }
        if (!file.isFile() || !file.canRead()) {
            return failure("Not a readable file: " + file.getPath());
        }

        System.out.println("Restoring from " + file.getPath());
        List<String> warnings = new ArrayList<>();
        Map<String, Staff> staff = new LinkedHashMap<>();
        Map<String, Visitor> visitors = new LinkedHashMap<>();
        Map<String, Attraction> attractions = new LinkedHashMap<>();
        List<String[]> queues = new ArrayList<>();
        List<String[]> histories = new ArrayList<>();
        String parkName = "Restored Park";
        boolean headerSeen = false;
        int lineNumber = 0;

        try (BufferedReader in = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = in.readLine()) != null) {
                lineNumber++;
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                String[] p = line.split("\\|", -1);
                try {
                    switch (p[0].trim().toUpperCase()) {
                        case "PARK":
                            if (p.length < 3) {
                                throw new IllegalArgumentException("bad PARK record");
                            }
                            headerSeen = true;
                            parkName = p[2].trim().isEmpty() ? parkName : p[2].trim();
                            break;
                        case "STAFF":
                            if (p.length != 5) {
                                throw new IllegalArgumentException("bad STAFF record");
                            }
                            Staff member = new Staff(p[1].trim(), p[2].trim(),
                                    parseInt(p[3]), p[4].trim());
                            if (staff.putIfAbsent(member.getId(), member) != null) {
                                warnings.add("Line " + lineNumber + ": duplicate staff.");
                            }
                            break;
                        case "VISITOR":
                            if (p.length != 5) {
                                throw new IllegalArgumentException("bad VISITOR record");
                            }
                            Visitor visitor = new Visitor(p[1].trim(), p[2].trim(),
                                    parseInt(p[3]), p[4].trim());
                            if (visitors.putIfAbsent(visitor.getId(), visitor) != null) {
                                warnings.add("Line " + lineNumber + ": duplicate visitor.");
                            }
                            break;
                        case "ATTRACTION":
                            if (p.length >= 3 && attractions.containsKey(p[2].trim())) {
                                warnings.add("Line " + lineNumber + ": duplicate attraction.");
                            } else {
                                Attraction attraction = parseAttraction(p, staff, warnings, lineNumber);
                                attractions.put(attraction.getId(), attraction);
                            }
                            break;
                        case "QUEUE":
                            addReference(p, queues, lineNumber);
                            break;
                        case "HISTORY":
                            addReference(p, histories, lineNumber);
                            break;
                        default:
                            warnings.add("Line " + lineNumber + ": unknown record.");
                    }
                } catch (IllegalArgumentException exception) {
                    warnings.add("Line " + lineNumber + ": " + exception.getMessage() + ".");
                }
            }
        } catch (IOException exception) {
            return failure("Read failed: " + exception.getMessage());
        }

        if (!headerSeen) {
            warnings.add("No PARK header; using default name.");
        }
        for (String[] record : queues) {
            apply(record, attractions, visitors, true, warnings);
        }
        for (String[] record : histories) {
            apply(record, attractions, visitors, false, warnings);
        }

        ThemePark park = new ThemePark(parkName);
        for (Attraction attraction : attractions.values()) {
            park.restoreAttraction(attraction);
        }
        System.out.println("Restored " + attractions.size() + " attraction(s), " + staff.size()
                + " staff and " + visitors.size() + " visitor(s).");
        for (String warning : warnings) {
            System.out.println("  Warning: " + warning);
        }
        return new ParkLoadResult(park, true, warnings);
    }

    private static void writeAttraction(PrintWriter out, Attraction attraction) {
        String operator = attraction.getOperator() == null
                ? NO_OPERATOR : attraction.getOperator().getId();
        if (attraction instanceof Ride) {
            Ride ride = (Ride) attraction;
            out.println("ATTRACTION|RIDE|" + ride.getId() + "|" + safe(ride.getName())
                    + "|" + ride.getVisitorsPerCycle() + "|" + safe(ride.getRideType())
                    + "|" + ride.getMinimumHeightCm() + "|" + operator + "|" + ride.getCyclesRun());
        } else if (attraction instanceof Show) {
            Show show = (Show) attraction;
            out.println("ATTRACTION|SHOW|" + show.getId() + "|" + safe(show.getName())
                    + "|" + show.getVisitorsPerCycle() + "|" + safe(show.getShowType())
                    + "|" + show.getDurationMinutes() + "|" + operator + "|" + show.getCyclesRun());
        }
    }

    private static Attraction parseAttraction(String[] p, Map<String, Staff> staff,
                                              List<String> warnings, int lineNumber) {
        if (p.length != 9) {
            throw new IllegalArgumentException("bad ATTRACTION record");
        }
        String kind = p[1].trim().toUpperCase();
        String id = p[2].trim();
        int capacity = parseInt(p[4]);
        String detail = p[5].trim();
        int extra = parseInt(p[6]);
        int cycles = parseInt(p[8]);
        Attraction attraction;
        if (kind.equals("RIDE")) {
            attraction = new Ride(id, p[3].trim(), capacity, detail, extra);
        } else if (kind.equals("SHOW")) {
            attraction = new Show(id, p[3].trim(), capacity, detail, extra);
        } else {
            throw new IllegalArgumentException("unknown attraction kind");
        }
        if (!p[7].trim().isEmpty() && !NO_OPERATOR.equals(p[7].trim())) {
            Staff operator = staff.get(p[7].trim());
            if (operator == null) {
                warnings.add("Line " + lineNumber + ": operator not found.");
            } else {
                attraction.restoreOperator(operator);
            }
        }
        attraction.setCyclesRun(cycles);
        return attraction;
    }

    private static void addReference(String[] p, List<String[]> target, int lineNumber) {
        if (p.length != 3) {
            throw new IllegalArgumentException("bad " + p[0] + " record");
        }
        target.add(p);
    }

    private static void apply(String[] p, Map<String, Attraction> attractions,
                              Map<String, Visitor> visitors, boolean queue,
                              List<String> warnings) {
        Attraction attraction = attractions.get(p[1].trim());
        Visitor visitor = visitors.get(p[2].trim());
        if (attraction == null || visitor == null) {
            warnings.add("Unknown reference: " + p[1] + "/" + p[2] + ".");
        } else if (queue) {
            attraction.restoreWaitingVisitor(visitor);
        } else {
            attraction.restoreHistoryVisitor(visitor);
        }
    }

    private static int parseInt(String value) {
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("not a number: " + value.trim());
        }
    }

    private static String safe(String value) {
        return value == null ? "" : value.replace("|", "/").replace("\n", " ").trim();
    }

    private static ParkLoadResult failure(String message) {
        System.out.println("Restore failed: " + message);
        return new ParkLoadResult(new ThemePark("Empty Park"), false,
                Collections.<String>emptyList());
    }
}

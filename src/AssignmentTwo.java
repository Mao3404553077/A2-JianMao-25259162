import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Runs the eight-part theme park demonstration. */
public class AssignmentTwo {

    private static final String HEAVY =
            "================================================================================";
    private static final String BACKUP = "data/park-backup.txt";
    private static final String MISSING = "data/does-not-exist.txt";
    private static final String CORRUPT = "data/corrupt-backup.txt";

    /** Runs all eight parts in order. */
    public static void main(String[] args) {
        System.out.println(HEAVY);
        System.out.println(" PROG2004 A2 - Theme Park Management");
        System.out.println(" Jian Mao | 25259162");
        System.out.println(HEAVY);

        // Part 1: people.
        partOne();
        // Part 2: attractions and inspection.
        partTwo();
        // Part 3: waiting line.
        partThree();
        // Part 4: visit history.
        partFour();
        // Part 5: operating an attraction.
        partFive();
        // Part 6: managing the park.
        partSix();
        // Part 7: backup and restore.
        partSeven();
        // Part 8: concurrent operation.
        partEight();

        System.out.println("\n" + HEAVY + "\n End of demonstration.\n" + HEAVY);
    }

    private static void partOne() {
        section("PART 1 - People");
        Staff operator = new Staff("1001", "Jian Mao", 34, "Ride Operator");
        Staff inspector = new Staff("1002", "Priya Nair", 41, "Safety Inspector");
        List<Visitor> visitors = visitors();
        Visitor alice = visitors.get(0);

        System.out.println("Staff: " + operator + "\n       " + inspector);
        for (Visitor visitor : visitors) {
            System.out.println("Visitor: " + visitor);
        }

        Collections.sort(visitors);
        step("Visitors ordered by age:");
        for (Visitor visitor : visitors) {
            System.out.println("  " + visitor);
        }

        Visitor copy = new Visitor("5001", "Alice Chen", 24, "DAY_PASS");
        Set<Visitor> unique = new HashSet<>(visitors);
        unique.add(copy);
        step("Identity and validation:");
        System.out.println("  same person=" + alice.equals(copy)
                + ", distinct visitors=" + unique.size());
        try {
            new Visitor("50A1", "Broken ID", 20);
        } catch (IllegalArgumentException exception) {
            System.out.println("  rejected visitor: " + exception.getMessage());
        }
        try {
            new Staff("1003", "Too Young", 15, "Cleaner");
        } catch (IllegalArgumentException exception) {
            System.out.println("  rejected staff: " + exception.getMessage());
        }
        System.out.println("  default ticket: " + new Visitor("5008", "Noah Patel", 9));
    }

    private static void partTwo() {
        section("PART 2 - Attractions and inspection");
        Staff rideOperator = new Staff("1101", "Marco Silva", 30, "Ride Operator");
        Staff showOperator = new Staff("1102", "Lena Ortiz", 28, "Show Operator");
        Staff safety = new Staff("1103", "Priya Nair", 41, "Safety Inspector");

        Ride coaster = new Ride("R1", "Thunder Coaster", 4, "Roller coaster", 120);
        Show show = new Show("S1", "Dolphin Discovery", 10, "Aquatic show", 25);
        Toilet toilet = new Toilet("T1", "Central Toilets", "Main Plaza", true);

        System.out.println("Attractions:");
        System.out.println("  " + coaster + "\n  " + show);

        coaster.assignOperator(rideOperator);
        show.assignOperator(showOperator);
        coaster.removeOperator();
        coaster.assignOperator(rideOperator);

        step("One Staff method inspects a ride and a toilet:");
        safety.performInspection(coaster, "PASSED - restraints and brakes");
        safety.performInspection(toilet, "PASSED - cleaned and restocked");
        System.out.println("  ride closed=" + coaster.isClosedForInspection()
                + ", toilet closed=" + toilet.isClosedForInspection());

        step("Toilet refuses use while closed:");
        toilet.use("Visitor Alice");
        toilet.startInspection(safety);
        toilet.use("Visitor Chloe");
        toilet.recordInspectionResult("PASSED - final check");
        toilet.finishInspection();
        toilet.use("Visitor Chloe");

        System.out.println("  show inspectable=" + (show instanceof Inspectable)
                + ", toilet inspectable=" + (toilet instanceof Inspectable));
        System.out.println("  ride/show extend Attraction; toilet only implements Inspectable.");
    }

    private static void partThree() {
        section("PART 3 - Waiting line");
        Ride ride = new Ride("R2", "Sky Swing", 2, "Swing ride", 110);
        ride.assignOperator(new Staff("1201", "Marco Silva", 30, "Ride Operator"));
        List<Visitor> visitors = visitors();

        step("Four visitors join in order:");
        for (int i = 0; i < 4; i++) {
            ride.addVisitorToLine(visitors.get(i));
        }
        ride.displayWaitingLine();

        step("Remove the front visitor:");
        ride.removeNextVisitor();
        ride.displayWaitingLine();

        step("Empty line and null visitor:");
        Ride empty = new Ride("R3", "Empty Ride", 2, "Test ride", 100);
        empty.removeNextVisitor();
        empty.addVisitorToLine(null);
    }

    private static void partFour() {
        section("PART 4 - Visit history");
        Ride ride = new Ride("R4", "Haunted House", 3, "Dark ride", 100);
        List<Visitor> visitors = visitors();

        step("Five visits; Alice is recorded twice:");
        ride.recordVisitor(visitors.get(0));
        ride.recordVisitor(visitors.get(1));
        ride.recordVisitor(visitors.get(2));
        ride.recordVisitor(visitors.get(0));
        ride.recordVisitor(visitors.get(3));

        Visitor copy = new Visitor("5001", "Alice Chen", 24, "DAY_PASS");
        System.out.println("  contains Alice=" + ride.containsVisitor(copy)
                + ", visits=" + ride.getServedCount());

        ride.displayHistory();
        ride.displayHistoryByAge();
        ride.displayHistoryByNameAndAge();
    }

    private static void partFive() {
        section("PART 5 - Operating an attraction");
        Staff rideOperator = new Staff("1301", "Marco Silva", 30, "Ride Operator");
        Staff showOperator = new Staff("1302", "Lena Ortiz", 28, "Show Operator");
        Staff safety = new Staff("1303", "Priya Nair", 41, "Safety Inspector");
        List<Visitor> visitors = visitors();

        Ride ride = new Ride("R5", "Dragon Flight", 3, "Coaster", 125);
        Show show = new Show("S2", "Stunt Show", 4, "Live show", 20);

        step("Ride refuses without an operator:");
        ride.runCycle();
        ride.assignOperator(rideOperator);
        for (int i = 0; i < 5; i++) {
            ride.addVisitorToLine(visitors.get(i));
        }
        state("Ride before", ride);
        ride.runCycle();
        ride.runCycle();
        state("Ride after two cycles", ride);
        ride.displayWaitingLine();
        ride.displayHistory();

        step("Ride refuses with an empty queue:");
        ride.runCycle();

        step("Ride refuses while closed for inspection:");
        ride.addVisitorToLine(visitors.get(5));
        ride.startInspection(safety);
        ride.runCycle();
        ride.recordInspectionResult("PASSED - restraints checked");
        ride.finishInspection();
        ride.runCycle();
        state("Ride after inspection", ride);

        step("Ride refuses after the operator is removed:");
        ride.removeOperator();
        ride.addVisitorToLine(visitors.get(6));
        ride.runCycle();

        step("Show needs an operator, then runs to an empty house:");
        show.runCycle();
        show.assignOperator(showOperator);
        show.runCycle();
        state("Show after empty cycle", show);
        for (int i = 0; i < 4; i++) {
            show.addVisitorToLine(visitors.get(i));
        }
        show.runCycle();
        state("Show after performance", show);
    }

    private static void partSix() {
        section("PART 6 - Managing the park");
        ThemePark park = new ThemePark("Jian's Theme Park");
        Ride coaster = new Ride("R10", "Thunder Coaster", 4, "Roller coaster", 120);
        Show show = new Show("S10", "Dolphin Discovery", 10, "Aquatic show", 25);
        Ride swing = new Ride("R11", "Sky Swing", 2, "Swing ride", 110);

        park.registerAttraction(coaster);
        park.registerAttraction(show);
        park.registerAttraction(swing);
        park.registerAttraction(new Ride("R10", "Duplicate", 2, "Coaster", 100));
        park.displayAttractions();

        step("Direct lookup by ID:");
        park.findAttraction("R10");
        park.findAttraction("S10");
        park.findAttraction("X99");

        List<Visitor> visitors = visitors();
        coaster.recordVisitor(visitors.get(0));
        coaster.recordVisitor(visitors.get(1));
        coaster.recordVisitor(visitors.get(0));
        show.recordVisitor(visitors.get(0));
        show.recordVisitor(visitors.get(2));
        swing.recordVisitor(visitors.get(3));

        step("Seats and distinct visitors:");
        for (Attraction attraction : park.getAttractions()) {
            System.out.printf("  %-3s %-18s %d seats%n",
                    attraction.getId(), attraction.getName(),
                    park.getSeatCount(attraction.getId()));
        }
        System.out.println("  total seats=" + park.getTotalSeatsServed()
                + ", distinct visitors=" + park.getDistinctVisitorCount());
    }

    private static void partSeven() {
        section("PART 7 - Backup and restore");
        ThemePark original = new ThemePark("Backup Test Park");
        Ride ride = new Ride("R20", "Thunder Coaster", 3, "Roller coaster", 120);
        Show show = new Show("S20", "Dolphin Discovery", 5, "Aquatic show", 25);
        original.registerAttraction(ride);
        original.registerAttraction(show);
        ride.assignOperator(new Staff("1401", "Marco Silva", 30, "Ride Operator"));
        show.assignOperator(new Staff("1402", "Lena Ortiz", 28, "Show Operator"));

        List<Visitor> visitors = visitors();
        ride.recordVisitor(visitors.get(0));
        ride.recordVisitor(visitors.get(1));
        ride.addVisitorToLine(visitors.get(2));
        ride.addVisitorToLine(visitors.get(3));
        ride.runCycle();
        ride.addVisitorToLine(visitors.get(4));
        ride.addVisitorToLine(visitors.get(5));

        show.recordVisitor(visitors.get(6));
        show.addVisitorToLine(visitors.get(0));
        show.runCycle();
        show.addVisitorToLine(visitors.get(1));

        step("Original park:");
        original.displayAttractions();
        state("R20", ride);
        state("S20", show);

        step("Save, then load into a fresh park:");
        System.out.println("  saved=" + ParkStorage.save(original, BACKUP));
        ParkLoadResult result = ParkStorage.load(BACKUP);
        if (result.isSuccess()) {
            ThemePark restored = result.getPark();
            restored.displayAttractions();
            System.out.println("  all details match=" + verify(original, restored));
        }

        step("Missing and corrupt files do not stop the program:");
        System.out.println("  missing file success=" + ParkStorage.load(MISSING).isSuccess());
        writeCorruptFile(CORRUPT);
        ParkLoadResult corrupt = ParkStorage.load(CORRUPT);
        System.out.println("  corrupt file success=" + corrupt.isSuccess()
                + ", warnings=" + corrupt.getWarnings().size()
                + ", attractions=" + corrupt.getPark().getAttractionCount());
    }

    private static void partEight() {
        section("PART 8 - Concurrent operation");
        ThemePark park = new ThemePark("Concurrent Test Park");
        Ride ride = new Ride("R30", "Dragon Flight", 3, "Coaster", 125);
        Show show = new Show("S30", "Stunt Show", 2, "Live show", 20);
        park.registerAttraction(ride);
        park.registerAttraction(show);
        ride.assignOperator(new Staff("1501", "Marco Silva", 30, "Ride Operator"));
        show.assignOperator(new Staff("1502", "Lena Ortiz", 28, "Show Operator"));

        List<Visitor> visitors = visitors();
        for (Visitor visitor : visitors) {
            ride.addVisitorToLine(visitor);
        }
        for (int i = 0; i < 5; i++) {
            show.addVisitorToLine(visitors.get(i));
        }

        step("Three cycles each; expected seats = 7 + 5:");
        int total = park.runConcurrently(3);
        System.out.println("  expected=12, actual=" + total + ", match=" + (total == 12));
        park.displayAttractions();
    }

    private static List<Visitor> visitors() {
        List<Visitor> list = new ArrayList<>();
        list.add(new Visitor("5001", "Alice Chen", 24, "DAY_PASS"));
        list.add(new Visitor("5002", "Ben Carter", 31, "ANNUAL_PASS"));
        list.add(new Visitor("5003", "Chloe Adams", 19, "VIP"));
        list.add(new Visitor("5004", "David Brown", 45, "DAY_PASS"));
        list.add(new Visitor("5005", "Emma Davis", 27, "DAY_PASS"));
        list.add(new Visitor("5006", "Farah Khan", 36, "ANNUAL_PASS"));
        list.add(new Visitor("5007", "George Evans", 52, "DAY_PASS"));
        return list;
    }

    private static void state(String label, Attraction attraction) {
        System.out.printf("  %-22s waiting=%d served=%d cycles=%d%n", label,
                attraction.getWaitingCount(), attraction.getServedCount(),
                attraction.getCyclesRun());
    }

    private static boolean verify(ThemePark original, ThemePark restored) {
        if (original.getAttractionCount() != restored.getAttractionCount()) {
            return false;
        }
        for (Attraction before : original.getAttractions()) {
            Attraction after = restored.getAttraction(before.getId());
            if (after == null || !sameDetails(before, after)
                    || !sameOperator(before.getOperator(), after.getOperator())
                    || !sameVisitors(before.getWaitingVisitors(), after.getWaitingVisitors())
                    || !sameVisitors(before.getVisitHistory(), after.getVisitHistory())
                    || before.getCyclesRun() != after.getCyclesRun()) {
                return false;
            }
            System.out.println("  " + before.getId() + ": MATCH");
        }
        return true;
    }

    private static boolean sameDetails(Attraction first, Attraction second) {
        if (!first.getAttractionType().equals(second.getAttractionType())
                || !first.getName().equals(second.getName())
                || first.getVisitorsPerCycle() != second.getVisitorsPerCycle()) {
            return false;
        }
        if (first instanceof Ride) {
            Ride a = (Ride) first;
            Ride b = (Ride) second;
            return a.getRideType().equals(b.getRideType())
                    && a.getMinimumHeightCm() == b.getMinimumHeightCm();
        }
        Show a = (Show) first;
        Show b = (Show) second;
        return a.getShowType().equals(b.getShowType())
                && a.getDurationMinutes() == b.getDurationMinutes();
    }

    private static boolean sameOperator(Staff first, Staff second) {
        return first == null || second == null ? first == second
                : first.getId().equals(second.getId()) && first.getName().equals(second.getName());
    }

    private static boolean sameVisitors(List<Visitor> first, List<Visitor> second) {
        if (first.size() != second.size()) {
            return false;
        }
        for (int i = 0; i < first.size(); i++) {
            Visitor a = first.get(i);
            Visitor b = second.get(i);
            if (!a.getId().equals(b.getId()) || !a.getName().equals(b.getName())
                    || a.getAge() != b.getAge()
                    || !a.getTicketType().equals(b.getTicketType())) {
                return false;
            }
        }
        return true;
    }

    private static void writeCorruptFile(String fileName) {
        String[] lines = {
            "PARK|1|Corruption Test Park",
            "STAFF|2001|Sam Lee|29|Ride Operator",
            "VISITOR|6001|Mia Wong|22|DAY_PASS",
            "ATTRACTION|RIDE|R1|Damage Test Coaster|2|Coaster|110|2001|1",
            "QUEUE|R1|6001",
            "HISTORY|R1|9999",
            "THIS IS NOT A VALID RECORD",
            "ATTRACTION|RIDE|R2|Broken Coaster|many|Coaster|110|2001|0",
            "QUEUE|R1"
        };
        File file = new File(fileName);
        if (file.getParentFile() != null) {
            file.getParentFile().mkdirs();
        }
        try (PrintWriter out = new PrintWriter(new FileWriter(file))) {
            for (String line : lines) {
                out.println(line);
            }
        } catch (IOException exception) {
            System.out.println("  could not write corrupt test file.");
        }
    }

    private static void section(String title) {
        System.out.println("\n" + HEAVY + "\n " + title + "\n" + HEAVY);
    }

    private static void step(String text) {
        System.out.println("\n>> " + text);
    }
}

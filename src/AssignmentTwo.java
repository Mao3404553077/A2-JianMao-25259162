import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Demonstration of the PROG2004 Assessment 2 theme park system.
 *
 * <p>The brief asks for one main method that exercises all eight parts
 * independently. Each part is introduced by a clear banner and a short
 * explanation, and every operation that changes the state of the system prints
 * a message so the simulation can be followed from the console alone.</p>
 *
 * <p>The class only creates objects and calls their public methods; the design
 * lives in the other classes. No user interface, database or external library
 * is used.</p>
 *
 * @author Jian Mao (25259162)
 * @version 1.0
 */
public class AssignmentTwo {

    private static final String HEAVY =
            "================================================================================";
    private static final String LIGHT =
            "--------------------------------------------------------------------------------";
    private static final String BACKUP_FILE = "data/park-backup.txt";
    private static final String MISSING_FILE = "data/does-not-exist.txt";
    private static final String CORRUPT_FILE = "data/corrupt-backup.txt";

    /**
     * Runs the complete demonstration.
     *
     * @param args not used
     */
    public static void main(String[] args) {
        System.out.println(HEAVY);
        System.out.println(" PROG2004 Object Oriented Programming - Assessment 2");
        System.out.println(" Theme Park Attraction and Visitor Management System");
        System.out.println(" Jian Mao | 25259162");
        System.out.println(HEAVY);

        // Part 1 - the park's people.
        demonstratePartOne();
        // Part 2 - attractions and the inspection contract.
        demonstratePartTwo();
        // Part 3 - the waiting line.
        demonstratePartThree();
        // Part 4 - the visit history.
        demonstratePartFour();
        // Part 5 - operating a single attraction.
        demonstratePartFive();
        // Part 6 - managing the whole park.
        demonstratePartSix();
        // Part 7 - backing up and restoring the park.
        demonstratePartSeven();
        // Part 8 - running attractions concurrently.
        demonstratePartEight();

        System.out.println();
        System.out.println(HEAVY);
        System.out.println(" End of the eight-part demonstration.");
        System.out.println(HEAVY);
    }

    // ------------------------------------------------------------------
    // Part 1: people
    // ------------------------------------------------------------------

    private static void demonstratePartOne() {
        section("PART 1 - Modelling the park's people");

        Staff operator = new Staff("1001", "Jian Mao", 34, "Ride Operator");
        Staff inspector = new Staff("1002", "Priya Nair", 41, "Safety Inspector");
        List<Visitor> visitors = createVisitors();
        Visitor alice = visitors.get(0);

        step("Staff objects (private fields, readable through getters):");
        System.out.println(" " + operator);
        System.out.println(" " + inspector);

        step("Visitor objects (each prints every detail):");
        for (Visitor visitor : visitors) {
            System.out.println(" " + visitor);
        }

        step("Visitors ordered by age: Visitor implements Comparable<Visitor>");
        Collections.sort(visitors);
        for (Visitor visitor : visitors) {
            System.out.println(" " + visitor);
        }
        System.out.println(" The list is now in ascending age order without a separate comparator.");

        step("The same ID means the same person (equals and hashCode):");
        Visitor aliceCopy = new Visitor("5001", "Alice Chen", 24, "DAY_PASS");
        System.out.println(" alice.equals(aliceCopy) = " + alice.equals(aliceCopy));
        Set<Visitor> uniqueVisitors = new HashSet<>(visitors);
        uniqueVisitors.add(aliceCopy);
        System.out.println(" Visitors in the list: " + visitors.size()
                + "; distinct visitors in the set: " + uniqueVisitors.size());

        step("Invalid objects are refused, so an object cannot enter an invalid state:");
        try {
            new Visitor("50A1", "Broken ID", 20);
        } catch (IllegalArgumentException exception) {
            System.out.println(" Visitor rejected: " + exception.getMessage());
        }
        try {
            new Staff("1003", "Too Young", 15, "Cleaner");
        } catch (IllegalArgumentException exception) {
            System.out.println(" Staff rejected: " + exception.getMessage());
        }

        step("The overloaded constructor supplies a sensible default ticket type:");
        Visitor defaultTicket = new Visitor("5009", "Noah Patel", 9);
        System.out.println(" " + defaultTicket);
        System.out.println(" The default is " + Visitor.DEFAULT_TICKET_TYPE + ".");
    }

    // ------------------------------------------------------------------
    // Part 2: attractions and inspection
    // ------------------------------------------------------------------

    private static void demonstratePartTwo() {
        section("PART 2 - Modelling the park's attractions");

        Staff rideOperator = new Staff("1101", "Marco Silva", 30, "Ride Operator");
        Staff showOperator = new Staff("1102", "Lena Ortiz", 28, "Show Operator");
        Staff safetyInspector = new Staff("1103", "Priya Nair", 41, "Safety Inspector");

        Ride coaster = new Ride("R1", "Thunder Coaster", 4, "Roller coaster", 120);
        Show dolphinShow = new Show("S1", "Dolphin Discovery", 10, "Aquatic show", 25);
        Toilet toilet = new Toilet("T1", "Central Toilets", "Main Plaza", true);

        List<Attraction> attractions = new ArrayList<>();
        attractions.add(coaster);
        attractions.add(dolphinShow);

        step("One list holds different attractions; each object prints its own type:");
        for (Attraction attraction : attractions) {
            System.out.println(" " + attraction);
        }

        step("Assigning and removing an operator:");
        coaster.assignOperator(rideOperator);
        dolphinShow.assignOperator(showOperator);
        System.out.println(" Coaster operator: " + coaster.getOperator().getName()
                + " (ID " + coaster.getOperator().getId() + ")");
        coaster.removeOperator();
        coaster.assignOperator(rideOperator);

        step("One Staff method inspects a ride and a toilet through Inspectable:");
        safetyInspector.performInspection(coaster,
                "PASSED - restraints, brakes and track checked");
        safetyInspector.performInspection(toilet,
                "PASSED - cleaned and supplies restocked");
        System.out.println(" Ride closed after the inspection? " + coaster.isClosedForInspection());
        System.out.println(" Toilet closed after the inspection? " + toilet.isClosedForInspection());
        System.out.println(" Ride inspection count: " + coaster.getInspectionCount()
                + "; last result: " + coaster.getLastInspectionResult());
        System.out.println(" " + toilet);

        step("A toilet cannot be used while an inspection is underway:");
        System.out.println(" Open toilet use allowed? " + toilet.use("Visitor Alice"));
        toilet.startInspection(safetyInspector);
        System.out.println(" Use while closed allowed? " + toilet.use("Visitor Chloe"));
        toilet.recordInspectionResult("PASSED - final safety check");
        toilet.finishInspection();
        System.out.println(" Use after reopening allowed? " + toilet.use("Visitor Chloe"));

        step("The type rules are enforced by the class hierarchy:");
        System.out.println(" Ride is an Attraction?      " + (coaster instanceof Attraction));
        System.out.println(" Show is an Attraction?      " + (dolphinShow instanceof Attraction));
        System.out.println(" Show is Inspectable?        " + (dolphinShow instanceof Inspectable));
        System.out.println(" Toilet extends Attraction?  no - it only implements Inspectable");
        System.out.println(" Toilet is Inspectable?      " + (toilet instanceof Inspectable));
        System.out.println(" A generic Attraction cannot be created because the class is abstract.");
    }

    // ------------------------------------------------------------------
    // Part 3: waiting line
    // ------------------------------------------------------------------

    private static void demonstratePartThree() {
        section("PART 3 - The waiting line");

        Staff operator = new Staff("1201", "Marco Silva", 30, "Ride Operator");
        Ride skySwing = new Ride("R2", "Sky Swing", 2, "Swing ride", 110);
        skySwing.assignOperator(operator);

        List<Visitor> visitors = createVisitors();
        step("Five visitors join the back of the line in arrival order:");
        for (int i = 0; i < 5; i++) {
            skySwing.addVisitorToLine(visitors.get(i));
        }
        skySwing.displayWaitingLine();

        step("The visitor at the front is removed next (FIFO):");
        Visitor served = skySwing.removeNextVisitor();
        System.out.println(" Returned visitor: " + served.getName() + " (ID " + served.getId() + ")");
        skySwing.displayWaitingLine();

        step("Remove the new front visitor and display the line again:");
        skySwing.removeNextVisitor();
        skySwing.displayWaitingLine();

        step("The line refuses operations it cannot perform:");
        Ride emptyRide = new Ride("R3", "Empty Ride", 2, "Test ride", 100);
        emptyRide.removeNextVisitor();
        emptyRide.addVisitorToLine(null);
        System.out.println(" The Queue interface keeps arrival order; a LinkedList grows without a"
                + " fixed limit and removes from the front in constant time.");
    }

    // ------------------------------------------------------------------
    // Part 4: visit history
    // ------------------------------------------------------------------

    private static void demonstratePartFour() {
        section("PART 4 - The visit history");

        Ride hauntedHouse = new Ride("R4", "Haunted House", 3, "Dark ride", 100);
        List<Visitor> visitors = createVisitors();

        step("Recording five visits; Alice is recorded twice because she was served twice:");
        hauntedHouse.recordVisitor(visitors.get(0));
        hauntedHouse.recordVisitor(visitors.get(1));
        hauntedHouse.recordVisitor(visitors.get(2));
        hauntedHouse.recordVisitor(visitors.get(0));
        hauntedHouse.recordVisitor(visitors.get(3));

        step("Membership uses Visitor.equals, so a different object for Alice is found:");
        Visitor aliceCopy = new Visitor("5001", "Alice Chen", 24, "DAY_PASS");
        hauntedHouse.containsVisitor(aliceCopy);
        hauntedHouse.containsVisitor(visitors.get(4));

        System.out.println(" Number of visits recorded: " + hauntedHouse.getServedSeatCount());

        step("History in the order visitors were served:");
        hauntedHouse.displayHistory();

        step("History ordered by age:");
        hauntedHouse.displayHistoryByAge();

        step("History ordered by name, then age:");
        hauntedHouse.displayHistoryByNameAndAge();
        System.out.println(" The history is an ArrayList: it grows without a fixed size and may"
                + " legitimately contain the same visitor more than once.");
    }

    // ------------------------------------------------------------------
    // Part 5: operating an attraction
    // ------------------------------------------------------------------

    private static void demonstratePartFive() {
        section("PART 5 - Operating an attraction");

        Staff rideOperator = new Staff("1301", "Marco Silva", 30, "Ride Operator");
        Staff showOperator = new Staff("1302", "Lena Ortiz", 28, "Show Operator");
        Staff safetyInspector = new Staff("1303", "Priya Nair", 41, "Safety Inspector");
        List<Visitor> visitors = createVisitors();

        Ride dragonFlight = new Ride("R5", "Dragon Flight", 3, "Coaster", 125);
        Show stuntShow = new Show("S2", "Stunt Show", 4, "Live show", 20);

        step("A ride with no operator refuses to run:");
        dragonFlight.runCycle();

        step("Assign an operator and add five visitors:");
        dragonFlight.assignOperator(rideOperator);
        for (int i = 0; i < 5; i++) {
            dragonFlight.addVisitorToLine(visitors.get(i));
        }
        printState("Ride before cycles", dragonFlight);

        step("Run two cycles; the capacity of three is respected:");
        dragonFlight.runCycle();
        dragonFlight.runCycle();
        printState("Ride after two cycles", dragonFlight);
        dragonFlight.displayWaitingLine();
        dragonFlight.displayHistory();

        step("A ride refuses when its queue is empty:");
        dragonFlight.runCycle();

        step("A ride refuses while it is closed for inspection:");
        dragonFlight.addVisitorToLine(visitors.get(5));
        boolean started = dragonFlight.startInspection(safetyInspector);
        System.out.println(" Inspection started? " + started
                + "; closed for inspection? " + dragonFlight.isClosedForInspection());
        dragonFlight.runCycle();
        dragonFlight.recordInspectionResult("PASSED - restraints and brakes checked");
        dragonFlight.finishInspection();
        System.out.println(" Inspection finished; closed for inspection? "
                + dragonFlight.isClosedForInspection());
        System.out.println(" Status: " + dragonFlight.getInspectionStatus());

        step("After reopening, the waiting visitor can be served:");
        dragonFlight.runCycle();
        printState("Ride after the inspection cycle", dragonFlight);

        step("A ride with no operator refuses even when visitors are waiting:");
        dragonFlight.removeOperator();
        dragonFlight.addVisitorToLine(visitors.get(6));
        dragonFlight.runCycle();

        step("A show needs an operator:");
        stuntShow.runCycle();

        step("A show runs even when nobody is waiting; the empty performance counts:");
        stuntShow.assignOperator(showOperator);
        printState("Show before its first cycle", stuntShow);
        stuntShow.runCycle();
        printState("Show after the empty cycle", stuntShow);

        step("A show with visitors admits its batch:");
        for (int i = 0; i < 5; i++) {
            stuntShow.addVisitorToLine(visitors.get(i));
        }
        stuntShow.runCycle();
        printState("Show after a normal performance", stuntShow);
        stuntShow.displayWaitingLine();
        stuntShow.displayHistory();
        System.out.println(" A ride and a show share the waiting line and history, but each supplies"
                + " its own canRunCycle() rule through the template method in Attraction.");
    }

    // ------------------------------------------------------------------
    // Part 6: managing the park
    // ------------------------------------------------------------------

    private static void demonstratePartSix() {
        section("PART 6 - Managing the park");

        ThemePark park = new ThemePark("Jian's Theme Park");
        Ride coaster = new Ride("R10", "Thunder Coaster", 4, "Roller coaster", 120);
        Show dolphinShow = new Show("S10", "Dolphin Discovery", 10, "Aquatic show", 25);
        Ride skySwing = new Ride("R11", "Sky Swing", 2, "Swing ride", 110);

        step("Registering several attractions of different kinds:");
        park.registerAttraction(coaster);
        park.registerAttraction(dolphinShow);
        park.registerAttraction(skySwing);
        System.out.println(" Registering the same ID again must be refused:");
        park.registerAttraction(new Ride("R10", "Duplicate Coaster", 2, "Coaster", 100));

        park.displayAttractions();

        step("Direct lookup by identifier (HashMap, one step rather than a search):");
        park.findAttraction("R10");
        park.findAttraction("S10");
        park.findAttraction("X99");

        step("Recording visits; some visitors attend more than one attraction:");
        List<Visitor> visitors = createVisitors();
        coaster.recordVisitor(visitors.get(0));
        coaster.recordVisitor(visitors.get(1));
        coaster.recordVisitor(visitors.get(0));
        dolphinShow.recordVisitor(visitors.get(0));
        dolphinShow.recordVisitor(visitors.get(2));
        skySwing.recordVisitor(visitors.get(3));

        System.out.println(" Seats served by each attraction:");
        for (Attraction attraction : park.getAttractions()) {
            System.out.printf("   %-4s %-20s %d seat(s)%n",
                    attraction.getId(), attraction.getName(), park.getSeatCount(attraction.getId()));
        }
        System.out.println(" Total seats served across the park: " + park.getTotalSeatsServed());
        System.out.println(" Distinct visitors across the park: " + park.getDistinctVisitorCount());
        System.out.println(" Alice attended three times, but the HashSet counts her once.");
        System.out.println(" The history uses a List because repeated visits are allowed; the"
                + " distinct count uses a HashSet because people must be unique.");
    }

    // ------------------------------------------------------------------
    // Part 7: backup and restore
    // ------------------------------------------------------------------

    private static void demonstratePartSeven() {
        section("PART 7 - Backing up and restoring the park");

        ThemePark original = new ThemePark("Backup Test Park");
        Staff rideOperator = new Staff("1401", "Marco Silva", 30, "Ride Operator");
        Staff showOperator = new Staff("1402", "Lena Ortiz", 28, "Show Operator");

        Ride ride = new Ride("R20", "Thunder Coaster", 3, "Roller coaster", 120);
        Show show = new Show("S20", "Dolphin Discovery", 5, "Aquatic show", 25);
        original.registerAttraction(ride);
        original.registerAttraction(show);
        ride.assignOperator(rideOperator);
        show.assignOperator(showOperator);

        List<Visitor> visitors = createVisitors();
        ride.recordVisitor(visitors.get(0));
        ride.recordVisitor(visitors.get(1));
        ride.addVisitorToLine(visitors.get(2));
        ride.addVisitorToLine(visitors.get(3));
        ride.runCycle();
        ride.addVisitorToLine(visitors.get(4));
        ride.addVisitorToLine(visitors.get(5));

        show.recordVisitor(visitors.get(6));
        show.addVisitorToLine(visitors.get(7));
        show.runCycle();
        show.addVisitorToLine(visitors.get(0));

        step("Original park before the backup:");
        original.displayAttractions();
        printState("R20 queue/history", ride);
        printState("S20 queue/history", show);

        step("Saving the park to " + BACKUP_FILE + ":");
        boolean saved = ParkStorage.save(original, BACKUP_FILE);
        System.out.println(" Backup completed? " + saved);

        step("Loading the backup into a fresh park:");
        ParkLoadResult loadResult = ParkStorage.load(BACKUP_FILE);
        if (!loadResult.isSuccess()) {
            System.out.println(" The restore failed, so the comparison cannot run.");
        } else {
            ThemePark restored = loadResult.getPark();
            restored.displayAttractions();
            step("Comparing every restored detail with the original:");
            boolean allMatch = verifyParks(original, restored);
            System.out.println(" Restored park matches the original in every checked detail: "
                    + allMatch);
        }

        step("A missing file must not crash the program:");
        ParkLoadResult missing = ParkStorage.load(MISSING_FILE);
        System.out.println(" Missing-file load succeeded? " + missing.isSuccess()
                + " (the program continued and still has its original park).");

        step("A corrupted file is read line by line; bad records are skipped:");
        boolean written = writeCorruptFile(CORRUPT_FILE);
        if (written) {
            ParkLoadResult corrupt = ParkStorage.load(CORRUPT_FILE);
            System.out.println(" Corrupt-file load succeeded? " + corrupt.isSuccess());
            if (corrupt.isSuccess()) {
                ThemePark partial = corrupt.getPark();
                System.out.println(" Attractions that survived: " + partial.getAttractionCount());
                System.out.println(" Warnings collected: " + corrupt.getWarnings().size());
                partial.displayAttractions();
            }
        }
        System.out.println(" try-with-resources closes every reader and writer, even when"
                + " an exception is thrown.");
    }

    // ------------------------------------------------------------------
    // Part 8: concurrent operation
    // ------------------------------------------------------------------

    private static void demonstratePartEight() {
        section("PART 8 - Running the park concurrently");

        ThemePark busyPark = new ThemePark("Concurrent Test Park");
        Staff rideOperator = new Staff("1501", "Marco Silva", 30, "Ride Operator");
        Staff showOperator = new Staff("1502", "Lena Ortiz", 28, "Show Operator");

        Ride ride = new Ride("R30", "Dragon Flight", 2, "Coaster", 125);
        Show show = new Show("S30", "Stunt Show", 2, "Live show", 20);
        busyPark.registerAttraction(ride);
        busyPark.registerAttraction(show);
        ride.assignOperator(rideOperator);
        show.assignOperator(showOperator);

        List<Visitor> visitors = createVisitors();
        for (int i = 0; i < 8; i++) {
            ride.addVisitorToLine(visitors.get(i));
        }
        for (int i = 0; i < 5; i++) {
            show.addVisitorToLine(visitors.get(i));
        }

        step("Four cycles each: the ride can serve 8, the show can serve 5.");
        int expected = 8 + 5;
        int total = busyPark.runConcurrently(4);
        System.out.println(" Expected park-wide total: " + expected
                + "; reported park-wide total: " + total);
        System.out.println(" Totals match: " + (total == expected));

        step("Final state after the concurrent run:");
        busyPark.displayAttractions();
        System.out.println(" Ride cycles: " + ride.getCyclesRun() + ", seats: "
                + ride.getServedSeatCount());
        System.out.println(" Show cycles: " + show.getCyclesRun() + ", seats: "
                + show.getServedSeatCount());
        System.out.println(" Distinct visitors served by the park: "
                + busyPark.getDistinctVisitorCount());
        System.out.println(" Each task adds to one AtomicInteger, so no update is lost when the"
                + " two attractions finish at the same time.");
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    private static List<Visitor> createVisitors() {
        List<Visitor> visitors = new ArrayList<>();
        visitors.add(new Visitor("5001", "Alice Chen", 24, "DAY_PASS"));
        visitors.add(new Visitor("5002", "Ben Carter", 31, "ANNUAL_PASS"));
        visitors.add(new Visitor("5003", "Chloe Adams", 19, "VIP"));
        visitors.add(new Visitor("5004", "David Brown", 45, "DAY_PASS"));
        visitors.add(new Visitor("5005", "Emma Davis", 27, "DAY_PASS"));
        visitors.add(new Visitor("5006", "Farah Khan", 36, "ANNUAL_PASS"));
        visitors.add(new Visitor("5007", "George Evans", 52, "DAY_PASS"));
        visitors.add(new Visitor("5008", "Hana Sato", 21, "VIP"));
        return visitors;
    }

    private static void printState(String label, Attraction attraction) {
        System.out.printf("   %-34s waiting=%d served=%d cycles=%d%n", label,
                attraction.getWaitingCount(), attraction.getServedSeatCount(),
                attraction.getCyclesRun());
    }

    private static boolean verifyParks(ThemePark original, ThemePark restored) {
        boolean allMatch = original.getAttractionCount() == restored.getAttractionCount();
        System.out.printf("   Attraction count: original=%d restored=%d -> %s%n",
                original.getAttractionCount(), restored.getAttractionCount(),
                allMatch ? "MATCH" : "MISMATCH");

        for (Attraction before : original.getAttractions()) {
            Attraction after = restored.getAttraction(before.getId());
            if (after == null) {
                System.out.println("   " + before.getId() + " is missing from the restored park.");
                allMatch = false;
                continue;
            }
            boolean detailsMatch = sameAttractionDetails(before, after);
            boolean operatorMatch = sameOperator(before.getOperator(), after.getOperator());
            boolean queueMatch = sameVisitors(before.getWaitingVisitors(), after.getWaitingVisitors());
            boolean historyMatch = sameVisitors(before.getVisitHistory(), after.getVisitHistory());
            boolean cyclesMatch = before.getCyclesRun() == after.getCyclesRun();
            boolean match = detailsMatch && operatorMatch && queueMatch && historyMatch && cyclesMatch;
            allMatch = allMatch && match;
            System.out.printf("   %-4s details=%-5s operator=%-5s queue=%-5s history=%-5s"
                            + " cycles=%-5s -> %s%n",
                    before.getId(), detailsMatch, operatorMatch, queueMatch, historyMatch,
                    cyclesMatch, match ? "MATCH" : "MISMATCH");
        }
        return allMatch;
    }

    private static boolean sameOperator(Staff first, Staff second) {
        if (first == null || second == null) {
            return first == second;
        }
        return first.getId().equals(second.getId())
                && first.getName().equals(second.getName())
                && first.getRole().equals(second.getRole());
    }

    private static boolean sameAttractionDetails(Attraction first, Attraction second) {
        if (!first.getAttractionType().equals(second.getAttractionType())
                || !first.getName().equals(second.getName())
                || first.getVisitorsPerCycle() != second.getVisitorsPerCycle()) {
            return false;
        }
        if (first instanceof Ride && second instanceof Ride) {
            Ride firstRide = (Ride) first;
            Ride secondRide = (Ride) second;
            return firstRide.getRideType().equals(secondRide.getRideType())
                    && firstRide.getMinimumHeightCm() == secondRide.getMinimumHeightCm();
        }
        if (first instanceof Show && second instanceof Show) {
            Show firstShow = (Show) first;
            Show secondShow = (Show) second;
            return firstShow.getShowType().equals(secondShow.getShowType())
                    && firstShow.getDurationMinutes() == secondShow.getDurationMinutes();
        }
        return false;
    }

    private static boolean sameVisitors(List<Visitor> first, List<Visitor> second) {
        if (first.size() != second.size()) {
            return false;
        }
        for (int i = 0; i < first.size(); i++) {
            Visitor before = first.get(i);
            Visitor after = second.get(i);
            if (!before.getId().equals(after.getId())
                    || !before.getName().equals(after.getName())
                    || before.getAge() != after.getAge()
                    || !before.getTicketType().equals(after.getTicketType())) {
                return false;
            }
        }
        return true;
    }

    private static boolean writeCorruptFile(String fileName) {
        File file = new File(fileName);
        File parent = file.getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs()) {
            System.out.println(" Could not create " + parent.getAbsolutePath());
            return false;
        }
        try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {
            writer.println("PARK|1|Corruption Test Park");
            writer.println("STAFF|2001|Sam Lee|29|Ride Operator");
            writer.println("VISITOR|6001|Mia Wong|22|DAY_PASS");
            writer.println("ATTRACTION|RIDE|R1|Damage Test Coaster|2|Coaster|110|2001|1");
            writer.println("QUEUE|R1|6001");
            writer.println("HISTORY|R1|9999");
            writer.println("THIS IS NOT A VALID RECORD");
            writer.println("ATTRACTION|RIDE|R2|Broken Coaster|many|Coaster|110|2001|0");
            writer.println("QUEUE|R1");
            return true;
        } catch (IOException exception) {
            System.out.println(" Could not create the corrupt test file: " + exception.getMessage());
            return false;
        }
    }

    private static void section(String title) {
        System.out.println();
        System.out.println(HEAVY);
        System.out.println(" " + title);
        System.out.println(HEAVY);
    }

    private static void step(String text) {
        System.out.println();
        System.out.println(">> " + text);
    }
}
